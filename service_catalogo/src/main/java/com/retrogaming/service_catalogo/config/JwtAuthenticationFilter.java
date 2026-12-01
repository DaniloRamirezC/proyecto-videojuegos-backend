package com.retrogaming.service_catalogo.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            try {
                byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
                SecretKey key = Keys.hmacShaKeyFor(keyBytes);
                Claims claims = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                String username = claims.getSubject();
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    List<SimpleGrantedAuthority> authorities = extraerAuthorities(claims);
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(username, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            } catch (JwtException | IllegalArgumentException ex) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Token JWT inválido o expirado\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private List<SimpleGrantedAuthority> extraerAuthorities(Claims claims) {
        List<SimpleGrantedAuthority> list = new ArrayList<>();
        Object rolSingle = claims.get("rol");
        if (rolSingle == null) {
            rolSingle = claims.get("role");
        }
        if (rolSingle instanceof String rolStr && !rolStr.isBlank()) {
            list.add(new SimpleGrantedAuthority(normalizarRol(rolStr)));
        }

        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof Collection<?> col) {
            for (Object item : col) {
                if (item != null) {
                    list.add(new SimpleGrantedAuthority(normalizarRol(item.toString())));
                }
            }
        }

        if (list.isEmpty()) {
            list.add(new SimpleGrantedAuthority("ROLE_USER"));
        }
        return list;
    }

    private String normalizarRol(String rol) {
        String limpio = rol.trim().toUpperCase();
        return limpio.startsWith("ROLE_") ? limpio : "ROLE_" + limpio;
    }
}
