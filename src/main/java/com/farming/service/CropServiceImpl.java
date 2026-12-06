package com.farming.service;

import com.farming.entity.Crop;
import com.farming.repository.CropRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CropServiceImpl implements CropService {

    private final CropRepository cropRepository;

    public CropServiceImpl(CropRepository cropRepository) {
        this.cropRepository = cropRepository;
    }

    @Override
    public List<Crop> findAll() {
        return cropRepository.findAll();
    }

    @Override
    public List<Crop> search(String keyword, String category) {
        String term = keyword == null ? "" : keyword.trim().toLowerCase();
        String cat = category == null ? "" : category.trim();
        return cropRepository.findAll().stream()
                .filter(crop -> cat.isEmpty() || "All Categories".equalsIgnoreCase(cat)
                        || crop.getCategory().equalsIgnoreCase(cat))
                .filter(crop -> term.isEmpty()
                        || crop.getName().toLowerCase().contains(term)
                        || crop.getDescription().toLowerCase().contains(term)
                        || (crop.getGrowingSeason() != null && crop.getGrowingSeason().toLowerCase().contains(term)))
                .toList();
    }

    @Override
    public List<String> findDistinctCategories() {
        return cropRepository.findAll().stream()
                .map(Crop::getCategory)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public Optional<Crop> findById(Long id) {
        return cropRepository.findById(id);
    }

    @Override
    public Crop save(Crop crop) {
        return cropRepository.save(crop);
    }

    @Override
    public void deleteById(Long id) {
        cropRepository.deleteById(id);
    }

    @Override
    public long count() {
        return cropRepository.count();
    }
}
