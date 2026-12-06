package com.farming.service;

import com.farming.entity.AwarenessArticle;
import com.farming.repository.AwarenessArticleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AwarenessArticleServiceImpl implements AwarenessArticleService {

    private final AwarenessArticleRepository repository;

    public AwarenessArticleServiceImpl(AwarenessArticleRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AwarenessArticle> findAll() {
        return repository.findAll();
    }

    @Override
    public List<AwarenessArticle> search(String keyword, String category) {
        String term = keyword == null ? "" : keyword.trim().toLowerCase();
        String cat = category == null ? "" : category.trim();
        return repository.findAll().stream()
                .filter(article -> cat.isEmpty() || "All Topics".equalsIgnoreCase(cat)
                        || article.getCategory().equalsIgnoreCase(cat))
                .filter(article -> term.isEmpty()
                        || article.getTitle().toLowerCase().contains(term)
                        || article.getSummary().toLowerCase().contains(term))
                .toList();
    }

    @Override
    public List<String> findCategories() {
        return repository.findAll().stream()
                .map(AwarenessArticle::getCategory)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public AwarenessArticle save(AwarenessArticle article) {
        return repository.save(article);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public long count() {
        return repository.count();
    }
}
