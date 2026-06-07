package com.example.b2.security;

import com.example.b2.repository.TokenSessionRepository;
import com.example.b2.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TokenSessionRepository tokenSessionRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authHeader.substring(7);
        try {
            Claims claims = jwtService.extractAllClaims(jwt);
            String username = claims.getSubject();

            boolean hasActiveSession = tokenSessionRepository.existsByAccount_UsernameAndIsRevokedFalseAndIsExpiredFalse(username);

            if (hasActiveSession) {
                List<String> rolesStr = claims.get("roles", List.class);
                List<SimpleGrantedAuthority> authorities = rolesStr.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(username, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } else {
                request.setAttribute("jwt_error", "Session da bi thu hoi. Access Token bi tu choi.");
            }
        } catch (Exception e) {
            request.setAttribute("jwt_error", "Token het han hoac sai chu ky.");
        }
        filterChain.doFilter(request, response);
    }
}