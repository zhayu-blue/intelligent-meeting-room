package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meeting.entity.User;
import com.meeting.mapper.UserMapper;
import com.meeting.service.IUserService;
import com.meeting.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Map<String, Object> login(String username, String password) {
        System.out.println("=== 登录调试 ===");
        System.out.println("用户名: " + username);
        System.out.println("密码: " + password);
        
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username)
                .eq("deleted", 0);

        User user = this.getOne(queryWrapper);
        
        System.out.println("查询到的用户: " + (user != null ? user.getUsername() : "null"));
        if (user != null) {
            System.out.println("用户状态: " + user.getStatus());
            System.out.println("用户类型: " + user.getUserType());
        }

        if (user == null) {
            return Map.of(
                    "code", 404,
                    "message", "用户不存在",
                    "data", null
            );
        }

        boolean passwordMatch = passwordEncoder.matches(password, user.getPassword());
        System.out.println("密码匹配: " + passwordMatch);
        
        if (!passwordMatch) {
            return Map.of(
                    "code", 401,
                    "message", "密码错误",
                    "data", null
            );
        }

        if (user.getStatus() != 1) {
            return Map.of(
                    "code", 403,
                    "message", "用户已被禁用",
                    "data", null
            );
        }

        // 生成 JWT token
        String token = jwtUtil.generateToken(user.getUsername(), user.getId(), user.getUserType());
        System.out.println("生成的token: " + token);

        // 使用LinkedHashMap确保顺序
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", "登录成功");
        
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        
        Map<String, Object> userInfo = new LinkedHashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("email", user.getEmail());
        userInfo.put("userType", user.getUserType());
        userInfo.put("realName", user.getRealName());
        
        data.put("user", userInfo);
        result.put("data", data);
        
        System.out.println("返回结果: " + result);
        return result;
    }

    @Override
    public Map<String, Object> register(String username, String password, String email) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username)
                .eq("deleted", 0);

        if (this.getOne(queryWrapper) != null) {
            return Map.of(
                    "code", 400,
                    "message", "用户名已存在",
                    "data", null
            );
        }

        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("email", email)
                .eq("deleted", 0);

        if (this.getOne(queryWrapper) != null) {
            return Map.of(
                    "code", 400,
                    "message", "邮箱已存在",
                    "data", null
            );
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setUserType(0);
        user.setStatus(1);

        if (this.save(user)) {
            return Map.of(
                    "code", 200,
                    "message", "注册成功",
                    "data", Map.of(
                            "id", user.getId(),
                            "username", user.getUsername(),
                            "email", user.getEmail(),
                            "userType", user.getUserType()
                    )
            );
        } else {
            return Map.of(
                    "code", 500,
                    "message", "注册失败",
                    "data", null
            );
        }
    }

    @Override
    public void register(User user) {
        // 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername())
                   .eq("deleted", 0);
        
        if (this.getOne(queryWrapper) != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setUserType(0); // 默认普通用户
        user.setStatus(1);   // 启用
        user.setCreateTime(java.time.LocalDateTime.now());
        user.setUpdateTime(java.time.LocalDateTime.now());
        user.setDeleted(0);
        
        this.save(user);
    }

    @Override
    public Map<String, Object> getUserInfo(Long userId) {
        User user = this.getById(userId);

        if (user == null || user.getDeleted() == 1) {
            return Map.of(
                    "code", 404,
                    "message", "用户不存在",
                    "data", null
            );
        }

        return Map.of(
                "code", 200,
                "message", "获取成功",
                "data", Map.of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "email", user.getEmail(),
                        "userType", user.getUserType(),
                        "realName", user.getRealName(),
                        "phone", user.getPhone(),
                        "status", user.getStatus(),
                        "createTime", user.getCreateTime()
                )
        );
    }

    @Override
    public User getUserByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username)
                   .eq("deleted", 0);
        
        // 使用list查询以避免selectOne异常
        List<User> users = this.list(queryWrapper);
        
        if (users.isEmpty()) {
            return null;
        } else if (users.size() == 1) {
            return users.get(0);
        } else {
            // 如果有多个重复用户，返回第一个并记录警告
            System.err.println("警告：找到多个用户名为 '" + username + "' 的用户记录，返回第一个");
            return users.get(0);
        }
    }

    @Override
    public Map<String, Object> updateUserInfo(Long userId, Map<String, Object> userInfo) {
        User user = this.getById(userId);

        if (user == null || user.getDeleted() == 1) {
            return Map.of(
                    "code", 404,
                    "message", "用户不存在",
                    "data", null
            );
        }

        // 更新用户信息
        if (userInfo.containsKey("email")) {
            user.setEmail((String) userInfo.get("email"));
        }
        if (userInfo.containsKey("phone")) {
            user.setPhone((String) userInfo.get("phone"));
        }
        // Deleted:// if (userInfo.containsKey("avatar")) {
        // Deleted:    user.setAvatar((String) userInfo.get("avatar"));
        // Deleted:}

        // Deleted:// user.setUpdateTime(LocalDateTime.now());

        if (this.updateById(user)) {
            return Map.of(
                    "code", 200,
                    "message", "更新成功",
                    "data", Map.of(
                            "id", user.getId(),
                            "username", user.getUsername(),
                            "email", user.getEmail(),
                            "phone", user.getPhone(),
                            "realName", user.getRealName()
                    )
            );
        } else {
            return Map.of(
                    "code", 500,
                    "message", "更新失败",
                    "data", null
            );
        }
    }

    public Map<String, Object> changePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);

        if (user == null || user.getDeleted() == 1) {
            return Map.of(
                    "code", 404,
                    "message", "用户不存在",
                    "data", null
            );
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Map.of(
                    "code", 400,
                    "message", "原密码错误",
                    "data", null
            );
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        if (this.updateById(user)) {
            return Map.of(
                    "code", 200,
                    "message", "密码修改成功",
                    "data", null
            );
        } else {
            return Map.of(
                    "code", 500,
                    "message", "密码修改失败",
                    "data", null
            );
        }
    }

    @Override
    public Map<String, Object> getUserList(int page, int size) {
        Page<User> pageParam = new Page<>(page, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 0)
                .orderByDesc("create_time");

        IPage<User> userPage = this.page(pageParam, queryWrapper);

        return Map.of(
                "code", 200,
                "message", "获取成功",
                "data", Map.of(
                        "records", userPage.getRecords(),
                        "total", userPage.getTotal(),
                        "current", userPage.getCurrent(),
                        "size", userPage.getSize(),
                        "pages", userPage.getPages()
                )
        );
    }

    @Override
    public Map<String, Object> deleteUser(Long userId) {
        User user = this.getById(userId);

        if (user == null || user.getDeleted() == 1) {
            return Map.of(
                    "code", 404,
                    "message", "用户不存在",
                    "data", null
            );
        }

        user.setDeleted(1);

        if (this.updateById(user)) {
            return Map.of(
                    "code", 200,
                    "message", "删除成功",
                    "data", null
            );
        } else {
            return Map.of(
                    "code", 500,
                    "message", "删除失败",
                    "data", null
            );
        }
    }

    @Override
    public Map<String, Object> toggleUserStatus(Long userId, boolean enabled) {
        User user = this.getById(userId);

        if (user == null || user.getDeleted() == 1) {
            return Map.of(
                    "code", 404,
                    "message", "用户不存在",
                    "data", null
            );
        }

        user.setStatus(enabled ? 1 : 0);

        if (this.updateById(user)) {
            return Map.of(
                    "code", 200,
                    "message", enabled ? "启用成功" : "禁用成功",
                    "data", Map.of(
                            "id", user.getId(),
                            "username", user.getUsername(),
                            "status", user.getStatus()
                    )
            );
        } else {
            return Map.of(
                    "code", 500,
                    "message", enabled ? "启用失败" : "禁用失败",
                    "data", null
            );
        }
    }

    @Override
    public void initAdminAccount() {
        // 检查管理员账号是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", "admin")
                   .eq("deleted", 0);
        User admin = this.getOne(queryWrapper);
        
        if (admin == null) {
            // 创建管理员账号
            User newAdmin = new User();
            newAdmin.setUsername("admin");
            newAdmin.setPassword("$2a$10$VRcUnqzN7XuTS3SDtMxIZubfQw52oakGzVhYcInOkzJP.ItLQ7kFa"); // 123456
            newAdmin.setRealName("系统管理员");
            newAdmin.setUserType(1); // 管理员
            newAdmin.setStatus(1); // 启用
            newAdmin.setCreateTime(java.time.LocalDateTime.now());
            newAdmin.setUpdateTime(java.time.LocalDateTime.now());
            newAdmin.setDeleted(0);
            this.save(newAdmin);
        }
    }

    @Override
    public void resetAdminPassword() {
        // 重置管理员密码为123456
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", "admin")
                   .eq("deleted", 0);
        User admin = this.getOne(queryWrapper);
        
        if (admin != null) {
            admin.setPassword("$2a$10$VRcUnqzN7XuTS3SDtMxIZubfQw52oakGzVhYcInOkzJP.ItLQ7kFa"); // 123456
            admin.setUpdateTime(java.time.LocalDateTime.now());
            this.updateById(admin);
        }
    }
}