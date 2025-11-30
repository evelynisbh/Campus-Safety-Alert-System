package com.example.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.blog.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    User findByUsername(String username);
    User findById(Long id);
    int insert(User user);
    void update(User user);
    void delete(Long id);
    void updatePassword(@Param("id") Long id, @Param("password") String password);
    void updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);
    void updateStatus(@Param("id") Long id, @Param("enabled") Boolean enabled);
} 