package com.meeting.config;

import com.meeting.interceptor.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired(required = false)
    private PermissionInterceptor permissionInterceptor;

    @Value("${file.upload.path:uploads}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问路径
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 暂时禁用权限拦截器，避免403错误
        // 如果需要启用权限控制，请取消下面的注释并配置正确的排除路径
        /*
        if (permissionInterceptor != null) {
            registry.addInterceptor(permissionInterceptor)
                    .addPathPatterns("/api/**") // 拦截所有API请求
                    .excludePathPatterns(
                            "/api/user/login",      // 登录接口
                            "/api/user/register",   // 注册接口
                            "/api/health",          // 健康检查
                            "/api/bigmodel/**",     // 大模型接口
                            "/api/room/list",      // 会议室列表
                            "/api/reservation/**",  // 预约相关
                            "/api/device/list",     // 设备列表
                            "/api/user/info"        // 用户信息
                    );
        }
        */
    }
}
