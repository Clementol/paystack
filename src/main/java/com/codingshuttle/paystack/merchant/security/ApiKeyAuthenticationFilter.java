package com.codingshuttle.paystack.merchant.security;

import com.codingshuttle.paystack.common.exception.RateLimitException;
import com.codingshuttle.paystack.common.ratelimit.RateLimitResult;
import com.codingshuttle.paystack.common.ratelimit.RateLimiter;
import com.codingshuttle.paystack.merchant.cache.ApiKeyCache;
import com.codingshuttle.paystack.merchant.cache.ApiKeyCacheEntry;
import com.codingshuttle.paystack.merchant.entity.ApiKey;
import com.codingshuttle.paystack.merchant.repository.ApiKeyRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    public static final String BASIC_PREFIX = "Basic ";
    private final ApiKeyRepository apiKeyRepository;
    private final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();
    private final MerchantContext merchantContext;
    private final HandlerExceptionResolver handlerExceptionResolver;
    private final ApiKeyCache apiKeyCache;
    private final RateLimiter rateLimiter;

    @Value("${app.rate-limit.use-case.api-key.request-per-minute:60}")
    private Integer requestPerMinute;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        log.info("Incoming request: {}", request.getRequestURI());

        try {

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BASIC_PREFIX)) {
//            filterChain.doFilter(request, response);
//            return;
            throw new BadCredentialsException("Empty API key");
        }
        // Authrization: Basic key_fjjsi:secret_jdfioje
        // Authorization: Basic SJFJUUW9OTU90RJSJSIJ==
        String[] credentials = decode(header);
        if (credentials == null) {
            throw new BadCredentialsException("Malformed API key header");
        }

        String keyId = credentials[0];
        String rawSecret = credentials[1];

            ApiKeyCacheEntry apiKeyCacheEntry = apiKeyCache.get(keyId)
                    .orElseGet(() -> loadAndCache(keyId));

        if (apiKeyCacheEntry == null || !apiKeyCacheEntry.enabled() || !secretMatches(rawSecret, apiKeyCacheEntry)) {
            throw new BadCredentialsException("Invalid or Missing API Key");
        }

       RateLimitResult rateLimitResult = rateLimiter.check("apikey"+keyId, requestPerMinute, 60);
        if (!rateLimitResult.isAllowed()) {
            log.warn("Too many requests for key {}", keyId);
            throw new RateLimitException("Too many request", rateLimitResult.retryAfterSeconds());
        }

         response.setHeader("X-RateLimit-Limit", requestPerMinute.toString());
         response.setHeader("X-RateLimit-Remaining", String.valueOf(rateLimitResult.remaining()));


        var auth = new UsernamePasswordAuthenticationToken(keyId, null,
                List.of(new SimpleGrantedAuthority("API_KEY_ROLE")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        merchantContext.setMerchantId(apiKeyCacheEntry.merchantId());
        merchantContext.setKeyId(apiKeyCacheEntry.keyId());

        filterChain.doFilter(request, response);
        } catch (BadCredentialsException e) {
            handlerExceptionResolver.resolveException(request, response, null, e);

        } catch (Exception e) {
            log.error("Filter failed", e);
            handlerExceptionResolver.resolveException(request, response, null, e);
        }
    }


    private ApiKeyCacheEntry loadAndCache(String keyId) {
        ApiKey apiKey = apiKeyRepository.findByKeyId(keyId)
                .orElse(null);
        if (apiKey == null) return null;
        ApiKeyCacheEntry apiKeyCacheEntry = new ApiKeyCacheEntry(
                apiKey.getKeyId(),
                apiKey.getKeySecretHash(),
                apiKey.getPreviousKeySecretHash(),
                apiKey.getGracePeriodExpiresAt(),
                apiKey.getMerchant().getId(),
                apiKey.getEnvironment(),
                apiKey.isEnabled()
        );
        apiKeyCache.put(keyId, apiKeyCacheEntry);
        return apiKeyCacheEntry;

    }

    private boolean secretMatches(String rawSecret, ApiKeyCacheEntry apiKeyCacheEntry) {
        if (BCRYPT.matches(rawSecret, apiKeyCacheEntry.keySecretHash())) {
            return true;
        }

        boolean isInGracePeriod = apiKeyCacheEntry.isInGracePeriod();
        return isInGracePeriod &&
                apiKeyCacheEntry.previousKeySecretHash() != null
                && BCRYPT.matches(rawSecret, apiKeyCacheEntry.previousKeySecretHash());

    }

    private String[] decode(String header) {
        String encoded = header.substring(BASIC_PREFIX.length());
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);

        int colon = decoded.indexOf(':');
        if (colon < 1) return null;

        return new String[]{decoded.substring(0, colon), decoded.substring(colon + 1)};
    }

}
