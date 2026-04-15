package com.campus.express.security;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class TokenService {

    private static final String SECRET = "campus-express-secret-key-2024";
    private static final String ALGORITHM = "HmacSHA256";
    private static final long EXPIRE_TIME = 7 * 24 * 60 * 60 * 1000L;

    public String createToken(LoginUser loginUser) {
        long expireTime = System.currentTimeMillis() + EXPIRE_TIME;
        String data = loginUser.getUserId() + "," + loginUser.getRole() + "," + expireTime;
        String signature = sign(data);
        String tokenData = Base64.getUrlEncoder().withoutPadding().encodeToString(data.getBytes(StandardCharsets.UTF_8));
        return tokenData + "." + signature;
    }

    public LoginUser parseToken(String authorization) {
        if (authorization == null || !authorization.contains(".")) {
            return null;
        }
        // 去掉 "Bearer " 前缀（如果有的话）
        if (authorization.startsWith("Bearer ")) {
            authorization = authorization.substring(7);
        }
        String[] parts = authorization.split("\\.");
        if (parts.length != 2) {
            return null;
        }
        String tokenData;
        try {
            tokenData = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
        if (!verifySignature(tokenData, parts[1])) {
            return null;
        }
        try {
            String[] fields = tokenData.split(",");
            long expireTime = Long.parseLong(fields[2]);
            if (System.currentTimeMillis() > expireTime) {
                return null;
            }
            Long userId = Long.parseLong(fields[0]);
            Integer role = Integer.parseInt(fields[1]);
            return new LoginUser(userId, role);
        } catch (Exception e) {
            return null;
        }
    }

    public void removeToken(String authorization) {
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            mac.init(keySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            return "";
        }
    }

    private boolean verifySignature(String data, String signature) {
        return sign(data).equals(signature);
    }
}
