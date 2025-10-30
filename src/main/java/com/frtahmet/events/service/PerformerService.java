package com.frtahmet.events.service;

import com.frtahmet.events.dto.request.PerformerRequest;
import com.frtahmet.events.dto.response.PerformerResponse;
import com.frtahmet.events.entity.Performer;
import com.frtahmet.events.exception.ResourceNotFoundException;
import com.frtahmet.events.mapper.PerformerMapper;
import com.frtahmet.events.repository.PerformerRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PerformerService {

    private final PerformerRepository performerRepository;
    private static final Logger logger = LoggerFactory.getLogger(PerformerService.class);

    public List<PerformerResponse> getAllPerformers() {

        List<Performer> performers = performerRepository.findAll();

        logger.info("Fetching all performers, total count: {}", performers.size());
        return performers.stream()
                .map(PerformerMapper::mapPerformerEntityToDTO)
                .collect(Collectors.toList());
    }

    public PerformerResponse getPerformerById(Long id) {
        Performer performer = performerRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Performer not found with id: {}", id);
                    return new ResourceNotFoundException("Performer not found with id: " + id);
                });

        logger.info("Fetching performer with id: {}", id);
        return PerformerMapper.mapPerformerEntityToDTO(performer);
    }

    public PerformerResponse createPerformer(PerformerRequest performerRequest) {

        Performer performer = PerformerMapper.mapPerformerDTOToEntity(performerRequest);
        Performer savedPerformer = performerRepository.save(performer);
        logger.info("Created new performer with id: {}", savedPerformer.getId());

        return PerformerMapper.mapPerformerEntityToDTO(performer);
    }

    public PerformerResponse updatePerformer(Long id, PerformerRequest performerRequest) {
        Performer existingPerformer = performerRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Performer not found with id: {}", id);
                    return new ResourceNotFoundException("Performer not found with id: " + id);
                });

        existingPerformer.setName(performerRequest.getName());
        existingPerformer.setRole(performerRequest.getRole());
        existingPerformer.setBiography(existingPerformer.getBiography());

        Performer updatedPerformer = performerRepository.save(existingPerformer);
        logger.info("Updated performer with id: {}", id);

        return PerformerMapper.mapPerformerEntityToDTO(updatedPerformer);
    }

    public void deletePerformer(Long id) {
        Performer performer = performerRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Performer not found with id: {}", id);
                    return new ResourceNotFoundException("Performer not found with id: " + id);
                });

        performerRepository.delete(performer);
        logger.info("Deleted performer with id: {}", id);
    }
}
