package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class StageMapper {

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

        if (sectors != null && ! sectors.isEmpty()) {
            List<StageWithSectorsAndSeatsDto.SectorWithSeatsDto> sectorDtos = sectors.stream()
                .map(sector -> {
                    StageWithSectorsAndSeatsDto.SectorWithSeatsDto sectorDto = sectorToSectorWithSeatsDto(sector);

                    // Filter seats to only include those belonging to this stage
                    if (sectorDto != null && sectorDto.getSeats() != null) {
                        List<StageWithSectorsAndSeatsDto.SeatDto> stageSeats = sectorDto.getSeats().stream()
                            .filter(seat -> stage.getSeats().stream()
                                .anyMatch(stageSeat -> stageSeat.getId().equals(seat.getId())))
                            .collect(Collectors.toList());

                        sectorDto.setSeats(stageSeats);
                    }
                    return sectorDto;
                })
                .collect(Collectors.toList());

            stageDto.setSectors(sectorDtos);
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


        StageWithSectorsAndSeatsDto.SectorWithSeatsDto sectorDto = new StageWithSectorsAndSeatsDto.SectorWithSeatsDto();
        sectorDto.setId(sector.getId());
        sectorDto.setName(sector.getName());

        if (sector.getSeats() != null) {

            sectorDto.setSeats(sector.getSeats().stream()
                .map(this::seatToSeatDto)
                .collect(Collectors.toList()));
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