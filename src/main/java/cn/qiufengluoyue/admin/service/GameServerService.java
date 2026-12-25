package cn.qiufengluoyue.admin.service;

import cn.qiufengluoyue.admin.dto.ServerCreateRequest;
import cn.qiufengluoyue.admin.dto.ServerUpdateRequest;
import cn.qiufengluoyue.admin.dto.ServerVO;
import cn.qiufengluoyue.admin.entity.GameServer;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface GameServerService {

    Page<ServerVO> pageServers(long current, long size, String keyword, Integer status);

    ServerVO createServer(ServerCreateRequest request);

    ServerVO updateServer(Long id, ServerUpdateRequest request);

    void updateStatus(Long id, Integer status);

    void deleteServer(Long id);

    ServerVO rotateSecret(Long id);

    String revealSecret(Long id);

    GameServer authenticateServer(String serverCode, String apiSecret);

    void recordHeartbeat(Long serverId, Integer onlinePlayers);
}
