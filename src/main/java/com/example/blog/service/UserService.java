package com.example.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.User;

public interface UserService {
    User register(User user);
    User login(String username, String password);
    User getCurrentUser();
    User getUserById(Long id);
    User updateUser(User user);
    void updatePassword(Long id, String oldPassword, String newPassword);
    void updateAvatar(Long id, String avatar);
    void deleteUser(Long id);
    void updateUserStatus(Long id, Boolean enabled);
    Page<User> getUserList(Integer current, Integer size, String username, String realName, String role, Boolean enabled);
    
    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 用户对象，如果不存在则返回null
     */
    User findByUsername(String username);
} 