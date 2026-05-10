package com.admin.system.service;

import com.admin.system.dto.LoginRequest;
import com.admin.system.dto.LoginResponse;
import com.admin.system.entity.User;
import com.admin.system.repository.UserRepository;
import com.admin.system.util.SMCryptoUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务
 */
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final CaptchaService captchaService;
    private final SMCryptoUtil smCryptoUtil;

    // Token缓存
    private final Cache<String, Long> tokenCache;

    public AuthService(UserRepository userRepository, 
                       CaptchaService captchaService,
                       SMCryptoUtil smCryptoUtil) {
        this.userRepository = userRepository;
        this.captchaService = captchaService;
        this.smCryptoUtil = smCryptoUtil;
        this.tokenCache = Caffeine.newBuilder()
                .expireAfterWrite(24, TimeUnit.HOURS)
                .maximumSize(100000)
                .build();
    }

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        // 验证验证码
        if (!captchaService.validateCaptcha(request.getCaptchaKey(), request.getCaptcha())) {
            throw new RuntimeException("验证码错误或已过期");
        }

        // 解密用户名和密码
        String username;
        String password;
        try {
            username = smCryptoUtil.sm4Decrypt(request.getUsername());
            password = smCryptoUtil.sm4Decrypt(request.getPassword());
        } catch (Exception e) {
            logger.error("解密失败", e);
            throw new RuntimeException("数据解密失败，请检查加密参数");
        }

        logger.debug("登录请求: username={}", username);

        // 查找用户
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }

        // 验证密码（使用SM3哈希比对）
        if (!smCryptoUtil.verifySm3Hash(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 生成Token
        String token = generateToken(user.getId());

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        logger.info("用户登录成功: userId={}, username={}", user.getId(), username);

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        // Token使用SM4加密后返回
        response.setToken(smCryptoUtil.sm4Encrypt(token));

        return response;
    }

    /**
     * 用户登出
     */
    public void logout(String token) {
        if (token != null && !token.isEmpty()) {
            try {
                String decryptedToken = smCryptoUtil.sm4Decrypt(token);
                tokenCache.invalidate(decryptedToken);
                logger.info("用户登出成功");
            } catch (Exception e) {
                logger.warn("登出时Token解密失败", e);
            }
        }
    }

    /**
     * 验证Token
     */
    public Long validateToken(String encryptedToken) {
        if (encryptedToken == null || encryptedToken.isEmpty()) {
            return null;
        }
        try {
            String token = smCryptoUtil.sm4Decrypt(encryptedToken);
            return tokenCache.getIfPresent(token);
        } catch (Exception e) {
            logger.warn("Token验证失败", e);
            return null;
        }
    }

    /**
     * 获取当前用户信息
     */
    public LoginResponse getCurrentUser(String encryptedToken) {
        Long userId = validateToken(encryptedToken);
        if (userId == null) {
            throw new RuntimeException("未登录或登录已过期");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setToken(encryptedToken);

        return response;
    }

    /**
     * 生成Token
     */
    private String generateToken(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenCache.put(token, userId);
        return token;
    }
}
