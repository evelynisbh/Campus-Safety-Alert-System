package com.example.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.ForumPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ForumPostMapper extends BaseMapper<ForumPost> {
    Page<ForumPost> selectForumPosts(@Param("page") Page<ForumPost> page, 
                                   @Param("category") String category,
                                   @Param("status") String status,
                                   @Param("search") String search);
} 