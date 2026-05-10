package com.admin.system.controller;

import com.admin.system.dto.ApiResponse;
import com.admin.system.dto.LoginRequest;
import com.admin.system.dto.LoginResponse;
import com.admin.system.service.AuthService;
import com.admin.system.util.SMCryptoUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final SMCryptoUtil smCryptoUtil;

    public AuthController(AuthService authService, SMCryptoUtil smCryptoUtil) {
        this.authService = authService;
        this.smCryptoUtil = smCryptoUtil;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ApiResponse.success("登录成功", response);
        } catch (Exception e) {
            return ApiResponse.error(401, e.getMessage());
        }
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        authService.logout(token);
        return ApiResponse.success("登出成功", null);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/current")
    public ApiResponse<LoginResponse> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            LoginResponse response = authService.getCurrentUser(token);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error(401, e.getMessage());
        }
    }

    /**
     * 获取加密公钥（前端用于加密）
     */
    @GetMapping("/keys")
    public ApiResponse<Map<String, String>> getPublicKeys() {
        Map<String, String> keys = new HashMap<>();
        // SM4密钥需要前端用于加密数据
        keys.put("sm4Key", "0123456789abcdef0123456789abcdef");
        return ApiResponse.success(keys);
    }
}
