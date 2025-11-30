package com.example.blog.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Article {
    private Long id;
    private String title;
    private String description;
    private String content;
    private String cover;
    private String authorName;
    private String authorAvatar;
    private LocalDateTime date;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Tag> tags;
} 