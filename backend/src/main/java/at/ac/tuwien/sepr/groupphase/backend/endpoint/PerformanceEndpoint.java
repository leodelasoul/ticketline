package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.service.IPerformanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@RestController
@RequestMapping("/api/v1/performance")
public class PerformanceEndpoint {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IPerformanceService performanceService;

    @Autowired
    public PerformanceEndpoint(IPerformanceService performanceService) {
        this.performanceService = performanceService;
    }


    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getPerformanceImage(@PathVariable("id") Long id) {
        LOG.info("GET /performance – returning image with id {}", id);

        ImageDto imageDto = performanceService.getImageById(id);
        MediaType mediaType = MediaType.parseMediaType(imageDto.getMimeType());

        return ResponseEntity.ok()
            .contentType(mediaType)
            .body(imageDto.getImage());
    }

}
