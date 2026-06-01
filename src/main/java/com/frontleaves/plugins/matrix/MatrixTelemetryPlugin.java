package com.frontleaves.plugins.matrix;

import com.frontleaves.plugins.lib.FrontleavesLib;
import com.frontleaves.plugins.lib.grpc.ClientStreamHandler;
import com.frontleaves.plugins.lib.grpc.ConnectivityMonitor;
import com.frontleaves.plugins.lib.message.Message;
import com.frontleaves.plugins.matrix.listener.BlockEventListener;
import com.frontleaves.plugins.matrix.listener.CombatEventListener;
import com.frontleaves.plugins.matrix.listener.ItemEventListener;
import com.frontleaves.plugins.matrix.listener.PlayerBehaviorListener;
import com.frontleaves.plugins.matrix.listener.PlayerConnectionListener;
import com.frontleaves.plugins.matrix.util.ProtoBuilder;
import com.frontleaves.plugins.matrix.util.TelemetryEventBuffer;
import com.frontleaves.plugins.matrix.grpc.generated.MatrixTelemetryProto;
import com.frontleaves.plugins.matrix.grpc.generated.MatrixTelemetryServiceGrpc;
import io.grpc.ManagedChannel;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Matrix 遥测插件主类，作为 gRPC 客户端对接 Go 后端，
 * 通过 Client Stream 上报玩家行为遥测数据。
 *
 * @author xiao_lfeng
 * @version 1.0.0
 */
public final class MatrixTelemetryPlugin extends JavaPlugin {

    private ManagedChannel channel;
    private ClientStreamHandler<MatrixTelemetryProto.MatrixTelemetryRequest, MatrixTelemetryProto.MatrixTelemetryResponse> streamHandler;
    private BukkitTask tickTask;
    private String serverName;
    private volatile boolean channelReady = true;
    private ProtoBuilder protoBuilder;
    private final TelemetryEventBuffer eventBuffer = new TelemetryEventBuffer();
    private final AtomicLong tickCounter = new AtomicLong(0);

    @Override
    public void onEnable() {
        this.saveDefaultConfig();

        // 读取配置
        serverName = getConfig().getString("grpc.server-name", "survival");
        int tickInterval = getConfig().getInt("telemetry.tick-interval-ticks", 20);

        // 获取前置库
        FrontleavesLib lib = FrontleavesLib.getInstance()
                .orElseThrow(() -> new IllegalStateException("FrontleavesLib 未加载，请确保插件依赖配置正确"));

        // 创建 gRPC 通道
        channel = lib.createChannel("matrix-telemetry");
        Message.of(this, "遥测").console().sendMessage("<gray>已连接到 Go 后端");

        // 创建异步 Stub
        var asyncStub = MatrixTelemetryServiceGrpc.newStub(channel);

        // 创建 Client Stream 处理器
        streamHandler = lib.createClientStreamHandler(
                this, channel, "MatrixTelemetry",
                obs -> asyncStub.telemetryStream(obs),
                "TelemetryStream"
        );

        // 启动流
        streamHandler.start();

        // 创建 ProtoBuilder 工具类
        protoBuilder = new ProtoBuilder(serverName);

        // 注册 5 个事件监听器
        Bukkit.getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
        Bukkit.getPluginManager().registerEvents(new BlockEventListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CombatEventListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ItemEventListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerBehaviorListener(this), this);

        // 启动 TelemetryTick 定时任务
        tickTask = Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            if (!channelReady) {
                return;
            }
            var builder = protoBuilder.newTickRequest(tickCounter.getAndIncrement());
            for (var player : Bukkit.getOnlinePlayers()) {
                builder.addTelemetryTicks(this.buildTelemetryTickProto(player));
            }
            eventBuffer.drainTo(builder);
            streamHandler.sendMessage(builder.build());
        }, tickInterval, tickInterval);

        // 监控通道连接状态
        ConnectivityMonitor monitor = lib.createConnectivityMonitor(this, channel, "matrix-telemetry");
        monitor.onReady(() -> {
            channelReady = true;
            Message.of(this, "遥测").console().info("gRPC 连接已恢复，遥测将继续上报");
        }).onFailure(() -> {
            channelReady = false;
            Message.of(this, "遥测").console().warning("gRPC 连接异常，遥测暂停");
        }).startMonitoring();

        // 注册通道重载回调
        lib.registerPlugin("matrix-telemetry", newChannel -> {
            channel = newChannel;
            if (streamHandler != null) {
                streamHandler.shutdown();
            }
            var newStub = MatrixTelemetryServiceGrpc.newStub(newChannel);
            streamHandler = lib.createClientStreamHandler(
                    this, newChannel, "MatrixTelemetry",
                    obs -> newStub.telemetryStream(obs),
                    "TelemetryStream"
            );
            streamHandler.start();
            Message.of(this, "遥测").console().info("gRPC 通道已重建，流处理器已重启");
        });

        Message.of(this, "遥测").console().info("Matrix Telemetry 初始化已完成");
    }

    @Override
    public void onDisable() {
        FrontleavesLib.getInstance().ifPresent(lib -> lib.unregisterPlugin("matrix-telemetry"));

        if (tickTask != null) {
            tickTask.cancel();
        }

        if (streamHandler != null) {
            if (protoBuilder != null && !eventBuffer.isEmpty()) {
                var builder = protoBuilder.newTickRequest(tickCounter.getAndIncrement());
                eventBuffer.drainTo(builder);
                streamHandler.sendMessage(builder.build());
            }
            streamHandler.shutdown();
        }

        // 通道由 frontleaves-lib 统一管理，不在此处关闭
        Message.of(this, "遥测").console().warning("Matrix Telemetry 已停止");
    }

    // ═══════════════════════════════════════
    //  公开 API
    // ═══════════════════════════════════════

    /**
     * 获取 Client Stream 处理器。
     *
     * @return 流处理器实例
     */
    public ClientStreamHandler<MatrixTelemetryProto.MatrixTelemetryRequest, MatrixTelemetryProto.MatrixTelemetryResponse> getStreamHandler() {
        return streamHandler;
    }

    /**
     * 获取服务器名称标识。
     *
     * @return 服务器名称
     */
    public String getServerName() {
        return serverName;
    }

    /**
     * 查询 gRPC 通道是否就绪。
     *
     * @return 通道就绪状态
     */
    public boolean isChannelReady() {
        return channelReady;
    }

    /**
     * 获取 ProtoBuilder 工具实例。
     *
     * @return ProtoBuilder 实例
     */
    public ProtoBuilder getProtoBuilder() {
        return protoBuilder;
    }

    /**
     * 获取事件缓冲区实例。
     *
     * @return TelemetryEventBuffer 实例
     */
    public TelemetryEventBuffer getEventBuffer() {
        return eventBuffer;
    }

    // ═══════════════════════════════════════
    //  遥测数据构建
    // ═══════════════════════════════════════

    /**
     * 为指定玩家构建 TelemetryTick 消息。
     *
     * @param player 目标玩家
     * @return TelemetryTick 消息
     */
    private MatrixTelemetryProto.TelemetryTick buildTelemetryTickProto(Player player) {
        var location = player.getLocation();
        var velocity = player.getVelocity();
        var world = player.getWorld();
        var blockType = location.getBlock().getType();

        // 判断是否在岩浆中
        boolean isInLava = blockType.name().contains("LAVA");
        var headBlockType = location.clone().add(0, 1, 0).getBlock().getType();

        // 判断是否在攀爬（梯子或藤蔓）
        boolean isClimbing = blockType.name().contains("LADDER") || blockType.name().contains("VINE")
                || headBlockType.name().contains("LADDER") || headBlockType.name().contains("VINE");

        // 收集活跃药水效果
        var activeEffects = player.getActivePotionEffects().stream()
                .map(effect -> effect.getType().getKey().getKey().toUpperCase() + ":" + effect.getAmplifier())
                .collect(Collectors.toList());

        // 构建心跳快照
        MatrixTelemetryProto.TelemetryTick tick = MatrixTelemetryProto.TelemetryTick.newBuilder()
                .setPlayerUuid(player.getUniqueId().toString())
                .setPlayerName(player.getName())
                .setWorldName(world.getName())
                .setPosX(location.getX())
                .setPosY(location.getY())
                .setPosZ(location.getZ())
                .setYaw(location.getYaw())
                .setPitch(location.getPitch())
                .setHealth((float) player.getHealth())
                .setMaxHealth((float) player.getMaxHealth())
                .setFoodLevel(player.getFoodLevel())
                .setSaturation(player.getSaturation())
                .setExpLevel(player.getLevel())
                .setExpProgress(player.getExp())
                .setMainHandItem(player.getInventory().getItemInMainHand().getType().name())
                .setOffHandItem(player.getInventory().getItemInOffHand().getType().name())
                .setIsSneaking(player.isSneaking())
                .setIsSprinting(player.isSprinting())
                .setIsFlying(player.isFlying())
                .setIsOnGround(player.isOnGround())
                .setIsInWater(player.isInWater())
                .setIsInLava(isInLava)
                .setIsBlocking(player.isBlocking())
                .setIsClimbing(isClimbing)
                .addAllActiveEffects(activeEffects)
                .setVelocityX(velocity.getX())
                .setVelocityY(velocity.getY())
                .setVelocityZ(velocity.getZ())
                .setTickTime(world.getFullTime())
                .setTimestamp(System.currentTimeMillis())
                .build();
        return tick;
    }
}
