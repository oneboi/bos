package com.oneboi.websockettest.jwt;


import com.oneboi.websockettest.entity.User;
import com.oneboi.websockettest.factory.RedisFactory;
import org.springframework.stereotype.Component;

/**
 * Redis Token 服务，用于存储和验证 AccessToken 和 RefreshToken
 */
@Component
public class RedisTokenService {

    private final RedisFactory redisFactory;

    public RedisTokenService() {
        this.redisFactory = RedisFactory.getInstance();
    }

    private static final String ACCESS_TOKEN_PREFIX = "bos:auth:token:";

    /**
     * 存储 AccessToken 或 RefreshToken
     *
     * @param token            令牌
     * @param user         用户名
     * @param expirationSeconds 过期时间（秒）
     */
    public void storeToken(String token, User user, long expirationSeconds) {
        redisFactory.setModel(ACCESS_TOKEN_PREFIX + token, user, expirationSeconds);
    }

    /**
     * 验证 Token 是否有效
     *
     * @param token 令牌
     * @return 是否有效
     */
    public boolean isTokenValid(String token) {
        return redisFactory.exists(ACCESS_TOKEN_PREFIX + token);
    }

    /**
     * 从 Token 获取用户名
     *
     * @param token 令牌
     * @return 用户名
     */
    public User getUser(String token) {
        return redisFactory.getModel(ACCESS_TOKEN_PREFIX + token);
    }

    /**
     * 刷新 Token（重置过期时间）
     *
     * @param token 新令牌
     * @param newExpirationSeconds 新的过期时间（秒）
     * @return 刷新是否成功
     */
    public boolean refreshToken(String token, User user, long newExpirationSeconds) {
        storeToken(token, user, newExpirationSeconds);
        return true;
    }

    /**
     * 撤销 Token
     *
     * @param token 令牌
     */
    public void revokeToken(String token) {
        redisFactory.delete(ACCESS_TOKEN_PREFIX + token);
    }
}