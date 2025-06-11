package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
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
}