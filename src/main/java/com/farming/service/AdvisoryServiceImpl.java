package com.farming.service;

import com.farming.entity.PesticideAdvisory;
import com.farming.repository.PesticideAdvisoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdvisoryServiceImpl implements AdvisoryService {

    private final PesticideAdvisoryRepository advisoryRepository;

    public AdvisoryServiceImpl(PesticideAdvisoryRepository advisoryRepository) {
        this.advisoryRepository = advisoryRepository;
    }

    @Override
    public List<PesticideAdvisory> findAll() {
        return advisoryRepository.findAll();
    }

    @Override
    public List<PesticideAdvisory> search(Long cropId, Long pestId) {
        if (cropId != null && pestId != null) {
            return advisoryRepository.findByCropIdAndPestId(cropId, pestId);
        }
        if (cropId != null) {
            return advisoryRepository.findByCropId(cropId);
        }
        if (pestId != null) {
            return advisoryRepository.findByPestId(pestId);
        }
        return advisoryRepository.findAll();
    }

    @Override
    public Optional<PesticideAdvisory> findById(Long id) {
        return advisoryRepository.findById(id);
    }

    @Override
    public PesticideAdvisory save(PesticideAdvisory advisory) {
        return advisoryRepository.save(advisory);
    }

    @Override
    public void deleteById(Long id) {
        advisoryRepository.deleteById(id);
    }

    @Override
    public long count() {
        return advisoryRepository.count();
    }
}
