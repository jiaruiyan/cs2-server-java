package cn.qiufengluoyue.admin.dto;

import cn.qiufengluoyue.admin.entity.GameServer;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class ServerVO {

    private Long id;
    private String serverCode;
    private String serverName;
    private String host;
    private Integer port;
    private String maskedSecret;
    private String apiSecret;
    private Integer status;
    private Integer maxPlayers;
    private Integer onlinePlayers;
    private OffsetDateTime lastHeartbeatAt;
    private String remark;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static ServerVO fromEntity(GameServer entity, boolean includePlainSecret) {
        ServerVO vo = new ServerVO();
        vo.setId(entity.getId());
        vo.setServerCode(entity.getServerCode());
        vo.setServerName(entity.getServerName());
        vo.setHost(entity.getHost());
        vo.setPort(entity.getPort());
        vo.setMaskedSecret(maskSecret(entity.getApiSecret()));
        if (includePlainSecret) {
            vo.setApiSecret(entity.getApiSecret());
        }
        vo.setStatus(entity.getStatus());
        vo.setMaxPlayers(entity.getMaxPlayers());
        vo.setOnlinePlayers(entity.getOnlinePlayers());
        vo.setLastHeartbeatAt(entity.getLastHeartbeatAt());
        vo.setRemark(entity.getRemark());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private static String maskSecret(String secret) {
        if (secret == null || secret.length() <= 12) {
            return "****";
        }
        return secret.substring(0, 7) + "****************" + secret.substring(secret.length() - 4);
    }
}
