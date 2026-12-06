package com.farming.service;

import com.farming.entity.OrganicSolution;

import java.util.List;

public interface OrganicSolutionService {
    List<OrganicSolution> findAll();
    List<OrganicSolution> search(String keyword, String category);
    List<String> findCategories();
    OrganicSolution save(OrganicSolution solution);
    void deleteById(Long id);
    long count();
}
