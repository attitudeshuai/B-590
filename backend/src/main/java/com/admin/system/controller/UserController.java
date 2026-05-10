package com.admin.system.controller;

import com.admin.system.annotation.OperationLog;
import com.admin.system.dto.*;
import com.admin.system.enums.OperationType;
import com.admin.system.service.AuthService;
import com.admin.system.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    /**
     * 获取所有用户列表
     */
    @GetMapping
    public ApiResponse<List<UserDTO>> getAllUsers(
            @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = authService.validateToken(token);
        if (userId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }
        List<UserDTO> users = userService.getAllUsers();
        return ApiResponse.success(users);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public ApiResponse<UserDTO> getProfile(
            @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = authService.validateToken(token);
        if (userId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }
        UserDTO user = userService.getUserById(userId);
        return ApiResponse.success(user);
    }

    /**
     * 更新当前用户信息
     */
    @PutMapping("/profile")
    public ApiResponse<UserDTO> updateProfile(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody UpdateUserRequest request) {
        Long userId = authService.validateToken(token);
        if (userId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }
        UserDTO user = userService.updateUser(userId, request);
        return ApiResponse.success("更新成功", user);
    }

    /**
     * 更新用户角色（仅管理员）
     */
    @OperationLog(type = OperationType.UPDATE_ROLE, description = "更新用户角色")
    @PutMapping("/role")
    public ApiResponse<UserDTO> updateRole(
            @RequestHeader(value = "Authorization", required = false) String token,
            @Valid @RequestBody UpdateRoleRequest request) {
        Long operatorId = authService.validateToken(token);
        if (operatorId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }
        try {
            UserDTO user = userService.updateUserRole(request.getUserId(), request.getRole(), operatorId);
            return ApiResponse.success("角色更新成功", user);
        } catch (Exception e) {
            return ApiResponse.error(403, e.getMessage());
        }
    }

    /**
     * 更新用户状态（仅管理员）
     */
    @OperationLog(type = OperationType.UPDATE_STATUS, description = "更新用户状态")
    @PutMapping("/status")
    public ApiResponse<UserDTO> updateStatus(
            @RequestHeader(value = "Authorization", required = false) String token,
            @Valid @RequestBody UpdateStatusRequest request) {
        Long operatorId = authService.validateToken(token);
        if (operatorId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }
        try {
            UserDTO user = userService.updateUserStatus(request.getUserId(), request.getStatus(), operatorId);
            return ApiResponse.success("状态更新成功", user);
        } catch (Exception e) {
            return ApiResponse.error(403, e.getMessage());
        }
    }

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/{id}")
    public ApiResponse<UserDTO> getUserById(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long id) {
        Long userId = authService.validateToken(token);
        if (userId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }
        try {
            UserDTO user = userService.getUserById(id);
            return ApiResponse.success(user);
        } catch (Exception e) {
            return ApiResponse.error(404, e.getMessage());
        }
    }
}
