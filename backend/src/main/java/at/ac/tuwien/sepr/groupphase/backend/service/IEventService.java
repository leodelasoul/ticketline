package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IEventService {

    ImageDto getImageById(Long id);

    Page<EventListDto> getUpcomingEventsPage(Pageable pageable);

    Page<EventListDto> search(EventSearchDto searchParameters, Pageable pageable);
}
