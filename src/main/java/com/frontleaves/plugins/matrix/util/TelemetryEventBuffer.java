package com.frontleaves.plugins.matrix.util;

import com.frontleaves.plugins.matrix.grpc.generated.MatrixTelemetryProto;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * 线程安全的事件缓冲区，用于在一个 tick 内收集 protobuf 事件并一次性排空。
 *
 * <p>所有添加方法和排空方法均使用 {@code synchronized} 关键字，以支持异步事件（如 AsyncChatEvent）
 * 与主线程 tick 任务之间的并发访问。</p>
 *
 * @author xiao_lfeng
 * @version 1.0.0
 */
public final class TelemetryEventBuffer {

    private final List<MatrixTelemetryProto.TelemetryTick> telemetryTicks = new ArrayList<>();
    private final List<MatrixTelemetryProto.BlockBreakEvent> blockBreaks = new ArrayList<>();
    private final List<MatrixTelemetryProto.BlockPlaceEvent> blockPlaces = new ArrayList<>();
    private final List<MatrixTelemetryProto.EntityKillEvent> entityKills = new ArrayList<>();
    private final List<MatrixTelemetryProto.EntityDamageEvent> entityDamages = new ArrayList<>();
    private final List<MatrixTelemetryProto.PlayerDamageEvent> playerDamages = new ArrayList<>();
    private final List<MatrixTelemetryProto.PlayerDeathEvent> playerDeaths = new ArrayList<>();
    private final List<MatrixTelemetryProto.ItemDropEvent> itemDrops = new ArrayList<>();
    private final List<MatrixTelemetryProto.ItemPickupEvent> itemPickups = new ArrayList<>();
    private final List<MatrixTelemetryProto.InventoryActionEvent> inventoryActions = new ArrayList<>();
    private final List<MatrixTelemetryProto.PlayerChatEvent> playerChats = new ArrayList<>();
    private final List<MatrixTelemetryProto.PlayerCommandEvent> playerCommands = new ArrayList<>();
    private final List<MatrixTelemetryProto.PlayerToggleEvent> playerToggles = new ArrayList<>();
    private final List<MatrixTelemetryProto.PlayerTeleportEvent> teleports = new ArrayList<>();
    private final List<MatrixTelemetryProto.PlayerRespawnEvent> respawns = new ArrayList<>();
    private final List<MatrixTelemetryProto.GameModeChangeEvent> gameModeChanges = new ArrayList<>();

    /**
     * 添加 TelemetryTick 事件到缓冲区。
     *
     * @param event TelemetryTick 事件
     */
    public synchronized void addTelemetryTick(@NotNull MatrixTelemetryProto.TelemetryTick event) {
        telemetryTicks.add(event);
    }

    /**
     * 添加 BlockBreakEvent 事件到缓冲区。
     *
     * @param event BlockBreakEvent 事件
     */
    public synchronized void addBlockBreak(@NotNull MatrixTelemetryProto.BlockBreakEvent event) {
        blockBreaks.add(event);
    }

    /**
     * 添加 BlockPlaceEvent 事件到缓冲区。
     *
     * @param event BlockPlaceEvent 事件
     */
    public synchronized void addBlockPlace(@NotNull MatrixTelemetryProto.BlockPlaceEvent event) {
        blockPlaces.add(event);
    }

    /**
     * 添加 EntityKillEvent 事件到缓冲区。
     *
     * @param event EntityKillEvent 事件
     */
    public synchronized void addEntityKill(@NotNull MatrixTelemetryProto.EntityKillEvent event) {
        entityKills.add(event);
    }

    /**
     * 添加 EntityDamageEvent 事件到缓冲区。
     *
     * @param event EntityDamageEvent 事件
     */
    public synchronized void addEntityDamage(@NotNull MatrixTelemetryProto.EntityDamageEvent event) {
        entityDamages.add(event);
    }

    /**
     * 添加 PlayerDamageEvent 事件到缓冲区。
     *
     * @param event PlayerDamageEvent 事件
     */
    public synchronized void addPlayerDamage(@NotNull MatrixTelemetryProto.PlayerDamageEvent event) {
        playerDamages.add(event);
    }

    /**
     * 添加 PlayerDeathEvent 事件到缓冲区。
     *
     * @param event PlayerDeathEvent 事件
     */
    public synchronized void addPlayerDeath(@NotNull MatrixTelemetryProto.PlayerDeathEvent event) {
        playerDeaths.add(event);
    }

    /**
     * 添加 ItemDropEvent 事件到缓冲区。
     *
     * @param event ItemDropEvent 事件
     */
    public synchronized void addItemDrop(@NotNull MatrixTelemetryProto.ItemDropEvent event) {
        itemDrops.add(event);
    }

    /**
     * 添加 ItemPickupEvent 事件到缓冲区。
     *
     * @param event ItemPickupEvent 事件
     */
    public synchronized void addItemPickup(@NotNull MatrixTelemetryProto.ItemPickupEvent event) {
        itemPickups.add(event);
    }

    /**
     * 添加 InventoryActionEvent 事件到缓冲区。
     *
     * @param event InventoryActionEvent 事件
     */
    public synchronized void addInventoryAction(@NotNull MatrixTelemetryProto.InventoryActionEvent event) {
        inventoryActions.add(event);
    }

    /**
     * 添加 PlayerChatEvent 事件到缓冲区。
     *
     * @param event PlayerChatEvent 事件
     */
    public synchronized void addPlayerChat(@NotNull MatrixTelemetryProto.PlayerChatEvent event) {
        playerChats.add(event);
    }

    /**
     * 添加 PlayerCommandEvent 事件到缓冲区。
     *
     * @param event PlayerCommandEvent 事件
     */
    public synchronized void addPlayerCommand(@NotNull MatrixTelemetryProto.PlayerCommandEvent event) {
        playerCommands.add(event);
    }

    /**
     * 添加 PlayerToggleEvent 事件到缓冲区。
     *
     * @param event PlayerToggleEvent 事件
     */
    public synchronized void addPlayerToggle(@NotNull MatrixTelemetryProto.PlayerToggleEvent event) {
        playerToggles.add(event);
    }

    /**
     * 添加 PlayerTeleportEvent 事件到缓冲区。
     *
     * @param event PlayerTeleportEvent 事件
     */
    public synchronized void addTeleport(@NotNull MatrixTelemetryProto.PlayerTeleportEvent event) {
        teleports.add(event);
    }

    /**
     * 添加 PlayerRespawnEvent 事件到缓冲区。
     *
     * @param event PlayerRespawnEvent 事件
     */
    public synchronized void addRespawn(@NotNull MatrixTelemetryProto.PlayerRespawnEvent event) {
        respawns.add(event);
    }

    /**
     * 添加 GameModeChangeEvent 事件到缓冲区。
     *
     * @param event GameModeChangeEvent 事件
     */
    public synchronized void addGameModeChange(@NotNull MatrixTelemetryProto.GameModeChangeEvent event) {
        gameModeChanges.add(event);
    }

    /**
     * 将所有缓冲的事件追加到请求构建器，然后清空所有内部列表。
     *
     * @param builder MatrixTelemetryRequest 构建器
     */
    public synchronized void drainTo(@NotNull MatrixTelemetryProto.MatrixTelemetryRequest.Builder builder) {
        telemetryTicks.forEach(builder::addTelemetryTicks);
        blockBreaks.forEach(builder::addBlockBreaks);
        blockPlaces.forEach(builder::addBlockPlaces);
        entityKills.forEach(builder::addEntityKills);
        entityDamages.forEach(builder::addEntityDamages);
        playerDamages.forEach(builder::addPlayerDamages);
        playerDeaths.forEach(builder::addPlayerDeaths);
        itemDrops.forEach(builder::addItemDrops);
        itemPickups.forEach(builder::addItemPickups);
        inventoryActions.forEach(builder::addInventoryActions);
        playerChats.forEach(builder::addPlayerChats);
        playerCommands.forEach(builder::addPlayerCommands);
        playerToggles.forEach(builder::addPlayerToggles);
        teleports.forEach(builder::addTeleports);
        respawns.forEach(builder::addRespawns);
        gameModeChanges.forEach(builder::addGameModeChanges);

        telemetryTicks.clear();
        blockBreaks.clear();
        blockPlaces.clear();
        entityKills.clear();
        entityDamages.clear();
        playerDamages.clear();
        playerDeaths.clear();
        itemDrops.clear();
        itemPickups.clear();
        inventoryActions.clear();
        playerChats.clear();
        playerCommands.clear();
        playerToggles.clear();
        teleports.clear();
        respawns.clear();
        gameModeChanges.clear();
    }

    /**
     * 检查缓冲区是否为空（所有 16 个内部列表均无元素）。
     *
     * @return 若所有列表均为空则返回 {@code true}
     */
    public synchronized boolean isEmpty() {
        return telemetryTicks.isEmpty()
                && blockBreaks.isEmpty()
                && blockPlaces.isEmpty()
                && entityKills.isEmpty()
                && entityDamages.isEmpty()
                && playerDamages.isEmpty()
                && playerDeaths.isEmpty()
                && itemDrops.isEmpty()
                && itemPickups.isEmpty()
                && inventoryActions.isEmpty()
                && playerChats.isEmpty()
                && playerCommands.isEmpty()
                && playerToggles.isEmpty()
                && teleports.isEmpty()
                && respawns.isEmpty()
                && gameModeChanges.isEmpty();
    }
}
