package com.admin.system.config;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * 验证码配置
 */
@Configuration
public class CaptchaConfig {

    @Bean
    public DefaultKaptcha captchaProducer() {
        DefaultKaptcha kaptcha = new DefaultKaptcha();
        Properties properties = new Properties();
        
        // 图片边框
        properties.setProperty("kaptcha.border", "no");
        
        // 字体颜色
        properties.setProperty("kaptcha.textproducer.font.color", "blue");
        
        // 图片宽度
        properties.setProperty("kaptcha.image.width", "150");
        
        // 图片高度
        properties.setProperty("kaptcha.image.height", "50");
        
        // 字体大小
        properties.setProperty("kaptcha.textproducer.font.size", "40");
        
        // 验证码长度
        properties.setProperty("kaptcha.textproducer.char.length", "4");
        
        // 字体
        properties.setProperty("kaptcha.textproducer.font.names", "Arial,Courier");
        
        // 干扰线颜色
        properties.setProperty("kaptcha.noise.color", "gray");
        
        // 背景颜色渐变开始
        properties.setProperty("kaptcha.background.clear.from", "white");
        
        // 背景颜色渐变结束
        properties.setProperty("kaptcha.background.clear.to", "white");
        
        // 字符间距
        properties.setProperty("kaptcha.textproducer.char.space", "5");

        Config config = new Config(properties);
        kaptcha.setConfig(config);
        return kaptcha;
    }
}
