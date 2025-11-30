package com.example.blog.entity;

import lombok.Data;
import java.util.List;

@Data
public class Tag {
    private Long id;
    private String name;
    private List<Article> articles;
} 