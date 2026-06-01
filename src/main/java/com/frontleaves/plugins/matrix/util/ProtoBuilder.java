package com.frontleaves.plugins.matrix.util;

import com.frontleaves.plugins.matrix.grpc.generated.MatrixTelemetryProto;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Protobuf 消息构建工具类，封装通用的请求构建逻辑。
 *
 * @author xiao_lfeng
 * @version 1.0.0
 */
public final class ProtoBuilder {

    private final String serverName;

    public ProtoBuilder(@NotNull String serverName) {
        this.serverName = serverName;
    }

    /**
     * 创建带 serverName 的请求构建器。
     *
     * @return 已设置 serverName 的请求构建器
     */
    public MatrixTelemetryProto.MatrixTelemetryRequest.Builder newRequest() {
        return MatrixTelemetryProto.MatrixTelemetryRequest.newBuilder()
                .setServerName(serverName);
    }

    /**
     * 创建带 serverName、tickNumber 和 timestamp 的请求构建器。
     *
     * @param tickNumber tick 序号
     * @return 已设置 serverName、tickNumber 和 timestamp 的请求构建器
     */
    public MatrixTelemetryProto.MatrixTelemetryRequest.Builder newTickRequest(long tickNumber) {
        return MatrixTelemetryProto.MatrixTelemetryRequest.newBuilder()
                .setServerName(serverName)
                .setTickNumber(tickNumber)
                .setTimestamp(System.currentTimeMillis());
    }

    /**
     * 获取当前时间戳（毫秒级 Unix 时间戳）。
     *
     * @return 当前时间戳
     */
    public long currentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * 获取玩家的 UUID 字符串表示。
     *
     * @param player 目标玩家
     * @return UUID 字符串
     */
    public String uuid(@NotNull Player player) {
        return player.getUniqueId().toString();
    }
}