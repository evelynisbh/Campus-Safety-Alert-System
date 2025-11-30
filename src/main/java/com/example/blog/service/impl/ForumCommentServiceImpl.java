package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.ForumComment;
import com.example.blog.entity.ForumPost;
import com.example.blog.mapper.ForumCommentMapper;
import com.example.blog.mapper.ForumPostMapper;
import com.example.blog.service.ForumCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 论坛评论服务实现类
 */
@Service
public class ForumCommentServiceImpl implements ForumCommentService {
    
    @Autowired
    private ForumCommentMapper commentMapper;
    
    @Autowired
    private ForumPostMapper postMapper;
    
    @Override
    @Transactional
    public ForumComment createComment(ForumComment comment) {
        // 设置创建时间和更新时间
        LocalDateTime now = LocalDateTime.now();
        comment.setCreatedAt(now);
        comment.setUpdatedAt(now);
        
        // 保存评论
        commentMapper.insert(comment);
        
        // 更新帖子评论数量
        updatePostCommentCount(comment.getPostId());
        
        return comment;
    }
    
    @Override
    public ForumComment getCommentById(Long id) {
        return commentMapper.selectById(id);
    }
    
    @Override
    public Page<ForumComment> getCommentsByPostId(Long postId, Integer current, Integer size) {
        Page<ForumComment> page = new Page<>(current, size);
        return commentMapper.selectPageByPostId(page, postId);
    }
    
    @Override
    @Transactional
    public ForumComment updateComment(Long id, String content) {
        ForumComment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        // 更新评论内容和更新时间
        comment.setContent(content);
        comment.setUpdatedAt(LocalDateTime.now());
        
        commentMapper.updateById(comment);
        
        return comment;
    }
    
    @Override
    @Transactional
    public void deleteComment(Long id) {
        // 获取评论信息
        ForumComment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        // 删除评论
        commentMapper.deleteById(id);
        
        // 更新帖子评论数量
        updatePostCommentCount(comment.getPostId());
    }
    
    @Override
    public int getCommentCount(Long postId) {
        return commentMapper.countByPostId(postId);
    }
    
    /**
     * 更新帖子评论数量
     */
    private void updatePostCommentCount(Long postId) {
        // 获取帖子
        ForumPost post = postMapper.selectById(postId);
        if (post != null) {
            // 查询当前评论数量
            int commentCount = getCommentCount(postId);
            
            // 更新帖子的评论数量
            post.setCommentCount(commentCount);
            postMapper.updateById(post);
        }
    }
} 