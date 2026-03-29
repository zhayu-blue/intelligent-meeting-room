package com.meeting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meeting.entity.User;
import java.util.Map;

/**
 * 用户服务接口
 */
public interface IUserService extends IService<User> {

    /**
     * 用户登录
     */
    Map<String, Object> login(String username, String password);

    /**
     * 用户注册
     */
    void register(User user);

    /**
     * 用户注册（带参数）
     */
    Map<String, Object> register(String username, String password, String email);

    /**
     * 获取用户信息
     */
    Map<String, Object> getUserInfo(Long userId);

    /**
     * 根据用户名获取用户
     */
    User getUserByUsername(String username);

    /**
     * 更新用户信息
     */
    Map<String, Object> updateUserInfo(Long userId, Map<String, Object> userInfo);

    /**
     * 修改密码
     */
    Map<String, Object> changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 获取用户列表
     */
    Map<String, Object> getUserList(int page, int size);

    /**
     * 删除用户
     */
    Map<String, Object> deleteUser(Long userId);

    /**
     * 启用/禁用用户
     */
    Map<String, Object> toggleUserStatus(Long userId, boolean enabled);

    /**
     * 初始化管理员账号
     */
    void initAdminAccount();

    /**
     * 重置管理员密码
     */
    void resetAdminPassword();
}
