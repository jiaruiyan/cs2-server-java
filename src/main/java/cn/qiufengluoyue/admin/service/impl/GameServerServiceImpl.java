package cn.qiufengluoyue.admin.service.impl;

import cn.qiufengluoyue.admin.common.BusinessException;
import cn.qiufengluoyue.admin.dto.ServerCreateRequest;
import cn.qiufengluoyue.admin.dto.ServerUpdateRequest;
import cn.qiufengluoyue.admin.dto.ServerVO;
import cn.qiufengluoyue.admin.entity.GameServer;
import cn.qiufengluoyue.admin.mapper.GameServerMapper;
import cn.qiufengluoyue.admin.service.GameServerService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GameServerServiceImpl implements GameServerService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String SECRET_PREFIX = "ms_srv_";

    private final GameServerMapper gameServerMapper;

    @Override
    public Page<ServerVO> pageServers(long current, long size, String keyword, Integer status) {
        LambdaQueryWrapper<GameServer> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(GameServer::getServerCode, keyword)
                    .or()
                    .like(GameServer::getServerName, keyword)
                    .or()
                    .like(GameServer::getHost, keyword));
        }
        if (status != null) {
            wrapper.eq(GameServer::getStatus, status);
        }
        wrapper.orderByDesc(GameServer::getId);

        Page<GameServer> entityPage = gameServerMapper.selectPage(new Page<>(current, size), wrapper);
        Page<ServerVO> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        List<ServerVO> records = entityPage.getRecords().stream()
                .map(entity -> ServerVO.fromEntity(entity, false))
                .toList();
        voPage.setRecords(records);
        return voPage;
    }

    @Override
    public ServerVO createServer(ServerCreateRequest request) {
        boolean exists = gameServerMapper.exists(
                Wrappers.<GameServer>lambdaQuery()
                        .eq(GameServer::getServerCode, request.getServerCode().trim())
        );
        if (exists) {
            throw new BusinessException("服务器编码已存在: " + request.getServerCode());
        }

        GameServer server = new GameServer();
        server.setServerCode(request.getServerCode().trim());
        server.setServerName(request.getServerName().trim());
        server.setHost(request.getHost().trim());
        server.setPort(request.getPort() != null ? request.getPort() : 27015);
        server.setMaxPlayers(request.getMaxPlayers() != null ? request.getMaxPlayers() : 64);
        server.setOnlinePlayers(0);
        server.setStatus(1);
        server.setApiSecret(generateSecret());
        server.setRemark(request.getRemark());

        gameServerMapper.insert(server);
        return ServerVO.fromEntity(server, true);
    }

    @Override
    public ServerVO updateServer(Long id, ServerUpdateRequest request) {
        GameServer server = requireById(id);
        server.setServerName(request.getServerName().trim());
        server.setHost(request.getHost().trim());
        if (request.getPort() != null) {
            server.setPort(request.getPort());
        }
        if (request.getMaxPlayers() != null) {
            server.setMaxPlayers(request.getMaxPlayers());
        }
        if (request.getStatus() != null) {
            server.setStatus(request.getStatus());
        }
        server.setRemark(request.getRemark());

        gameServerMapper.updateById(server);
        return ServerVO.fromEntity(server, false);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        requireById(id);
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("无效的服务器状态");
        }
        gameServerMapper.update(null, new LambdaUpdateWrapper<GameServer>()
                .eq(GameServer::getId, id)
                .set(GameServer::getStatus, status));
    }

    @Override
    public void deleteServer(Long id) {
        requireById(id);
        gameServerMapper.deleteById(id);
    }

    @Override
    public ServerVO rotateSecret(Long id) {
        GameServer server = requireById(id);
        String newSecret = generateSecret();
        gameServerMapper.update(null, new LambdaUpdateWrapper<GameServer>()
                .eq(GameServer::getId, id)
                .set(GameServer::getApiSecret, newSecret));
        server.setApiSecret(newSecret);
        return ServerVO.fromEntity(server, true);
    }

    @Override
    public String revealSecret(Long id) {
        return requireById(id).getApiSecret();
    }

    @Override
    public GameServer authenticateServer(String serverCode, String apiSecret) {
        if (!StringUtils.hasText(serverCode) || !StringUtils.hasText(apiSecret)) {
            return null;
        }
        GameServer server = gameServerMapper.selectOne(
                Wrappers.<GameServer>lambdaQuery()
                        .eq(GameServer::getServerCode, serverCode.trim())
        );
        if (server == null || server.getStatus() == null || server.getStatus() != 1) {
            return null;
        }
        byte[] expected = server.getApiSecret().getBytes(StandardCharsets.UTF_8);
        byte[] actual = apiSecret.trim().getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, actual)) {
            return null;
        }
        return server;
    }

    @Override
    public void recordHeartbeat(Long serverId, Integer onlinePlayers) {
        LambdaUpdateWrapper<GameServer> wrapper = new LambdaUpdateWrapper<GameServer>()
                .eq(GameServer::getId, serverId)
                .set(GameServer::getLastHeartbeatAt, OffsetDateTime.now());
        if (onlinePlayers != null && onlinePlayers >= 0) {
            wrapper.set(GameServer::getOnlinePlayers, onlinePlayers);
        }
        gameServerMapper.update(null, wrapper);
    }

    private GameServer requireById(Long id) {
        GameServer server = gameServerMapper.selectById(id);
        if (server == null) {
            throw new BusinessException(404, "服务器不存在: " + id);
        }
        return server;
    }

    private static String generateSecret() {
        byte[] bytes = new byte[24];
        SECURE_RANDOM.nextBytes(bytes);
        return SECRET_PREFIX + HexFormat.of().formatHex(bytes);
    }
}
