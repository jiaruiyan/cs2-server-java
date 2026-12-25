package cn.qiufengluoyue.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.qiufengluoyue.admin.common.ApiResponse;
import cn.qiufengluoyue.admin.dto.ServerCreateRequest;
import cn.qiufengluoyue.admin.dto.ServerUpdateRequest;
import cn.qiufengluoyue.admin.dto.ServerVO;
import cn.qiufengluoyue.admin.service.GameServerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/servers")
@RequiredArgsConstructor
public class AdminServerController {

    private final GameServerService gameServerService;

    @GetMapping
    public ApiResponse<Page<ServerVO>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.ok(gameServerService.pageServers(current, size, keyword, status));
    }

    @PostMapping
    public ApiResponse<ServerVO> create(@Valid @RequestBody ServerCreateRequest request) {
        return ApiResponse.ok("创建成功，请妥善保存服务器密钥", gameServerService.createServer(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ServerVO> update(@PathVariable Long id, @Valid @RequestBody ServerUpdateRequest request) {
        return ApiResponse.ok("更新成功", gameServerService.updateServer(id, request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        gameServerService.updateStatus(id, body.get("status"));
        return ApiResponse.ok("状态已更新", null);
    }

    @PostMapping("/{id}/rotate-secret")
    public ApiResponse<ServerVO> rotateSecret(@PathVariable Long id) {
        return ApiResponse.ok("密钥已重置", gameServerService.rotateSecret(id));
    }

    @GetMapping("/{id}/secret")
    public ApiResponse<Map<String, String>> revealSecret(@PathVariable Long id) {
        return ApiResponse.ok(Map.of("apiSecret", gameServerService.revealSecret(id)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        gameServerService.deleteServer(id);
        return ApiResponse.ok("删除成功", null);
    }
}
