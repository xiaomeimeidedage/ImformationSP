package com.campus.config;

import com.campus.common.Public;
import com.campus.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                // Changed from parseToken to extractAllClaims based on updated JwtUtil
                Claims claims = jwtUtil.extractAllClaims(token);
                request.setAttribute("userId", claims.get("userId"));
                request.setAttribute("username", claims.get("username"));
                request.setAttribute("role", claims.get("role"));
                System.out.println("Interceptor: Auth success for " + claims.get("username"));
                return true;
            } catch (Exception e) {
                System.out.println("Interceptor: Token validation failed: " + e.getMessage());
                // If token is invalid but endpoint is public, allow access
                if (handler instanceof HandlerMethod) {
                    HandlerMethod handlerMethod = (HandlerMethod) handler;
                    if (handlerMethod.getMethodAnnotation(Public.class) != null || 
                        handlerMethod.getBeanType().isAnnotationPresent(Public.class)) {
                        return true;
                    }
                }
                response.setStatus(401);
                return false;
            }
        }
        
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            if (handlerMethod.getMethodAnnotation(Public.class) != null || 
                handlerMethod.getBeanType().isAnnotationPresent(Public.class)) {
                return true;
            }
        }

        response.setStatus(401);
        return false;
    }
}
