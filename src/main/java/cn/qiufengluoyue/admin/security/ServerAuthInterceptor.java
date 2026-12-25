package cn.qiufengluoyue.admin.security;

import tools.jackson.databind.ObjectMapper;
import cn.qiufengluoyue.admin.common.ApiResponse;
import cn.qiufengluoyue.admin.entity.GameServer;
import cn.qiufengluoyue.admin.service.GameServerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 拦截所有游戏服内部通信接口 (/api/internal/**)
 * 必须携带有效的 X-Server-Code 与 X-Server-Secret 请求头，否则直接拒绝访问
 */
@Component
@RequiredArgsConstructor
public class ServerAuthInterceptor implements HandlerInterceptor {

    public static final String HEADER_SERVER_CODE = "X-Server-Code";
    public static final String HEADER_SERVER_SECRET = "X-Server-Secret";
    public static final String ATTR_CURRENT_SERVER = "currentServer";

    private final GameServerService gameServerService;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String serverCode = request.getHeader(HEADER_SERVER_CODE);
        String apiSecret = request.getHeader(HEADER_SERVER_SECRET);

        GameServer server = gameServerService.authenticateServer(serverCode, apiSecret);
        if (server == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            ApiResponse<Void> body = ApiResponse.fail(401, "拒绝访问：无效的服务器编码或通信密钥，或服务器已被禁用");
            response.getWriter().write(objectMapper.writeValueAsString(body));
            return false;
        }

        request.setAttribute(ATTR_CURRENT_SERVER, server);
        return true;
    }
}
