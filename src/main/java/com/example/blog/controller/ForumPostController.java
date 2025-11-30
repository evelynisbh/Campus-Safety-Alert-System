package com.example.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.ForumPost;
import com.example.blog.entity.ForumComment;
import com.example.blog.service.ForumPostService;
import com.example.blog.service.ForumCommentService;
import com.example.blog.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/forum")
@CrossOrigin(origins = "http://localhost:3001", allowCredentials = "true")
public class ForumPostController {

    @Autowired
    private ForumPostService forumPostService;
    
    @Autowired
    private ForumCommentService forumCommentService;

    @GetMapping("/posts")
    public Result<Page<ForumPost>> getForumPosts(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        Page<ForumPost> posts = forumPostService.getForumPosts(current, size, category, status, search);
        return Result.success(posts);
    }

    @GetMapping("/posts/{id}")
    public Result<ForumPost> getForumPost(@PathVariable Long id) {
        forumPostService.incrementViewCount(id);
        ForumPost post = forumPostService.getForumPostById(id);
        return Result.success(post);
    }

    @PostMapping("/posts")
    public Result<ForumPost> createForumPost(@RequestBody ForumPost forumPost) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        forumPost.setAuthorName(username);
        forumPost.setAuthorId(1L); // 临时设置为1，实际应该从用户服务获取用户ID
        
        // 设置创建时间和更新时间
        LocalDateTime now = LocalDateTime.now();
        forumPost.setCreatedAt(now);
        forumPost.setUpdatedAt(now);
        
        ForumPost createdPost = forumPostService.createForumPost(forumPost);
        return Result.success(createdPost);
    }

    @PutMapping("/posts/{id}")
    public Result<ForumPost> updateForumPost(@PathVariable Long id, @RequestBody ForumPost forumPost) {
        ForumPost updatedPost = forumPostService.updateForumPost(id, forumPost);
        return Result.success(updatedPost);
    }

    @DeleteMapping("/posts/{id}")
    public Result<Void> deleteForumPost(@PathVariable Long id) {
        forumPostService.deleteForumPost(id);
        return Result.success("删除成功", null);
    }

    @PatchMapping("/posts/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        forumPostService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    @PostMapping("/posts/{id}/like")
    public Result<Void> likePost(@PathVariable Long id) {
        forumPostService.incrementLikeCount(id);
        return Result.success("点赞成功", null);
    }
    
    /**
     * 获取帖子评论
     */
    @GetMapping("/posts/{postId}/comments")
    public Result<Page<ForumComment>> getPostComments(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<ForumComment> comments = forumCommentService.getCommentsByPostId(postId, current, size);
        return Result.success(comments);
    }
    
    /**
     * 添加评论
     */
    @PostMapping("/posts/{postId}/comments")
    public Result<ForumComment> addComment(@PathVariable Long postId, @RequestBody ForumComment comment) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        comment.setPostId(postId);
        comment.setUsername(username);
        comment.setUserId(1L); // 临时设置为1，实际应该从用户服务获取用户ID
        
        ForumComment createdComment = forumCommentService.createComment(comment);
        return Result.success(createdComment);
    }
    
    /**
     * 更新评论
     */
    @PutMapping("/comments/{id}")
    public Result<ForumComment> updateComment(@PathVariable Long id, @RequestBody ForumComment comment) {
        ForumComment updatedComment = forumCommentService.updateComment(id, comment.getContent());
        return Result.success(updatedComment);
    }
    
    /**
     * 删除评论
     */
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        forumCommentService.deleteComment(id);
        return Result.success("删除评论成功", null);
    }
} 