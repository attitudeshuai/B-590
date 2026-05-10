package com.admin.system.service;

import com.admin.system.dto.UpdateUserRequest;
import com.admin.system.dto.UserDTO;
import com.admin.system.entity.User;
import com.admin.system.repository.UserRepository;
import com.admin.system.util.SMCryptoUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务
 */
@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final SMCryptoUtil smCryptoUtil;

    public UserService(UserRepository userRepository, SMCryptoUtil smCryptoUtil) {
        this.userRepository = userRepository;
        this.smCryptoUtil = smCryptoUtil;
    }

    /**
     * 获取所有用户列表
     */
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取用户
     */
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return convertToDTO(user);
    }

    /**
     * 更新用户信息
     */
    @Transactional
    public UserDTO updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }

        User savedUser = userRepository.save(user);
        logger.info("用户信息更新成功: userId={}", id);
        return convertToDTO(savedUser);
    }

    /**
     * 更新用户角色（仅管理员可操作）
     */
    @Transactional
    public UserDTO updateUserRole(Long userId, String role, Long operatorId) {
        // 检查操作者是否为管理员
        User operator = userRepository.findById(operatorId)
                .orElseThrow(() -> new RuntimeException("操作用户不存在"));
        
        if (!"admin".equals(operator.getRole())) {
            throw new RuntimeException("无权限修改用户角色");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("目标用户不存在"));

        // 不能修改自己的角色
        if (userId.equals(operatorId)) {
            throw new RuntimeException("不能修改自己的角色");
        }

        user.setRole(role);
        User savedUser = userRepository.save(user);
        logger.info("用户角色更新成功: userId={}, newRole={}, operatorId={}", userId, role, operatorId);
        return convertToDTO(savedUser);
    }

    /**
     * 更新用户状态（仅管理员可操作）
     */
    @Transactional
    public UserDTO updateUserStatus(Long userId, Integer status, Long operatorId) {
        // 检查操作者是否为管理员
        User operator = userRepository.findById(operatorId)
                .orElseThrow(() -> new RuntimeException("操作用户不存在"));
        
        if (!"admin".equals(operator.getRole())) {
            throw new RuntimeException("无权限修改用户状态");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("目标用户不存在"));

        // 不能禁用自己
        if (userId.equals(operatorId)) {
            throw new RuntimeException("不能修改自己的状态");
        }

        user.setStatus(status);
        User savedUser = userRepository.save(user);
        logger.info("用户状态更新成功: userId={}, newStatus={}, operatorId={}", userId, status, operatorId);
        return convertToDTO(savedUser);
    }

    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 验证旧密码
        if (!smCryptoUtil.verifySm3Hash(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        // 设置新密码
        user.setPassword(smCryptoUtil.sm3Hash(newPassword));
        userRepository.save(user);
        logger.info("用户密码修改成功: userId={}", userId);
    }

    /**
     * 转换为DTO
     */
    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setAvatar(user.getAvatar());
        dto.setStatus(user.getStatus());
        dto.setRole(user.getRole());
        dto.setCreateTime(user.getCreateTime());
        dto.setLastLoginTime(user.getLastLoginTime());
        return dto;
    }
}
