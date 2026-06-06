package org.koko.mymalldemo1.component;

import org.koko.mymalldemo1.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Lazy
    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private RedisService redisService;

    @Value("${jwt.tokenHeader}")
    private String tokenHeader;

    private static final String TOKEN_PREFIX = "token:";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String authHeader = request.getHeader(tokenHeader);

        System.out.println(">>> [JWT Filter] Request: " + request.getRequestURI());
        System.out.println(">>> [JWT Filter] AuthHeader: " + authHeader);

        if (authHeader != null) {
            String username = jwtTokenUtil.getUsernameFromToken(authHeader);
            System.out.println(">>> [JWT Filter] Username: " + username);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 先检查 Redis 中是否存在该 token
                String redisToken = (String) redisService.get(TOKEN_PREFIX + username);
                if (redisToken == null || !redisToken.equals(authHeader)) {
                    System.out.println(">>> [JWT Filter] Token not in Redis or mismatch, treat as invalid");
                    chain.doFilter(request, response);
                    return;
                }

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                System.out.println(">>> [JWT Filter] UserDetails: " + userDetails.getUsername());

                boolean valid = jwtTokenUtil.validateToken(authHeader, userDetails);
                System.out.println(">>> [JWT Filter] Token valid: " + valid);

                if (valid) {
                    UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    System.out.println(">>> [JWT Filter] SecurityContext set OK");
                } else {
                    System.out.println(">>> [JWT Filter] Token validation FAILED");
                }
            }
        } else {
            System.out.println(">>> [JWT Filter] No AuthHeader!");
        }

        chain.doFilter(request, response);
    }
}