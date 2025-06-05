package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.StageMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IStageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;

@Service
public class StageService implements IStageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final StageRepository stageRepository;
    private final VenueRepository venueRepository;
    private final StageMapper stageMapper;

    @Autowired
    public StageService(StageRepository stageRepository, VenueRepository venueRepository, StageMapper stageMapper) {
        this.stageRepository = stageRepository;
        this.venueRepository = venueRepository;
        this.stageMapper = stageMapper;
    }

    @Override
    public List<StageDetailDto> getStagesByVenueId(Long venueId) throws NotFoundException {
        LOGGER.debug("Find stages for venue with id {}", venueId);
        if (! venueRepository.existsById(venueId)) {
            throw new NotFoundException(String.format("Could not find venue with id %d", venueId));
        }
        List<Stage> stages = stageRepository.findAllByVenueId(venueId);
        return stageMapper.stageToStageDto(stages);
    }

    @Override
    public StageDetailDto getStageById(Long id) throws NotFoundException {
        LOGGER.debug("Find stage with id {}", id);
        Stage stage = stageRepository.findStageById(id);
        if (stage == null) {
            throw new NotFoundException(String.format("Could not find stage with id %d", id));
        }
        return stageMapper.stageToStageDto(stage);
    }

    @Override
    public List<StageDetailDto> getAllStages() {
        LOGGER.debug("Get all stages");
        List<Stage> stages = stageRepository.findAll();
        return stageMapper.stageToStageDto(stages);
    }
}