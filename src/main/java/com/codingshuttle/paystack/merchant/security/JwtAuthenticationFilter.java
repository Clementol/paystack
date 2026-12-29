package com.codingshuttle.paystack.merchant.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final HandlerExceptionResolver handlerExceptionResolver;
    private final MerchantContext merchantContext;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        log.info("Incoming request: {}", request.getRequestURI());

        try {

        final String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
//            throw new JwtException("Authentication Failed");
        }

        String token = authorizationHeader.split("Bearer ")[1];
        try {

            Claims claims = jwtUtil.verifyAccessToken(token);


            var auth = new UsernamePasswordAuthenticationToken(claims.getSubject(), null,
                    List.of(new SimpleGrantedAuthority("ROLE_"+jwtUtil.extractRole(claims)))
                    );

            SecurityContextHolder.getContext().setAuthentication(auth);
            merchantContext.setMerchantId(UUID.fromString(jwtUtil.extractMerchantId(claims)));

            filterChain.doFilter(request, response);

        } catch (JwtException e) {
            log.error("Authentication Failed - 1", e);
            handlerExceptionResolver.resolveException(request, response, null, e);
        }
        } catch (JwtException e) {
            log.error("Authentication Failed - 2", e);
            handlerExceptionResolver.resolveException(request, response, null, e);
        }
    }
}








