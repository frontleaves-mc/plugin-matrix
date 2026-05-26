package com.frontleaves.plugins.matrix.listener;

import com.frontleaves.plugins.matrix.MatrixTelemetryPlugin;
import com.frontleaves.plugins.matrix.util.ProtoBuilder;
import com.frontleaves.plugins.matrix.grpc.generated.MatrixTelemetryProto;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.jetbrains.annotations.NotNull;

/**
 * 玩家行为事件监听器，负责捕获并上报 7 种玩家行为遥测数据。
 *
 * <p>涵盖事件：聊天、命令、潜行切换、飞行切换、传送、重生、游戏模式变更。</p>
 *
 * @author xiao_lfeng
 * @version 1.0.0
 */
public class PlayerBehaviorListener implements Listener {

    private final MatrixTelemetryPlugin plugin;

    public PlayerBehaviorListener(@NotNull MatrixTelemetryPlugin plugin) {
        this.plugin = plugin;
    }

    // ═══════════════════════════════════════
    //  聊天事件
    // ═══════════════════════════════════════

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerChat(@NotNull AsyncChatEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.behavior", true)) return;

        var player = event.getPlayer();
        var builder = plugin.getProtoBuilder();
        String message = PlainTextComponentSerializer.plainText().serialize(event.message());

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setPlayerChat(MatrixTelemetryProto.PlayerChatEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setMessage(message)
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    // ═══════════════════════════════════════
    //  命令事件
    // ═══════════════════════════════════════

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerCommand(@NotNull PlayerCommandPreprocessEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.behavior", true)) return;

        var player = event.getPlayer();
        var builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setPlayerCommand(MatrixTelemetryProto.PlayerCommandEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setCommand(event.getMessage())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    // ═══════════════════════════════════════
    //  切换事件（潜行 / 飞行）
    // ═══════════════════════════════════════

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerToggleSneak(@NotNull PlayerToggleSneakEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.behavior", true)) return;

        var player = event.getPlayer();
        var builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setPlayerToggle(MatrixTelemetryProto.PlayerToggleEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setToggleType("SNEAK")
                                .setIsEnabled(event.isSneaking())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerToggleFlight(@NotNull PlayerToggleFlightEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.behavior", true)) return;

        var player = event.getPlayer();
        var builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setPlayerToggle(MatrixTelemetryProto.PlayerToggleEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setToggleType("FLIGHT")
                                .setIsEnabled(event.isFlying())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    // ═══════════════════════════════════════
    //  传送事件
    // ═══════════════════════════════════════

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerTeleport(@NotNull PlayerTeleportEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.behavior", true)) return;

        var player = event.getPlayer();
        var builder = plugin.getProtoBuilder();
        var from = event.getFrom();
        var to = event.getTo();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setTeleport(MatrixTelemetryProto.PlayerTeleportEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setCause(event.getCause().name())
                                .setFromWorld(from.getWorld().getName())
                                .setFromX(from.getX())
                                .setFromY(from.getY())
                                .setFromZ(from.getZ())
                                .setToWorld(to.getWorld().getName())
                                .setToX(to.getX())
                                .setToY(to.getY())
                                .setToZ(to.getZ())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    // ═══════════════════════════════════════
    //  重生事件
    // ═══════════════════════════════════════

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerRespawn(@NotNull PlayerRespawnEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.behavior", true)) return;

        var player = event.getPlayer();
        var builder = plugin.getProtoBuilder();
        var location = event.getRespawnLocation();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setRespawn(MatrixTelemetryProto.PlayerRespawnEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setWorldName(location.getWorld().getName())
                                .setPosX(location.getX())
                                .setPosY(location.getY())
                                .setPosZ(location.getZ())
                                .setRespawnReason("")
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    // ═══════════════════════════════════════
    //  游戏模式变更事件
    // ═══════════════════════════════════════

    @EventHandler(priority = EventPriority.MONITOR)
    public void onGameModeChange(@NotNull PlayerGameModeChangeEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.behavior", true)) return;

        var player = event.getPlayer();
        var builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setGameModeChange(MatrixTelemetryProto.GameModeChangeEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setOldGameMode(player.getGameMode().name())
                                .setNewGameMode(event.getNewGameMode().name())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }
}
