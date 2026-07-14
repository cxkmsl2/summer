package com.factory.service;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CaptchaService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Value("${captcha.expire-minutes:5}")
    private int expireMinutes;

    @Value("${captcha.length:4}")
    private int captchaLength;

    private static final String CAPTCHA_PREFIX = "captcha:";

    public Map<String, String> generate() {
        String key = UUID.randomUUID().toString().replace("-", "");
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(130, 48, captchaLength, 5);
        String code = captcha.getCode();
        String imageBase64 = Base64.getEncoder().encodeToString(captcha.getImageBytes());

        stringRedisTemplate.opsForValue()
                .set(CAPTCHA_PREFIX + key, code, expireMinutes, TimeUnit.MINUTES);

        return Map.of("captchaKey", key, "captchaImage", "data:image/png;base64," + imageBase64);
    }

    public boolean verify(String key, String code) {
        if (key == null || code == null) {
            return false;
        }
        String redisKey = CAPTCHA_PREFIX + key;
        String stored = stringRedisTemplate.opsForValue().get(redisKey);
        stringRedisTemplate.delete(redisKey);
        return code.equalsIgnoreCase(stored);
    }
}
