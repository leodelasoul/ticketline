package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import at.ac.tuwien.sepr.groupphase.backend.service.ISeenNewsService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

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

  /**
   * Handles the HTTP POST request to create a new news entry, including optional image upload.
   *
   * @param newsCreateDto the DTO containing the title, article, summary, publish date, and optional event ID
   * @param picture       an optional image file to associate with the news post
   * @return {@link ResponseEntity} containing the created {@link News} object
   * @throws NotFoundException if the referenced event ID (if any) does not exist
   */
  @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<NewsCreateDto> createNews(
    @RequestPart("news") @Valid NewsCreateDto newsCreateDto,
    @RequestPart(value = "picture", required = false) MultipartFile picture) {

    LOG.info("POST /api/v1/news with multipart body");
    LOG.debug("News content:\n{}", newsCreateDto);

    NewsCreateDto createdNews = newsService.create(newsCreateDto, picture);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdNews);
  }
}
