package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.service.IPerformanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping("/api/v1/performance")
public class PerformanceEndpoint {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IPerformanceService performanceService;

    @Autowired
    public PerformanceEndpoint(IPerformanceService performanceService) {
        this.performanceService = performanceService;
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getPerformanceImage(@PathVariable("id") Long id) {
        LOG.info("GET api/v1/performance/{}/image", id);

        ImageDto imageDto = performanceService.getImageById(id);
        MediaType mediaType = MediaType.parseMediaType(imageDto.getMimeType());

        return ResponseEntity.ok()
            .contentType(mediaType)
            .body(imageDto.getImage());
    }

}
