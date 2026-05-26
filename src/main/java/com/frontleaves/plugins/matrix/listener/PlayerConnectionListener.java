package com.frontleaves.plugins.matrix.listener;

import com.frontleaves.plugins.matrix.MatrixTelemetryPlugin;
import com.frontleaves.plugins.matrix.util.ProtoBuilder;
import com.frontleaves.plugins.matrix.grpc.generated.MatrixTelemetryProto;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

public class PlayerConnectionListener implements Listener {

    private final MatrixTelemetryPlugin plugin;

    public PlayerConnectionListener(@NotNull MatrixTelemetryPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(@NotNull PlayerJoinEvent event) {
        if (!plugin.isChannelReady()) return;
        var player = event.getPlayer();
        var builder = plugin.getProtoBuilder();
        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setPlayerJoin(MatrixTelemetryProto.PlayerJoinEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setWorldName(player.getWorld().getName())
                                .setIpAddress(player.getAddress() != null ? player.getAddress().getAddress().getHostAddress() : "")
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(@NotNull PlayerQuitEvent event) {
        if (!plugin.isChannelReady()) return;
        var player = event.getPlayer();
        var builder = plugin.getProtoBuilder();
        plugin.getStreamHandler().sendMessage(
                builder.newRequest()
                        .setPlayerQuit(MatrixTelemetryProto.PlayerQuitEvent.newBuilder()
                                .setPlayerUuid(builder.uuid(player))
                                .setPlayerName(player.getName())
                                .setQuitReason("")
                                .setTimestamp(builder.currentTimestamp())
                                .build())
                        .build()
        );
    }
}