package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SectorMapper {


    /**
     * Convert a sector entity to a sector DTO.
     *
     * @param sector the sector entity to convert
     * @return the converted sector DTO
     */
    public SectorDto sectorToSectorDto(Sector sector) {
        if (sector == null) {
            return null;
        }

        SectorDto sectorDto = new SectorDto();
        sectorDto.setId(sector.getId());
        sectorDto.setName(sector.getName());

        return sectorDto;
    }

    /**
     * Convert a list of sector entities to a list of sector DTOs.
     *
     * @param sectors the list of sector entities to convert
     * @return the list of converted sector DTOs
     */
    public List<SectorDto> sectorToSectorDto(List<Sector> sectors) {
        if (sectors == null) {
            return null;
        }

        return sectors.stream()
            .map(this::sectorToSectorDto)
            .collect(Collectors.toList());
    }

}
