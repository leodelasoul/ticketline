package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.StageMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IStageService;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

@Service
public class StageService implements IStageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final StageRepository stageRepository;
    private final VenueRepository venueRepository;
    private final StageMapper stageMapper;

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

    @Override
    @Transactional(readOnly = true)
    public StageWithSectorsAndSeatsDto getStageWithSectorsAndSeats(Long id) {
        LOGGER.debug("Get stage with sectors and seats by id {}", id);
        LOGGER.debug("Querying repository for stage with ID {}", id);
        Optional<Stage> stageOptional = stageRepository.findStageWithSectorsAndSeatsById(id);
        LOGGER.debug("Repository query result for stage ID {}: {}", id, stageOptional.isPresent() ? "found" : "not found");
        
        Stage stage = stageOptional
            .orElseThrow(() -> {
                LOGGER.error("Stage with ID {} not found", id);
                return new NotFoundException(String.format("Could not find stage with ID %d", id));
            });
        
        LOGGER.debug("Stage found with ID {}, name: {}, seats count: {}", 
            id, stage.getName(), stage.getSeats() != null ? stage.getSeats().size() : 0);
        
        StageWithSectorsAndSeatsDto result = stageMapper.stageToStageWithSectorsAndSeatsDto(stage);
        LOGGER.debug("Mapped stage to DTO: {}", result);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public StageWithSectorsAndSeatsStatusDto getStageWithSeatsStatusByPerformance(Long performanceId) {
        LOGGER.debug("Getting stage with seats status for performance with ID {}", performanceId);
        
        // First, fetch the stage with basic information
        Stage stage = stageRepository.findStageByPerformanceId(performanceId)
            .orElseThrow(() -> new NotFoundException("Could not find stage for performance with ID " + performanceId));
        
        // Then, separately fetch seats with their sectors
        List<Seat> seats = seatRepository.findSeatsByStageIdWithSectors(stage.getId());
        
        // Finally, fetch reservations for the specific performance
        List<Reservation> reservations = reservationRepository.findByPerformanceId(performanceId);
        
        // Now map the data to DTOs and associate reservations with seats
        // ... mapping logic here
        
        return stageWithSectorsAndSeatsStatusDto;
    }
}