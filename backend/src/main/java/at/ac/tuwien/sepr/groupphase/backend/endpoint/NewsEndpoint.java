package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import at.ac.tuwien.sepr.groupphase.backend.service.ISeenNewsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/news")
public class NewsEndpoint {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final INewsService newsService;
    private final ISeenNewsService seenNewsService;
    private final NewsMapper newsMapper;

    @Autowired
    public NewsEndpoint(INewsService newsService, ISeenNewsService seenNewsService, NewsMapper newsMapper) {
        this.newsService = newsService;
        this.seenNewsService = seenNewsService;
        this.newsMapper = newsMapper;
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping
    public List<NewsListDto> getLatestNews(@RequestParam(value = "userId") Long userId) {
        LOG.info("GET /news – returning 10 most recent items for user {}", userId);
        // Pageable? Just increase limit? Remove limit?
        List<NewsListDto> newsDtoList = newsService.getLatestNewsListDtos(100);
        Set<Long> seenIds = seenNewsService.getSeenNewsIds(userId);
        return newsDtoList.stream()
            .filter(news -> !seenIds.contains(news.getId()))
            .limit(10)
            .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/{id}")
    public NewsDetailDto getNewsDetail(@PathVariable("id") Long id, @RequestParam(value = "userId") Long userId) {
        LOG.info("GET /news – returning news with id {} for user {}", id, userId);
        NewsDetailDto newsDetailDto = newsService.getNewsDetailDtoById(id);
        seenNewsService.markAsSeen(userId, id);
        return newsDetailDto;
    }
}
