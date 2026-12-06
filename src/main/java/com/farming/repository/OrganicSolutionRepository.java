package com.farming.repository;

import com.farming.entity.OrganicSolution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganicSolutionRepository extends JpaRepository<OrganicSolution, Long> {
    List<OrganicSolution> findByCategoryIgnoreCase(String category);
    List<OrganicSolution> findByTitleContainingIgnoreCaseOrSummaryContainingIgnoreCase(String title, String summary);
}
