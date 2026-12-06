package com.farming.repository;

import com.farming.entity.AwarenessArticle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AwarenessArticleRepository extends JpaRepository<AwarenessArticle, Long> {
    List<AwarenessArticle> findByCategoryIgnoreCase(String category);
    List<AwarenessArticle> findByTitleContainingIgnoreCaseOrSummaryContainingIgnoreCase(String title, String summary);
}
