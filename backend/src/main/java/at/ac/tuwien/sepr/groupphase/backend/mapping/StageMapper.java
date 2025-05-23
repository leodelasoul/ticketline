package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class StageMapper {

    /**
     * Convert a stage entity to a stage DTO.
     *
     * @param stage the stage entity to convert
     * @return the converted stage DTO
     */
    public StageDto stageToStageDto(Stage stage) {
        if (stage == null) {
            return null;
        }
        
        StageDto stageDto = new StageDto();
        stageDto.setId(stage.getId());
        stageDto.setName(stage.getName());
        if (stage.getVenue() != null) {
            stageDto.setVenueId(stage.getVenue().getId());
        }
        
        return stageDto;
    }

    /**
     * Convert a list of stage entities to a list of stage DTOs.
     *
     * @param stages the list of stage entities to convert
     * @return the list of converted stage DTOs
     */
    public List<StageDto> stageToStageDto(List<Stage> stages) {
        if (stages == null) {
            return null;
        }
        
        return stages.stream()
            .map(this::stageToStageDto)
            .collect(Collectors.toList());
    }
}