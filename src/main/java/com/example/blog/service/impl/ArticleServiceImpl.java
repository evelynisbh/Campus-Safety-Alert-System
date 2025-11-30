package com.example.blog.service.impl;

import com.example.blog.entity.Article;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    public Article saveArticle(Article article) {
        articleMapper.insert(article);
        return article;
    }

    @Override
    @Transactional(readOnly = true)
    public Article getArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new RuntimeException("Article not found with id: " + id);
        }
        return article;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Article> getAllArticles() {
        return articleMapper.selectAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Article> getArticlesByTag(Long tagId) {
        return articleMapper.selectByTagId(tagId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Article> getArticlesByTitle(String title) {
        return articleMapper.selectByTitle(title);
    }

    @Override
    public Article updateArticle(Long id, Article article) {
        Article existingArticle = getArticleById(id);
        article.setId(id);
        articleMapper.update(article);
        return article;
    }

    @Override
    public void deleteArticle(Long id) {
        articleMapper.deleteById(id);
    }

    @Override
    public void incrementViewCount(Long id) {
        articleMapper.incrementViewCount(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Article> getTopArticles() {
        return articleMapper.selectTopArticles();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Article> getLatestArticles() {
        return articleMapper.selectLatestArticles();
    }
} 