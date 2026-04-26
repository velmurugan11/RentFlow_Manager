package com.rentFlow.Manager.webhook;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * Validates every inbound request to /api/webhooks/whatsapp/** using
 * Twilio's HMAC-SHA1 signature scheme.
 *
 * Algorithm:
 *   1. Concatenate full URL + sorted POST param key-value pairs
 *   2. HMAC-SHA1 with Twilio Auth Token as key
 *   3. Base64 encode
 *   4. Compare with X-Twilio-Signature header
 */
@Component
@Order(1)
@Slf4j
public class TwilioSignatureFilter implements Filter {

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.signature-validation-enabled:true}")
    private boolean validationEnabled;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if (!request.getRequestURI().startsWith("/api/webhooks/whatsapp")) {
            chain.doFilter(req, res);
            return;
        }

        if (!validationEnabled) {
            log.warn("⚠️ Twilio signature validation DISABLED — dev mode only");
            chain.doFilter(req, res);
            return;
        }

        String twilioSignature = request.getHeader("X-Twilio-Signature");
        if (twilioSignature == null) {
            log.warn("Missing X-Twilio-Signature from {}", request.getRemoteAddr());
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Missing Twilio signature");
            return;
        }

        try {
            String fullUrl = getFullUrl(request);
            Map<String, String> params = extractParams(request);
            String computed = computeSignature(authToken, fullUrl, params);

            if (!safeEquals(computed, twilioSignature)) {
                log.warn("Invalid Twilio signature for URL: {}", fullUrl);
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid Twilio signature");
                return;
            }

            chain.doFilter(req, res);

        } catch (Exception e) {
            log.error("Signature validation error: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Signature validation failed");
        }
    }

    private String getFullUrl(HttpServletRequest request) {
        StringBuilder url = new StringBuilder(request.getRequestURL());
        String query = request.getQueryString();
        if (query != null) url.append("?").append(query);
        return url.toString();
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> extractParams(HttpServletRequest request) {
        return request.getParameterMap().entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> e.getValue()[0],
                (a, b) -> a,
                TreeMap::new     // sorted for deterministic ordering
            ));
    }

    private String computeSignature(String authToken, String url,
                                     Map<String, String> params) throws Exception {
        // Build the string to sign: URL + sorted param pairs
        StringBuilder sb = new StringBuilder(url);
        params.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(e -> sb.append(e.getKey()).append(e.getValue()));

        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(authToken.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
        byte[] hash = mac.doFinal(sb.toString().getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hash);
    }

    /** Constant-time comparison to prevent timing attacks */
    private boolean safeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}