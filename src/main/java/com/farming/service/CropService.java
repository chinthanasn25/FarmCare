package com.farming.service;

import com.farming.entity.Crop;

import java.util.List;
import java.util.Optional;

public interface CropService {
    List<Crop> findAll();
    List<Crop> search(String keyword, String category);
    List<String> findDistinctCategories();
    Optional<Crop> findById(Long id);
    Crop save(Crop crop);
    void deleteById(Long id);
    long count();
}
