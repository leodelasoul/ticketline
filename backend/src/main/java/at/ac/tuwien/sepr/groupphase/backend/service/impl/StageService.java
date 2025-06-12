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
        LOGGER.debug("Getting stage including sectors, seats and reservation status for performance {}", performanceId);
        
        // Fetch all data in a single query
        Stage stage = stageRepository.findStageWithSeatsAndReservationsByPerformanceId(performanceId)
            .orElseThrow(() -> new NotFoundException(
                String.format("Could not find stage for performance with ID %d", performanceId)));
        
        // Create a map of seat ID to reservation status for quick lookup
        Map<Long, ReservationStatus> seatReservationMap = new HashMap<>();
        
        // Process all seats to extract reservation information
        if (stage.getSeats() != null) {
            for (Seat seat : stage.getSeats()) {
                if (seat.getReservations() != null) {
                    for (Reservation reservation : seat.getReservations()) {
                        // Only consider reservations for the requested performance and not cancelled
                        if (reservation.getPerformance().getId().equals(performanceId) 
                            && reservation.getStatus() != ReservationStatus.CANCELLED) {
                            seatReservationMap.put(seat.getId(), reservation.getStatus());
                            break; // Found an active reservation for this seat
                        }
                    }
                }
            }
        }
        
        // Build the DTO with sectors and seats
        StageWithSectorsAndSeatsStatusDto stageDto = new StageWithSectorsAndSeatsStatusDto();
        stageDto.setId(stage.getId());
        stageDto.setName(stage.getName());
        
        // Group seats by sector
        Map<Long, List<Seat>> seatsBySector = new HashMap<>();
        Map<Long, String> sectorNames = new HashMap<>();
        Map<Long, Float> sectorPrices = new HashMap<>();
        
        if (stage.getSeats() != null) {
            for (Seat seat : stage.getSeats()) {
                Sector sector = seat.getSector();
                seatsBySector.computeIfAbsent(sector.getId(), k -> new ArrayList<>()).add(seat);
                sectorNames.putIfAbsent(sector.getId(), sector.getName());
                
                // Find price for this sector and performance
                if (sector.getPrices() != null) {
                    for (Price price : sector.getPrices()) {
                        if (price.getPerformance().getId().equals(performanceId)) {
                            sectorPrices.put(sector.getId(), price.getPrice());
                            break;
                        }
                    }
                }
            }
        }
        
        // Create sector DTOs
        List<StageWithSectorsAndSeatsStatusDto.SectorWithSeatsStatusDto> sectorDtos = new ArrayList<>();
        
        for (Map.Entry<Long, List<Seat>> entry : seatsBySector.entrySet()) {
            Long sectorId = entry.getKey();
            final List<Seat> seats = entry.getValue();
            
            StageWithSectorsAndSeatsStatusDto.SectorWithSeatsStatusDto sectorDto = 
                new StageWithSectorsAndSeatsStatusDto.SectorWithSeatsStatusDto();
            sectorDto.setId(sectorId);
            sectorDto.setName(sectorNames.get(sectorId));
            sectorDto.setPrice(sectorPrices.get(sectorId));
            
            List<StageWithSectorsAndSeatsStatusDto.SeatWithStatusDto> seatDtos = new ArrayList<>();
            
            for (Seat seat : seats) {
                StageWithSectorsAndSeatsStatusDto.SeatWithStatusDto seatDto = 
                    new StageWithSectorsAndSeatsStatusDto.SeatWithStatusDto();
                seatDto.setId(seat.getId());
                seatDto.setRow(seat.getRowNumber());
                seatDto.setNumber(seat.getColumnNumber());
                seatDto.setType(seat.getType());
                seatDto.setPerformanceId(performanceId);
                
                // Set reservation status if seat is reserved
                seatDto.setReservationStatus(seatReservationMap.get(seat.getId()));
                
                seatDtos.add(seatDto);
            }
            
            sectorDto.setSeats(seatDtos);
            sectorDtos.add(sectorDto);
        }
        
        stageDto.setSectors(sectorDtos);
        
        return stageDto;
    }
}