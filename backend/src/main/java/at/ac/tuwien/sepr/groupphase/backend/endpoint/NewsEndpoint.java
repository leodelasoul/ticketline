package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/news")
public class NewsEndpoint {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final INewsService newsService;

    @Autowired
    public NewsEndpoint(INewsService newsService) {
        this.newsService = newsService;
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping
    public List<NewsListDto> getLatestNews() {
        LOG.info("GET /news – returning 10 most recent items");
        List<News> newsList = newsService.getLatestNews(10);
        return newsList.stream()
            .map(n -> new NewsListDto(
                n.getId(),
                n.getTitle(),
                n.getSummary(),
                n.getPublishDate(),
                encodeImage(n.getImage())
            ))
            .collect(Collectors.toList());
    }

    private String encodeImage(byte[] img) {
        if (img == null) {
            return null;
        }
        String base64 = Base64.getEncoder().encodeToString(img);
        return "data:image/png;base64," + base64;
    }
}
