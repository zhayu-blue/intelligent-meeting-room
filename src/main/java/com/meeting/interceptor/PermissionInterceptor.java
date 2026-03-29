package com.meeting.interceptor;

import com.meeting.annotation.RequireRole;
import com.meeting.enums.RoleEnum;
import com.meeting.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 权限拦截器
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        
        // 如果不是方法处理器，直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        
        // 获取方法上的权限注解
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        
        // 如果方法上没有注解，检查类上的注解
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        // 如果没有权限注解，直接放行
        if (requireRole == null) {
            return true;
        }

        // 检查是否需要登录
        if (requireRole.requireLogin()) {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                response.setStatus(401);
                response.getWriter().write("{\"code\":401,\"message\":\"请先登录\",\"data\":null}");
                return false;
            }

            token = token.replace("Bearer ", "");
            
            // 验证token
            try {
                if (!jwtUtil.validateToken(token)) {
                    response.setStatus(401);
                    response.getWriter().write("{\"code\":401,\"message\":\"token无效或已过期\",\"data\":null}");
                    return false;
                }
            } catch (Exception e) {
                response.setStatus(401);
                response.getWriter().write("{\"code\":401,\"message\":\"token验证失败\",\"data\":null}");
                return false;
            }

            // 检查角色权限
            RoleEnum[] requiredRoles = requireRole.value();
            if (requiredRoles.length > 0) {
                try {
                    Integer userType = jwtUtil.getUserTypeFromToken(token);
                    RoleEnum userRole = RoleEnum.fromCode(userType);
                    
                    // 检查用户角色是否在允许的角色列表中
                    boolean hasPermission = false;
                    for (RoleEnum role : requiredRoles) {
                        if (userRole == role || userRole == RoleEnum.SUPER_ADMIN) {
                            hasPermission = true;
                            break;
                        }
                    }
                    
                    if (!hasPermission) {
                        response.setStatus(403);
                        response.getWriter().write("{\"code\":403,\"message\":\"" + requireRole.message() + "\",\"data\":null}");
                        return false;
                    }
                } catch (Exception e) {
                    response.setStatus(403);
                    response.getWriter().write("{\"code\":403,\"message\":\"权限验证失败\",\"data\":null}");
                    return false;
                }
            }
        }

        return true;
    }
}
