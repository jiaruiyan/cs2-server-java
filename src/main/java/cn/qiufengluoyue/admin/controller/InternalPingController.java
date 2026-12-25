package cn.qiufengluoyue.admin.controller;

import cn.qiufengluoyue.admin.common.ApiResponse;
import cn.qiufengluoyue.admin.entity.GameServer;
import cn.qiufengluoyue.admin.security.ServerAuthInterceptor;
import cn.qiufengluoyue.admin.service.GameServerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * 供 CS2 ModSharp 插件调用的内部接口示例
 * 所有请求均会先经过 ServerAuthInterceptor 校验 X-Server-Code 和 X-Server-Secret
 */
@RestController
@RequestMapping("/api/internal")
@RequiredArgsConstructor
public class InternalPingController {

    private final GameServerService gameServerService;

    @PostMapping("/ping")
    public ApiResponse<Map<String, Object>> ping(
            HttpServletRequest request,
            @RequestBody(required = false) Map<String, Object> payload) {
        GameServer server = (GameServer) request.getAttribute(ServerAuthInterceptor.ATTR_CURRENT_SERVER);
        Integer onlinePlayers = null;
        if (payload != null && payload.get("onlinePlayers") instanceof Number num) {
            onlinePlayers = num.intValue();
        }
        gameServerService.recordHeartbeat(server.getId(), onlinePlayers);

        return ApiResponse.ok(Map.of(
                "serverCode", server.getServerCode(),
                "serverName", server.getServerName(),
                "serverTime", OffsetDateTime.now().toString()
        ));
    }
}
