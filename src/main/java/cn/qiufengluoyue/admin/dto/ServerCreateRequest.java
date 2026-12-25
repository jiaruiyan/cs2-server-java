package cn.qiufengluoyue.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ServerCreateRequest {

    @NotBlank(message = "服务器编码不能为空")
    @Size(min = 2, max = 64, message = "服务器编码长度需在 2~64 之间")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "服务器编码仅支持字母、数字、下划线和短横线")
    private String serverCode;

    @NotBlank(message = "服务器名称不能为空")
    @Size(max = 128, message = "服务器名称不能超过 128 个字符")
    private String serverName;

    @NotBlank(message = "服务器地址不能为空")
    @Size(max = 128, message = "服务器地址不能超过 128 个字符")
    private String host;

    @Min(value = 1, message = "端口号不能小于 1")
    @Max(value = 65535, message = "端口号不能大于 65535")
    private Integer port = 27015;

    @Min(value = 1, message = "最大人数不能小于 1")
    @Max(value = 256, message = "最大人数不能大于 256")
    private Integer maxPlayers = 64;

    @Size(max = 512, message = "备注不能超过 512 个字符")
    private String remark;
}
