package com.frontleaves.plugins.matrix.listener;

import com.frontleaves.plugins.matrix.MatrixTelemetryPlugin;
import com.frontleaves.plugins.matrix.util.ProtoBuilder;
import com.frontleaves.plugins.matrix.grpc.generated.MatrixTelemetryProto;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.jetbrains.annotations.NotNull;

/**
 * 战斗事件监听器 — 处理实体击杀、实体伤害、玩家伤害、玩家死亡四种遥测事件
 * <p>
 * 路由逻辑:
 * <ul>
 *   <li>玩家击杀实体 → entity_kill</li>
 *   <li>玩家伤害实体（非玩家） → entity_damage</li>
 *   <li>玩家伤害玩家 → entity_damage + player_damage</li>
 *   <li>非玩家实体伤害玩家 → player_damage</li>
 * </ul>
 */
public class CombatEventListener implements Listener {

    private final MatrixTelemetryPlugin plugin;

    public CombatEventListener(@NotNull MatrixTelemetryPlugin plugin) {
        this.plugin = plugin;
    }

    // ── Handler 1: 玩家击杀实体 → entity_kill ──────────────────────────────

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDeath(@NotNull EntityDeathEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.combat", true)) return;

        // 只有玩家击杀才上报
        var killer = event.getEntity().getKiller();
        if (killer == null) return;

        var entity = event.getEntity();
        var builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setEntityKill(MatrixTelemetryProto.EntityKillEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(killer))
                                .setPlayerName(killer.getName())
                                .setEntityType(entity.getType().name())
                                .setEntityName(entity.getName())
                                .setWorldName(entity.getWorld().getName())
                                .setEntityX(entity.getLocation().getX())
                                .setEntityY(entity.getLocation().getY())
                                .setEntityZ(entity.getLocation().getZ())
                                .setExpDropped(event.getDroppedExp())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    // ── Handler 2: 实体伤害事件 → entity_damage / player_damage 路由 ──────

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(@NotNull EntityDamageByEntityEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.combat", true)) return;

        var damager = event.getDamager();
        var entity = event.getEntity();

        // 从投射物中解析实际攻击者玩家
        Player damagerPlayer = null;
        if (damager instanceof Player player) {
            damagerPlayer = player;
        } else if (damager instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player shooter) {
                damagerPlayer = shooter;
            }
        }

        // Route 1: 玩家伤害非玩家实体 → entity_damage
        if (damagerPlayer != null && !(entity instanceof Player)) {
            sendEntityDamage(damagerPlayer, entity, event);
        }
        // Route 2: 玩家伤害玩家 → entity_damage + player_damage
        else if (damagerPlayer != null && entity instanceof Player targetPlayer) {
            sendEntityDamage(damagerPlayer, entity, event);
            sendPlayerDamage(targetPlayer, damagerPlayer, event);
        }
        // Route 3: 非玩家实体伤害玩家 → player_damage
        else if (entity instanceof Player targetPlayer && damagerPlayer == null) {
            sendPlayerDamageFromEntity(targetPlayer, event);
        }
    }

    // ── Handler 3: 玩家死亡 → player_death ────────────────────────────────

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(@NotNull PlayerDeathEvent event) {
        if (!plugin.isChannelReady()) return;
        if (!plugin.getConfig().getBoolean("telemetry.events.combat", true)) return;

        var player = event.getEntity();
        var loc = player.getLocation();
        var builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setPlayerDeath(MatrixTelemetryProto.PlayerDeathEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setDeathMessage(event.getDeathMessage())
                                .setDeathCause(player.getLastDamageCause() != null
                                        ? player.getLastDamageCause().getCause().name()
                                        : "UNKNOWN")
                                .setKillerName(player.getKiller() != null
                                        ? player.getKiller().getName()
                                        : "")
                                .setPosX(loc.getX())
                                .setPosY(loc.getY())
                                .setPosZ(loc.getZ())
                                .setKeepInventory(event.getKeepInventory())
                                .setDroppedExp(event.getDroppedExp())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    // ── 私有辅助方法 ──────────────────────────────────────────────────────

    /**
     * 发送实体伤害事件 (玩家伤害实体)
     */
    private void sendEntityDamage(
            @NotNull Player damagerPlayer,
            @NotNull org.bukkit.entity.Entity targetEntity,
            @NotNull EntityDamageByEntityEvent event
    ) {
        var builder = plugin.getProtoBuilder();
        var entityLoc = targetEntity.getLocation();
        var playerLoc = damagerPlayer.getLocation();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setEntityDamage(MatrixTelemetryProto.EntityDamageEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(damagerPlayer))
                                .setPlayerName(damagerPlayer.getName())
                                .setEntityType(targetEntity.getType().name())
                                .setEntityId(targetEntity.getEntityId())
                                .setDamage(event.getDamage())
                                .setFinalDamage(event.getFinalDamage())
                                .setDamageCause(event.getCause().name())
                                .setEntityX(entityLoc.getX())
                                .setEntityY(entityLoc.getY())
                                .setEntityZ(entityLoc.getZ())
                                .setPlayerX(playerLoc.getX())
                                .setPlayerY(playerLoc.getY())
                                .setPlayerZ(playerLoc.getZ())
                                .setPlayerYaw(playerLoc.getYaw())
                                .setPlayerPitch(playerLoc.getPitch())
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    /**
     * 发送玩家伤害事件 (被另一名玩家伤害)
     */
    private void sendPlayerDamage(
            @NotNull Player targetPlayer,
            @NotNull Player damagerPlayer,
            @NotNull EntityDamageByEntityEvent event
    ) {
        var builder = plugin.getProtoBuilder();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setPlayerDamage(MatrixTelemetryProto.PlayerDamageEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(targetPlayer))
                                .setPlayerName(targetPlayer.getName())
                                .setDamage(event.getDamage())
                                .setFinalDamage(event.getFinalDamage())
                                .setDamageCause(event.getCause().name())
                                .setDamagerType("PLAYER")
                                .setDamagerName(damagerPlayer.getName())
                                .setHealthRemaining((double) ((float) targetPlayer.getHealth() - (float) event.getFinalDamage()))
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    /**
     * 发送玩家伤害事件 (被非玩家实体伤害)
     */
    private void sendPlayerDamageFromEntity(
            @NotNull Player targetPlayer,
            @NotNull EntityDamageByEntityEvent event
    ) {
        var builder = plugin.getProtoBuilder();
        var damager = event.getDamager();

        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setPlayerDamage(MatrixTelemetryProto.PlayerDamageEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(targetPlayer))
                                .setPlayerName(targetPlayer.getName())
                                .setDamage(event.getDamage())
                                .setFinalDamage(event.getFinalDamage())
                                .setDamageCause(event.getCause().name())
                                .setDamagerType(damager.getType().name())
                                .setDamagerName(damager instanceof LivingEntity le
                                        ? le.getName()
                                        : damager.getType().name())
                                .setHealthRemaining((double) ((float) targetPlayer.getHealth() - (float) event.getFinalDamage()))
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }
}
