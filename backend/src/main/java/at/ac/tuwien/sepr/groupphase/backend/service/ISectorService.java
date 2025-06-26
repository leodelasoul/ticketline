package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorDto;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

public interface ISectorService {

    /**
     * Get a sectors by stage ID.
     *
     * @param id the stage ID to get its sectors of
     * @return the list of sector dtos
     * @throws ResponseStatusException with HTTP status 404 if stage is not found
     */
    List<SectorDto> getSectorsOfStageId(Long id);

}
