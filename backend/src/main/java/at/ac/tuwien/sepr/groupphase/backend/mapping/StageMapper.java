package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import org.springframework.stereotype.Component;

import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class StageMapper {

    private static final Logger LOGGER = LoggerFactory.getLogger(StageMapper.class);

    private final SectorRepository sectorRepository;
    
    public StageMapper(SectorRepository sectorRepository) {
        this.sectorRepository = sectorRepository;
    }

    /**
     * Convert a stage entity to a stage DTO.
     *
     * @param stage the stage entity to convert
     * @return the converted stage DTO
     */
    public StageDetailDto stageToStageDto(Stage stage) {
        if (stage == null) {
            return null;
        }

        StageDetailDto stageDetailDto = new StageDetailDto();
        stageDetailDto.setId(stage.getId());
        stageDetailDto.setName(stage.getName());
        if (stage.getVenue() != null) {
            stageDetailDto.setVenueId(stage.getVenue().getId());
        }

        return stageDetailDto;
    }

    /**
     * Convert a list of stage entities to a list of stage DTOs.
     *
     * @param stages the list of stage entities to convert
     * @return the list of converted stage DTOs
     */
    public List<StageDetailDto> stageToStageDto(List<Stage> stages) {
        if (stages == null) {
            return null;
        }

        return stages.stream()
            .map(this::stageToStageDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Convert a stage entity to a stage DTO with all its sectors and seats.
     *
     * @param stage the stage entity to convert
     * @return the converted stage DTO with sectors and seats
     */
    public StageWithSectorsAndSeatsDto stageToStageWithSectorsAndSeatsDto(Stage stage) {
        if (stage == null) {
            return null;
        }

        StageWithSectorsAndSeatsDto stageDto = new StageWithSectorsAndSeatsDto();
        stageDto.setId(stage.getId());
        stageDto.setName(stage.getName());
    
        if (stage.getVenue() != null) {
            stageDto.setVenueId(stage.getVenue().getId());
            stageDto.setVenueName(stage.getVenue().getName());
        }
    
        // Fetch sectors for this stage from the repository
        List<Sector> sectors = sectorRepository.findByStageId(stage.getId());
        LOGGER.debug("Found {} sectors for stage ID {}", sectors != null ? sectors.size() : 0, stage.getId());
    
        if (sectors != null && !sectors.isEmpty()) {
            List<StageWithSectorsAndSeatsDto.SectorWithSeatsDto> sectorDtos = sectors.stream()
                .map(sector -> {
                    LOGGER.debug("Processing sector ID {}, name: {}", sector.getId(), sector.getName());
                    StageWithSectorsAndSeatsDto.SectorWithSeatsDto sectorDto = sectorToSectorWithSeatsDto(sector);
                    
                    // Filter seats to only include those belonging to this stage
                    if (sectorDto != null && sectorDto.getSeats() != null) {
                        List<StageWithSectorsAndSeatsDto.SeatDto> stageSeats = sectorDto.getSeats().stream()
                            .filter(seat -> {
                                boolean matches = stage.getSeats().stream()
                                    .anyMatch(stageSeat -> stageSeat.getId().equals(seat.getId()));
                                LOGGER.debug("Seat ID {} belongs to stage {}: {}", seat.getId(), stage.getId(), matches);
                                return matches;
                            })
                            .collect(Collectors.toList());
                        
                        LOGGER.debug("Filtered seats for sector {}: {} out of {} seats belong to stage {}",
                            sector.getId(), stageSeats.size(), sectorDto.getSeats().size(), stage.getId());
                        
                        sectorDto.setSeats(stageSeats);
                    }
                    return sectorDto;
                })
                .collect(Collectors.toList());
        
            stageDto.setSectors(sectorDtos);
            LOGGER.debug("Set {} sectors with their seats to stage DTO", sectorDtos.size());
        }
    
        return stageDto;
    }
    
    /**
     * Convert a sector entity to a sector DTO with all its seats.
     *
     * @param sector the sector entity to convert
     * @return the converted sector DTO with seats
     */
    private StageWithSectorsAndSeatsDto.SectorWithSeatsDto sectorToSectorWithSeatsDto(Sector sector) {
        if (sector == null) {
            return null;
        }
        
        LOGGER.debug("Converting sector to DTO: ID={}, Name={}", sector.getId(), sector.getName());
        
        StageWithSectorsAndSeatsDto.SectorWithSeatsDto sectorDto = 
            new StageWithSectorsAndSeatsDto.SectorWithSeatsDto();
        sectorDto.setId(sector.getId());
        sectorDto.setName(sector.getName());
        
        if (sector.getSeats() != null) {
            LOGGER.debug("Sector {} has {} seats", sector.getId(), sector.getSeats().size());
            sectorDto.setSeats(sector.getSeats().stream()
                .map(seat -> {
                    LOGGER.debug("Processing seat: ID={}, Row={}, Column={}", 
                        seat.getId(), seat.getRowNumber(), seat.getColumnNumber());
                    return seatToSeatDto(seat);
                })
                .collect(Collectors.toList()));
        } else {
            LOGGER.debug("Sector {} has no seats", sector.getId());
        }
        
        return sectorDto;
    }
    
    /**
     * Convert a seat entity to a seat DTO.
     *
     * @param seat the seat entity to convert
     * @return the converted seat DTO
     */
    private StageWithSectorsAndSeatsDto.SeatDto seatToSeatDto(Seat seat) {
        if (seat == null) {
            return null;
        }
        
        return StageWithSectorsAndSeatsDto.SeatDto.builder()
            .id(seat.getId())
            .rowNumber(seat.getRowNumber())
            .columnNumber(seat.getColumnNumber())
            .type(seat.getType())
            .sectorId(seat.getSector() != null ? seat.getSector().getId() : null)
            .build();
    }
}