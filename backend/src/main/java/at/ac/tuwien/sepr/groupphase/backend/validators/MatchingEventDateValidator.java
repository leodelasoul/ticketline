package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.MatchingEventDate;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

@Component
public class MatchingEventDateValidator implements ConstraintValidator<MatchingEventDate, NewsCreateDto> {

    @Autowired
    private PerformanceRepository performanceRepository;

    @Override
    public boolean isValid(NewsCreateDto news, ConstraintValidatorContext context) {
        if (news.getEventId() == null || news.getExpirationDate() == null) {
            return true;
        }

        List<Performance> performances = performanceRepository.findByEventId(news.getEventId());
        if (performances.isEmpty()) {
            return true;
        }

        return performances
            .stream()
            .map(Performance::getStartTime)
            .filter(Objects::nonNull)
            .min(LocalDateTime::compareTo)
            .map(first -> first.truncatedTo(ChronoUnit.SECONDS)
                .isEqual(news.getExpirationDate().truncatedTo(ChronoUnit.SECONDS)))
            .orElse(false);
    }
}
