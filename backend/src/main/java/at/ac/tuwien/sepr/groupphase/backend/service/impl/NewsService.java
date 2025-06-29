package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.exception.ImageProcessingException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class NewsService implements INewsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final NewsRepository newsRepository;
    private final NewsMapper newsMapper;
    private final EventRepository eventRepository;
    private final SeenNewsService seenNewsService;

    @Autowired
    public NewsService(NewsRepository newsRepository, NewsMapper newsMapper, EventRepository eventRepository,  SeenNewsService seenNewsService) {
        this.newsRepository = newsRepository;
        this.newsMapper = newsMapper;
        this.eventRepository = eventRepository;
        this.seenNewsService = seenNewsService;
    }


    @Override
    public List<NewsListDto> getLatestNewsListDtos(String email, int pageSize) {
        LOGGER.debug("Fetching latest {} news for the user {}", pageSize, email);
        Set<Long> seenIds = seenNewsService.getSeenNewsIds(email);
        List<NewsListDto> result = new ArrayList<>(pageSize);

        int pageIndex = 0;
        Pageable pageRequest = PageRequest.of(
            pageIndex,
            pageSize,
            Sort.by("expirationDate").ascending()
                .and(Sort.by("publishDate").descending())
        );
        while (result.size() < pageSize) {
            List<News> page = newsRepository
                .findByExpirationDateGreaterThanOrderByExpirationDateAscPublishDateDesc(
                    LocalDateTime.now(), pageRequest
                );
            if (page.isEmpty()) {
                break;
            }
            for (News n : page) {
                if (result.size() == pageSize) {
                    break;
                }
                if (!seenIds.contains(n.getId())) {
                    result.add(newsMapper.toNewsListDto(n));
                }
            }
            if (page.size() < pageSize) {
                break;
            }
            pageIndex++;
            pageRequest = pageRequest.withPage(pageIndex);
        }
        return result;
    }

    @Override
    public NewsDetailDto getNewsDetailDtoById(long id) {
        LOGGER.debug("Fetching news with id {}", id);
        News news = newsRepository.findNewsById(id);
        if (news == null) {
            throw new NotFoundException("News with id " + id + " not found");
        }
        return newsMapper.toNewsDetailDto(news);
    }

    @Override
    public byte[] getImageById(Long id) {
        LOGGER.debug("Fetching image for news with id {}", id);
        News news = newsRepository.findNewsById(id);
        if (news == null || news.getImage() == null) {
            throw new NotFoundException("Image for news id " + id + " not found");
        }
        return news.getImage();
    }

    @Override
    @Transactional
    public void deleteNews(Long id) {
        LOGGER.debug("Deleting news with id {}", id);
        News news = newsRepository.findNewsById(id);
        if (news == null) {
            throw new NotFoundException("News with id " + id + " not found");
        }
        newsRepository.delete(news);
    }

    @Override
    public NewsCreateDto create(NewsCreateDto newsCreateDto, MultipartFile picture) {
        LOGGER.debug("Creating: {}", newsCreateDto);

        News news = newsMapper.toNewsEntity(newsCreateDto);

        if (newsCreateDto.getEventId() != null) {
            Event event = eventRepository.findById(newsCreateDto.getEventId())
                .orElseThrow(() -> new NotFoundException("Event with ID " + newsCreateDto.getEventId() + " not found"));
            news.setEvent(event);
        }

        if (picture != null && ! picture.isEmpty()) {
            try {
                news.setImage(picture.getBytes());
                news.setMimeType(picture.getContentType());
            } catch (IOException e) {
                throw new ImageProcessingException("Failed to read the uploaded image", e);
            }
        }

        newsRepository.save(news);
        return newsMapper.toNewsCreateDto(news);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NewsListDto> searchNews(NewsSearchDto sp, Pageable pageable) {
        LOGGER.debug("Search for news with {}", sp);
        if (pageable.getPageSize() < 1 || pageable.getPageSize() > 100) {
            throw new PaginationException("Page size must be between 1 and 100");
        }

        LocalDateTime pubAfter = sp.getPublishDateAfter() == null
            ? null
            : sp.getPublishDateAfter().atStartOfDay();
        LocalDateTime expAfter = sp.getExpirationDateAfter() == null
            ? null
            : sp.getExpirationDateAfter().atStartOfDay();

        Page<News> page = newsRepository.searchNewsPage(
            sp.getSearchTerm(),
            pubAfter,
            expAfter,
            pageable
        );

        return page.map(newsMapper::toNewsListDto);
    }
}
