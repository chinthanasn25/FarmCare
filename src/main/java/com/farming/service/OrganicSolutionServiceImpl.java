package com.farming.service;

import com.farming.entity.OrganicSolution;
import com.farming.repository.OrganicSolutionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrganicSolutionServiceImpl implements OrganicSolutionService {

    private final OrganicSolutionRepository repository;

    public OrganicSolutionServiceImpl(OrganicSolutionRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<OrganicSolution> findAll() {
        return repository.findAll();
    }

    @Override
    public List<OrganicSolution> search(String keyword, String category) {
        String term = keyword == null ? "" : keyword.trim().toLowerCase();
        String cat = category == null ? "" : category.trim();
        return repository.findAll().stream()
                .filter(sol -> cat.isEmpty() || "All Categories".equalsIgnoreCase(cat)
                        || sol.getCategory().equalsIgnoreCase(cat))
                .filter(sol -> term.isEmpty()
                        || sol.getTitle().toLowerCase().contains(term)
                        || sol.getSummary().toLowerCase().contains(term))
                .toList();
    }

    @Override
    public List<String> findCategories() {
        return repository.findAll().stream()
                .map(OrganicSolution::getCategory)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public OrganicSolution save(OrganicSolution solution) {
        return repository.save(solution);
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
