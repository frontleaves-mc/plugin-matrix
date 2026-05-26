package com.frontleaves.plugins.matrix.listener;

import com.frontleaves.plugins.matrix.MatrixTelemetryPlugin;
import com.frontleaves.plugins.matrix.util.ProtoBuilder;
import com.frontleaves.plugins.matrix.grpc.generated.MatrixTelemetryProto;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * 物品事件监听器 - 监听物品丢弃、捡起和背包操作事件 🎒
 */
public class ItemEventListener implements Listener {

    private final MatrixTelemetryPlugin plugin;

    public ItemEventListener(@NotNull MatrixTelemetryPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 处理玩家丢弃物品事件 📦
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDropItem(@NotNull PlayerDropItemEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.item", true)) return;

        Player player = event.getPlayer();
        ItemStack itemStack = event.getItemDrop().getItemStack();
        ProtoBuilder builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setItemDrop(MatrixTelemetryProto.ItemDropEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setMaterial(itemStack.getType().name())
                                .setAmount(itemStack.getAmount())
                                .setPosX(player.getLocation().getX())
                                .setPosY(player.getLocation().getY())
                                .setPosZ(player.getLocation().getZ())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    /**
     * 处理实体捡起物品事件 ✋
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityPickupItem(@NotNull EntityPickupItemEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.item", true)) return;

        // 只处理玩家捡起物品
        if (!(event.getEntity() instanceof Player player)) return;

        ItemStack itemStack = event.getItem().getItemStack();
        ProtoBuilder builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setItemPickup(MatrixTelemetryProto.ItemPickupEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setMaterial(itemStack.getType().name())
                                .setAmount(itemStack.getAmount())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    /**
     * 处理背包点击事件 🖱️
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryClick(@NotNull InventoryClickEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.item", true)) return;

        Player player = (Player) event.getWhoClicked();
        ItemStack currentItem = event.getCurrentItem();
        ProtoBuilder builder = plugin.getProtoBuilder();

        String itemType = (currentItem != null) ? currentItem.getType().name() : "";
        int itemAmount = (currentItem != null) ? currentItem.getAmount() : 0;

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setInventoryAction(MatrixTelemetryProto.InventoryActionEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setActionType(event.getAction().name())
                                .setWindowType(event.getView().getType().name())
                                .setSlot(event.getRawSlot())
                                .setItemType(itemType)
                                .setItemAmount(itemAmount)
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }
}