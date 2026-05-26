package com.frontleaves.plugins.matrix.listener;

import com.frontleaves.plugins.matrix.MatrixTelemetryPlugin;
import com.frontleaves.plugins.matrix.util.ProtoBuilder;
import com.frontleaves.plugins.matrix.grpc.generated.MatrixTelemetryProto;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * 方块事件监听器 - 监听方块破坏和放置事件 🧱
 */
public class BlockEventListener implements Listener {

    private final MatrixTelemetryPlugin plugin;

    public BlockEventListener(@NotNull MatrixTelemetryPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 处理方块破坏事件 💥
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(@NotNull BlockBreakEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.block", true)) return;

        Player player = event.getPlayer();
        Block block = event.getBlock();
        ProtoBuilder builder = plugin.getProtoBuilder();

        // 获取工具信息
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        String toolUsed = (itemStack != null && itemStack.getType() != Material.AIR)
                ? itemStack.getType().name()
                : "AIR";

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setBlockBreak(MatrixTelemetryProto.BlockBreakEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setMaterial(block.getType().name())
                                .setWorldName(block.getWorld().getName())
                                .setX(block.getX())
                                .setY(block.getY())
                                .setZ(block.getZ())
                                .setIsInstaBreak(false)
                                .setToolUsed(toolUsed)
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    /**
     * 处理方块放置事件 ✨
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(@NotNull BlockPlaceEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.block", true)) return;

        Player player = event.getPlayer();
        Block block = event.getBlockPlaced();
        ProtoBuilder builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setBlockPlace(MatrixTelemetryProto.BlockPlaceEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setMaterial(block.getType().name())
                                .setWorldName(block.getWorld().getName())
                                .setX(block.getX())
                                .setY(block.getY())
                                .setZ(block.getZ())
                                .setHand(event.getHand().name())
                                .setReplaced(event.getBlockReplacedState().getType().name())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }
}