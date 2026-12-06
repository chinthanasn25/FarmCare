package com.farming.service;

import com.farming.entity.Pest;
import com.farming.repository.PestRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PestServiceImpl implements PestService {

    private final PestRepository pestRepository;

    public PestServiceImpl(PestRepository pestRepository) {
        this.pestRepository = pestRepository;
    }

    @Override
    public List<Pest> findAll() {
        return pestRepository.findAll();
    }

    @Override
    public List<Pest> findByCropId(Long cropId) {
        if (cropId == null) {
            return findAll();
        }
        return pestRepository.findByAffectedCropId(cropId);
    }

    @Override
    public List<Pest> search(String keyword, Long cropId) {
        String term = keyword == null ? "" : keyword.trim().toLowerCase();
        return pestRepository.findAll().stream()
                .filter(pest -> cropId == null
                        || (pest.getAffectedCrop() != null && cropId.equals(pest.getAffectedCrop().getId())))
                .filter(pest -> term.isEmpty()
                        || pest.getName().toLowerCase().contains(term)
                        || pest.getSymptoms().toLowerCase().contains(term)
                        || pest.getDamageInfo().toLowerCase().contains(term))
                .toList();
    }

    @Override
    public Optional<Pest> findById(Long id) {
        return pestRepository.findById(id);
    }

    @Override
    public Pest save(Pest pest) {
        return pestRepository.save(pest);
    }

    @Override
    public void deleteById(Long id) {
        pestRepository.deleteById(id);
    }

    @Override
    public long count() {
        return pestRepository.count();
    }
}
