package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorWithPriceDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentSector;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Validator for checking if sectors from dto with the prices are the same sectors of the selected stage.
 */
@Component
public class ConsistentSectorValidator implements ConstraintValidator<ConsistentSector, PerformanceCreateDto> {

    @Autowired
    private SectorRepository sectorRepository;


    @Override
    public boolean isValid(PerformanceCreateDto performanceCreateDto, ConstraintValidatorContext context) {
        if (performanceCreateDto == null || sectorRepository == null || performanceCreateDto.getStage() == null) {
            return true;
        }

        List<Sector> sectorsOfStage = sectorRepository.findByStageId(performanceCreateDto.getStage().getId());
        Set<Long> sectorIdsOfStage = sectorsOfStage.stream()
            .map(Sector::getId)
            .collect(Collectors.toSet());

        Set<Long> sectorIdsFromDto = performanceCreateDto.getSectorsWithPrices().stream()
            .map(SectorWithPriceDto::getId)
            .collect(Collectors.toSet());

        return sectorIdsOfStage.equals(sectorIdsFromDto);
    }

}

