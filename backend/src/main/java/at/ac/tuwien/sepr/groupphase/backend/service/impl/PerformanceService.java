package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.mapping.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IPerformanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PerformanceService implements IPerformanceService {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PerformanceRepository performanceRepository;
    private final PerformanceMapper performanceMapper;

    public PerformanceService(PerformanceRepository performanceRepository, PerformanceMapper performanceMapper) {
        this.performanceRepository = performanceRepository;
        this.performanceMapper = performanceMapper;
    }

    @Override
    public ImageDto getImageById(Long id) {
        LOG.info("Fetching image for performance with id {}", id);
        //TODO Validation and throw Exceptions for invalid image, imagetype, and NotFound
        Performance performance = performanceRepository.findPerformanceById(id);
        return performanceMapper.toImageDto(performance);
    }

    @Override
    public List<PerformanceDetailDto> getPerformancesByEventId(Long eventId) {
        // get all performance IDs for the event
        List<Performance> basicPerformances = performanceRepository.findByEventId(eventId);
        List<Long> performanceIds = basicPerformances.stream()
            .map(Performance::getId)
            .collect(Collectors.toList());
        
        // fetch performances with prices
        if (!performanceIds.isEmpty()) {
            List<Performance> performancesWithPrices = 
                performanceRepository.fetchPerformancesWithPrices(performanceIds);
            
            // map to DTOs
            return performancesWithPrices.stream()
                .map(performanceMapper::toDetailDto)
                .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}