package cn.qiufengluoyue.admin.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("game_server")
public class GameServer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String serverCode;

    private String serverName;

    private String host;

    private Integer port;

    private String apiSecret;

    /**
     * 1 = 启用, 0 = 禁用
     */
    private Integer status;

    private Integer maxPlayers;

    private Integer onlinePlayers;

    private OffsetDateTime lastHeartbeatAt;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private OffsetDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
