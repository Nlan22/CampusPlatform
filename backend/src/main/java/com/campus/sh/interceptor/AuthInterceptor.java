package com.campus.sh.interceptor;

import com.campus.sh.entity.User;
import com.campus.sh.mapper.UserMapper;
import com.campus.sh.security.JwtUtil;
import com.campus.sh.security.LoginUser;
import com.campus.sh.util.SecurityUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    public AuthInterceptor(JwtUtil jwtUtil, UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
        System.out.println("AuthInterceptor initialized");
        log.info("AuthInterceptor initialized");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestUri = request.getRequestURI();
        System.out.println("AuthInterceptor preHandle called for: " + requestUri);
        log.info("Processing request: {}", requestUri);

        // Skip authentication for public endpoints
        if (requestUri.startsWith("/auth/") || 
            requestUri.equals("/categories") || 
            requestUri.equals("/admin/login") ||
            requestUri.equals("/admin/register") ||
            (requestUri.startsWith("/items") && request.getMethod().equals("GET")) ||
            (requestUri.startsWith("/api/items") && request.getMethod().equals("GET"))) {
            System.out.println("Skipping authentication for public endpoint: " + requestUri);
            log.info("Skipping authentication for public endpoint: {}", requestUri);
            return true;
        }

        // Get token from Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("No token provided for protected endpoint: " + requestUri);
            log.info("No token provided for protected endpoint: {}", requestUri);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"message\": \"No token provided\"}");
            return false;
        }

        String token = authHeader.substring(7);
        try {
            // Validate token
            Claims claims = jwtUtil.parse(token);
            String username = claims.getSubject();
            System.out.println("Valid token for user: " + username + " on endpoint: " + requestUri);
            log.info("Valid token for user: {} on endpoint: {}", username, requestUri);
            
            // Get user by username
            User user = userMapper.selectByUsername(username);
            if (user == null) {
                System.out.println("User not found for username: " + username);
                log.info("User not found for username: {}", username);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"message\": \"User not found\"}");
                return false;
            }
            
            // Create LoginUser and set authentication context
            LoginUser loginUser = new LoginUser(user);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            return true;
        } catch (Exception e) {
            System.out.println("Invalid token for endpoint: " + requestUri);
            log.info("Invalid token for endpoint: {}", requestUri);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"message\": \"Invalid token\"}");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // Clear authentication context
        SecurityUtils.clearAuthentication();
    }
}
