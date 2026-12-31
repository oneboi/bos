package com.oneboi.websockettest.jwt;


import com.oneboi.websockettest.entity.User;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Jwt 服务类，支持 Token 的生成、校验以及与 Redis 的交互
 */
@Service
@Slf4j
public class JwtService {

    private final String secretKey = "eyJzZWNyZXQiOiAiVHdXZFgzUWpiNFdRQUxWVFZzWmFMNlhjTVFuZFVObk9YZ0pJbXdtRXFnPSJ9"; // 秘钥，请替换为安全的秘钥
    private final long accessTokenExpiration = 72 * 3600 * 1000; // Access Token 有效期 1小时（以毫秒为单位）
    private final long refreshTokenExpiration = 72 * 3600 * 1000; // Refresh Token 有效期 1天（以毫秒为单位）

    public JwtService() {
        log.debug("JwtService 初始化");
    }
    @Autowired
    private RedisTokenService redisTokenService;
    /**
     * 生成 Access Token，并保存到 Redis
     *
     * @param user 用户对象
     * @return 生成的 Token
     */
    public String generateToken(User user) {
        String token = Jwts.builder()
                .setSubject(user.getId().toString()) // 设置用户名为 Token 的主体
                .setIssuedAt(new Date()) // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration)) // 过期时间
                .signWith(SignatureAlgorithm.HS256, secretKey) // 使用 HS256 签名算法
                .compact();
        redisTokenService.storeToken(token, user, accessTokenExpiration / 1000);
        return token;
    }

    /**
     * 生成 Refresh Token，并保存到 Redis
     *
     * @param token Old Token
     * @return 生成的 Refresh Token
     */
    public String generateRefreshToken(String token) {
        User user = extractUser(token);
        if (user == null) return null;
        String refreshToken = Jwts.builder()
                .setSubject(user.getId().toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
        redisTokenService.refreshToken(token, user, accessTokenExpiration / 1000);
        return refreshToken;
    }

    /**
     * 解析 Token 并从 Redis 获取对应的用户对象
     *
     * @param token Token
     * @return 用户对象
     */
    public User extractUser(String token) {
        try {
            Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token);
            return redisTokenService.getUser(token);
        } catch (JwtException | IllegalArgumentException e) {
            return null; // 如果 Token 无效或解析失败，返回 null
        }
    }

    /**
     * 校验 Token 的有效性
     *
     * @param token Token
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token);
            return redisTokenService.isTokenValid(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 撤销 Token，从 Redis 中删除对应的用户对象
     * @param token
     */
    public void revokeToken(String token) {
        redisTokenService.revokeToken(token);
    }
}
