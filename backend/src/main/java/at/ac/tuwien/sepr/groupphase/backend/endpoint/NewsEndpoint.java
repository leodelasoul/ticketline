package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import at.ac.tuwien.sepr.groupphase.backend.service.ISeenNewsService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    /**
     * Retrieves the upcoming news for the user.
     *
     * @param userId id of the user who wants to see the news. This is needed to filter out the news that the user has seen.
     * @return list of news that the user hasn't seen.
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping
    public List<NewsListDto> getLatestNews(@RequestParam(value = "userId") Long userId) {
        LOG.info("GET /news – returning 10 most recent items for user {}", userId);
        List<NewsListDto> newsDtoList = newsService.getLatestNewsListDtos(100);
        Set<Long> seenIds = seenNewsService.getSeenNewsIds(userId);
        return newsDtoList.stream()
            .filter(news -> !seenIds.contains(news.getId()))
            .limit(10)
            .collect(Collectors.toList());
    }

    /**
     * Retrieves and returns the details of a specific news entity.
     *
     * @param id     id of the news to be retrieved
     * @param userId id of the user who wants to see the news. This is needed to mark the news as seen.
     * @return details of the news
     */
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

    /**
     * Retrieves and returns the image of a specific news entity if it has one.
     *
     * @param id id of the news to query.
     * @return image of the news if it exists.
     */
    @GetMapping(value = "/{id}/image", produces = {MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_JPEG_VALUE})
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    public ResponseEntity<byte[]> getImage(@PathVariable("id") Long id) {
        LOG.info("GET /news - returning image for news with id {}", id);
        byte[] image = newsService.getImageById(id);
        return ResponseEntity
            .ok()
            .body(image);
    }

    /**
     * Deletes a specific news entity. Admin only.
     *
     * @param id id of the news to delete
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNews(@PathVariable("id") Long id) {
        LOG.info("DELETE /news/{} – deleting news", id);
        newsService.deleteNews(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Views and filters ALL the news in the database. Admin only.
     *
     * @param searchParameters the search parameters to filter the news with
     * @param pageable         pagination and number of items on a page
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<Page<NewsListDto>> searchNews(
        @Valid NewsSearchDto searchParameters,
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        LOG.info("GET /news/search – params {}", searchParameters);
        Page<NewsListDto> result = newsService.searchNews(searchParameters, pageable);
        return ResponseEntity.ok(result);
    }
}
