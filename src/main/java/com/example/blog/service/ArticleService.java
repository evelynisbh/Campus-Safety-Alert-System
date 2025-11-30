package com.example.blog.service;

import com.example.blog.entity.Article;
import java.util.List;

public interface ArticleService {
    // 保存文章
    Article saveArticle(Article article);
    
    // 根据ID获取文章
    Article getArticleById(Long id);
    
    // 获取所有文章
    List<Article> getAllArticles();
    
    // 根据标签ID获取文章
    List<Article> getArticlesByTag(Long tagId);
    
    // 根据标题搜索文章
    List<Article> getArticlesByTitle(String title);
    
    // 更新文章
    Article updateArticle(Long id, Article article);
    
    // 删除文章
    void deleteArticle(Long id);
    
    // 增加浏览次数
    void incrementViewCount(Long id);
    
    // 获取热门文章
    List<Article> getTopArticles();
    
    // 获取最新文章
    List<Article> getLatestArticles();
} 