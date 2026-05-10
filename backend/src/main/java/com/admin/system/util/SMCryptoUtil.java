package com.admin.system.util;

import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.security.Security;

/**
 * 国密加密工具类
 * SM2: 非对称加密，用于加密敏感数据（如密码）
 * SM4: 对称加密，用于加密一般数据
 */
@Component
public class SMCryptoUtil {

    private static final Logger logger = LoggerFactory.getLogger(SMCryptoUtil.class);

    @Value("${sm.crypto.sm4-key}")
    private String sm4Key;

    private SM4 sm4;

    @PostConstruct
    public void init() {
        // 添加BouncyCastle提供者
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
        
        // 初始化SM4 - 密钥是十六进制字符串，需要解码为字节数组
        // 32个十六进制字符 = 16字节密钥
        byte[] key = HexUtil.decodeHex(sm4Key);
        this.sm4 = SmUtil.sm4(key);
        
        logger.info("国密加密工具初始化完成, 密钥长度: {} 字节", key.length);
    }

    /**
     * SM4加密
     */
    public String sm4Encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }
        try {
            return sm4.encryptHex(plainText);
        } catch (Exception e) {
            logger.error("SM4加密失败", e);
            throw new RuntimeException("加密失败");
        }
    }

    /**
     * SM4解密
     */
    public String sm4Decrypt(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) {
            return cipherText;
        }
        try {
            return sm4.decryptStr(cipherText);
        } catch (Exception e) {
            logger.error("SM4解密失败", e);
            throw new RuntimeException("解密失败");
        }
    }

    /**
     * SM3哈希（用于密码存储）
     */
    public String sm3Hash(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        return SmUtil.sm3(input);
    }

    /**
     * 验证SM3哈希
     */
    public boolean verifySm3Hash(String input, String hash) {
        if (input == null || hash == null) {
            return false;
        }
        return hash.equals(sm3Hash(input));
    }
}
