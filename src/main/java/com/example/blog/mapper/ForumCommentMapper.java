package com.example.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.ForumComment;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 论坛评论Mapper接口
 */
@Repository
public interface ForumCommentMapper extends BaseMapper<ForumComment> {
    
    /**
     * 根据帖子ID分页查询评论
     * 
     * @param page 分页参数
     * @param postId 帖子ID
     * @return 评论分页列表
     */
    Page<ForumComment> selectPageByPostId(Page<ForumComment> page, @Param("postId") Long postId);
    
    /**
     * 根据帖子ID查询评论数量
     * 
     * @param postId 帖子ID
     * @return 评论数量
     */
    int countByPostId(@Param("postId") Long postId);
} 