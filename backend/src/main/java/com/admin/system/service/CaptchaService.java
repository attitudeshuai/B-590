package com.admin.system.service;

import com.admin.system.dto.CaptchaResponse;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 验证码服务
 */
@Service
public class CaptchaService {

    private static final Logger logger = LoggerFactory.getLogger(CaptchaService.class);

    private final DefaultKaptcha captchaProducer;

    @Value("${captcha.expire:300}")
    private int captchaExpire;

    // 使用Caffeine缓存存储验证码
    private final Cache<String, String> captchaCache;

    public CaptchaService(DefaultKaptcha captchaProducer) {
        this.captchaProducer = captchaProducer;
        this.captchaCache = Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .maximumSize(10000)
                .build();
    }

    /**
     * 生成验证码
     */
    public CaptchaResponse generateCaptcha() {
        try {
            // 生成验证码文本
            String captchaText = captchaProducer.createText();
            
            // 生成验证码图片
            BufferedImage image = captchaProducer.createImage(captchaText);
            
            // 转换为Base64
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "png", outputStream);
            String base64Image = Base64.getEncoder().encodeToString(outputStream.toByteArray());
            
            // 生成唯一标识
            String captchaKey = UUID.randomUUID().toString().replace("-", "");
            
            // 存入缓存
            captchaCache.put(captchaKey, captchaText.toLowerCase());
            
            logger.debug("生成验证码: key={}, text={}", captchaKey, captchaText);
            
            // 返回结果
            CaptchaResponse response = new CaptchaResponse();
            response.setCaptchaKey(captchaKey);
            response.setCaptchaImage("data:image/png;base64," + base64Image);
            
            return response;
        } catch (Exception e) {
            logger.error("生成验证码失败", e);
            throw new RuntimeException("生成验证码失败");
        }
    }

    /**
     * 验证验证码
     */
    public boolean validateCaptcha(String captchaKey, String captchaCode) {
        if (captchaKey == null || captchaCode == null) {
            return false;
        }
        
        String storedCode = captchaCache.getIfPresent(captchaKey);
        if (storedCode == null) {
            logger.debug("验证码已过期或不存在: key={}", captchaKey);
            return false;
        }
        
        // 验证后删除
        captchaCache.invalidate(captchaKey);
        
        boolean valid = storedCode.equalsIgnoreCase(captchaCode);
        logger.debug("验证码验证结果: key={}, valid={}", captchaKey, valid);
        
        return valid;
    }
}
