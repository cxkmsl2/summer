package com.factory.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
public class TokenStoreService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Value("${jwt.expiration:86400000}")
    private long expiration;

    private static final String TOKEN_PREFIX = "token:";

    public void saveToken(String token, Long userId) {
        stringRedisTemplate.opsForValue()
                .set(TOKEN_PREFIX + token, String.valueOf(userId), expiration, TimeUnit.MILLISECONDS);
    }

    public boolean isTokenValid(String token) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(TOKEN_PREFIX + token));
    }

    public void removeToken(String token) {
        stringRedisTemplate.delete(TOKEN_PREFIX + token);
    }

    public void removeAllUserTokens(Long userId) {
        Set<String> keys = stringRedisTemplate.keys(TOKEN_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            for (String key : keys) {
                String uid = stringRedisTemplate.opsForValue().get(key);
                if (String.valueOf(userId).equals(uid)) {
                    stringRedisTemplate.delete(key);
                }
            }
        }
    }
}
