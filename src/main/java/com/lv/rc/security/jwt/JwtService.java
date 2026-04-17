package com.lv.rc.security.jwt;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 一个轻量级 JWT 工具（HS256），避免引入额外依赖。
 * 说明：仅用于本项目内部的鉴权演示/开发用途。
 */
@Component
public class JwtService {

    private final Gson gson = new Gson();

    private final String secret;
    private final long expirationMs;

    public JwtService(
            @Value("${rc.security.jwt.secret}") String secret,
            @Value("${rc.security.jwt.expiration-ms:86400000}") long expirationMs
    ) {
        this.secret = secret;
        this.expirationMs = expirationMs;
    }

    public String generateToken(Integer userId, String role) {
        String normalizedRole = (role == null || role.isBlank()) ? "USER" : role.trim().toUpperCase();

        long nowMs = System.currentTimeMillis();
        long expMs = nowMs + expirationMs;

        String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        JsonObject payload = new JsonObject();
        payload.addProperty("sub", userId);
        payload.addProperty("role", normalizedRole);
        payload.addProperty("iat", nowMs);
        payload.addProperty("exp", expMs);

        String headerB64 = base64UrlEncode(headerJson.getBytes(StandardCharsets.UTF_8));
        String payloadB64 = base64UrlEncode(gson.toJson(payload).getBytes(StandardCharsets.UTF_8));

        String unsigned = headerB64 + "." + payloadB64;
        byte[] signatureBytes = hmacSha256(unsigned.getBytes(StandardCharsets.UTF_8), secret.getBytes(StandardCharsets.UTF_8));
        String signatureB64 = base64UrlEncode(signatureBytes);

        return unsigned + "." + signatureB64;
    }

    public boolean validateToken(String token) {
        try {
            JwtParts parts = parseParts(token);
            byte[] expectedSignature = hmacSha256(parts.unsignedBytes, secret.getBytes(StandardCharsets.UTF_8));
            byte[] providedSignature = base64UrlDecode(parts.signatureB64);
            if (!java.security.MessageDigest.isEqual(expectedSignature, providedSignature)) {
                return false;
            }

            JsonObject payload = gson.fromJson(new String(base64UrlDecode(parts.payloadB64), StandardCharsets.UTF_8), JsonObject.class);
            JsonElement expEl = payload.get("exp");
            if (expEl == null || expEl.isJsonNull()) {
                return false;
            }
            long expMs = expEl.getAsLong();
            return System.currentTimeMillis() < expMs;
        } catch (Exception e) {
            return false;
        }
    }

    public Integer extractUserId(String token) {
        JwtParts parts = parseParts(token);
        JsonObject payload = gson.fromJson(new String(base64UrlDecode(parts.payloadB64), StandardCharsets.UTF_8), JsonObject.class);
        JsonElement subEl = payload.get("sub");
        if (subEl == null || subEl.isJsonNull()) return null;
        return subEl.getAsInt();
    }

    public String extractRole(String token) {
        JwtParts parts = parseParts(token);
        JsonObject payload = gson.fromJson(new String(base64UrlDecode(parts.payloadB64), StandardCharsets.UTF_8), JsonObject.class);
        JsonElement roleEl = payload.get("role");
        if (roleEl == null || roleEl.isJsonNull()) return null;
        return roleEl.getAsString();
    }

    private static class JwtParts {
        final String headerB64;
        final String payloadB64;
        final String signatureB64;
        final byte[] unsignedBytes;

        JwtParts(String headerB64, String payloadB64, String signatureB64, byte[] unsignedBytes) {
            this.headerB64 = headerB64;
            this.payloadB64 = payloadB64;
            this.signatureB64 = signatureB64;
            this.unsignedBytes = unsignedBytes;
        }
    }

    private JwtParts parseParts(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid JWT format");
        }
        String headerB64 = parts[0];
        String payloadB64 = parts[1];
        String signatureB64 = parts[2];
        String unsigned = headerB64 + "." + payloadB64;
        return new JwtParts(headerB64, payloadB64, signatureB64, unsigned.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] hmacSha256(byte[] data, byte[] secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static byte[] base64UrlDecode(String b64Url) {
        return Base64.getUrlDecoder().decode(b64Url);
    }
}

