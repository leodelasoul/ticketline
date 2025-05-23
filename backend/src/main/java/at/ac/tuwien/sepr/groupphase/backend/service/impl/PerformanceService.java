package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.mapping.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IPerformanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PerformanceService implements IPerformanceService {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PerformanceRepository performanceRepository;
    private final PerformanceMapper performanceMapper;

    @Autowired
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
    public List<PerformanceMinimalDto> getPerformancesByEventId(Long eventId) {
        LOG.info("Fetching performances for event with id {}", eventId);
        List<Performance> performances = performanceRepository.findByEventId(eventId);
        return performances.stream()
            .map(performanceMapper::toMinimalDto)
            .collect(Collectors.toList());
    }
}