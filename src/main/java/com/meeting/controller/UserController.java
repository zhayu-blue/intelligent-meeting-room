package com.meeting.controller;

import com.meeting.annotation.RequireRole;
import com.meeting.common.Result;
import com.meeting.entity.User;
import com.meeting.enums.RoleEnum;
import com.meeting.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Map;
import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@SuppressWarnings("unchecked")
public class UserController {

    @Autowired
    private IUserService userService;
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        try {
            String username = loginData.get("username");
            String password = loginData.get("password");

            Map<String, Object> result = userService.login(username, password);

            // 如果登录失败（返回错误码），直接返回错误
            if (result.containsKey("code") && !Integer.valueOf(200).equals(result.get("code"))) {
                return Result.error(result.get("message").toString());
            }

            // 登录成功，提取 data 部分返回
            if (result.containsKey("data")) {
                return Result.success((Map<String, Object>) result.get("data"));
            }

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }


    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody User user) {
        try {
            userService.register(user);
            return Result.success("注册成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    @RequireRole(requireLogin = true)
    public Result<User> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            // 从token中解析用户信息
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("无效的token");
            }
            
            String tokenValue = token.replace("Bearer ", "");
            
            // 临时方案：返回第一个用户作为测试
            // 在实际项目中，应该解析JWT token获取用户ID
            User user = null;
            
            // 尝试不同的用户来测试
            if (tokenValue.contains("admin")) {
                user = userService.getUserByUsername("admin");
            } else if (tokenValue.contains("user1")) {
                user = userService.getUserByUsername("user1");
            } else if (tokenValue.contains("user3")) {
                user = userService.getUserByUsername("user3");
            } else if (tokenValue.contains("user")) {
                user = userService.getUserByUsername("user");
            } else {
                // 如果没有匹配，返回第一个用户用于测试
                user = userService.getUserByUsername("user1");
                if (user == null) {
                    user = userService.getUserByUsername("user");
                }
                if (user == null) {
                    user = userService.getUserByUsername("admin");
                }
            }
            
            if (user != null) {
                user.setPassword(null); // 不返回密码
                System.out.println("返回用户信息: " + user.getUsername() + ", " + user.getRealName() + ", " + user.getEmail());
                return Result.success(user);
            } else {
                return Result.error("用户不存在");
            }
        } catch (Exception e) {
            System.err.println("获取用户信息失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("获取用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 初始化管理员账号（仅用于开发环境）
     */
    @PostMapping("/init-admin")
    public Result<String> initAdmin() {
        try {
            userService.initAdminAccount();
            return Result.success("管理员账号初始化成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 重置管理员密码为123456（仅用于开发环境）
     */
    @PostMapping("/reset-admin-password")
    public Result<String> resetAdminPassword() {
        try {
            userService.resetAdminPassword();
            return Result.success("管理员密码重置成功，新密码：123456");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户列表（管理员）
     */
    @GetMapping("/list")
    @RequireRole(RoleEnum.ADMIN)
    public Result<List<User>> getUserList() {
        try {
            List<User> users = userService.list();
            // 不返回密码
            users.forEach(user -> user.setPassword(null));
            return Result.success(users);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户状态（管理员）
     */
    @PutMapping("/update-status")
    @RequireRole(RoleEnum.ADMIN)
    public Result<String> updateUserStatus(@RequestBody Map<String, Object> statusData) {
        try {
            Long userId = Long.valueOf(statusData.get("id").toString());
            Integer status = Integer.valueOf(statusData.get("status").toString());
            
            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            user.setStatus(status);
            userService.updateById(user);
            
            String action = status == 1 ? "启用" : "禁用";
            return Result.success("用户" + action + "成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    /**
     * 更新用户信息
     */
    @PutMapping("/update-info")
    @RequireRole(requireLogin = true)
    public Result<String> updateUserInfo(@RequestBody Map<String, String> userInfo) {
        try {
            String userIdStr = userInfo.get("userId");
            if (userIdStr == null || userIdStr.isEmpty()) {
                return Result.error("用户 ID 不能为空");
            }

            Long userId = Long.valueOf(userIdStr);

            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            if (userInfo.containsKey("realName")) {
                user.setRealName(userInfo.get("realName"));
            }
            if (userInfo.containsKey("email")) {
                user.setEmail(userInfo.get("email"));
            }
            if (userInfo.containsKey("phone")) {
                user.setPhone(userInfo.get("phone"));
            }

            userService.updateById(user);
            return Result.success("更新成功");
        } catch (NumberFormatException e) {
            return Result.error("用户 ID 格式错误");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    @RequireRole(requireLogin = true)
    public Result<String> changePassword(@RequestBody Map<String, String> passwordData) {
        try {
            String userIdStr = passwordData.get("userId");
            if (userIdStr == null || userIdStr.isEmpty()) {
                return Result.error("用户 ID 不能为空");
            }

            Long userId = Long.valueOf(userIdStr);
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");

            if (oldPassword == null || oldPassword.isEmpty()) {
                return Result.error("原密码不能为空");
            }

            if (newPassword == null || newPassword.isEmpty()) {
                return Result.error("新密码不能为空");
            }

            userService.changePassword(userId, oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (NumberFormatException e) {
            return Result.error("用户 ID 格式错误");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户角色（管理员）
     */
    @PutMapping("/update-role")
    @RequireRole(RoleEnum.ADMIN)
    public Result<String> updateUserRole(@RequestBody Map<String, Object> roleData) {
        try {
            Long userId = Long.valueOf(roleData.get("id").toString());
            Integer userType = Integer.valueOf(roleData.get("userType").toString());
            
            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 防止修改超级管理员角色
            if (user.getUserType() == 2) {
                return Result.error("不能修改超级管理员角色");
            }
            
            // 只有超级管理员可以设置其他用户为管理员
            String token = null; // 这里需要从请求头获取token进行验证
            // 简化处理，允许设置普通用户和管理员
            if (userType < 0 || userType > 1) {
                return Result.error("无效的用户类型");
            }
            
            user.setUserType(userType);
            userService.updateById(user);
            
            String role = userType == 1 ? "管理员" : "普通用户";
            return Result.success("用户角色更新为：" + role);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}