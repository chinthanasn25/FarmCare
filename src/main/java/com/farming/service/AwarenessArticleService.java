package com.farming.service;

import com.farming.entity.AwarenessArticle;

import java.util.List;

public interface AwarenessArticleService {
    List<AwarenessArticle> findAll();
    List<AwarenessArticle> search(String keyword, String category);
    List<String> findCategories();
    AwarenessArticle save(AwarenessArticle article);
    void deleteById(Long id);
    long count();
}
