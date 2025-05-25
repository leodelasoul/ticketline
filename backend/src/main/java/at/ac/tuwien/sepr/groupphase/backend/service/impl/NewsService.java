package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class NewsService implements INewsService {

    private final NewsRepository newsRepository;
    private final NewsMapper newsMapper;
    private final SeenNewsRepository seenNewsRepository;
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    @Autowired
    private EventRepository eventRepository;

    @Autowired
    public NewsService(NewsRepository newsRepository, NewsMapper newsMapper, SeenNewsRepository seenNewsRepository) {
        this.newsRepository = newsRepository;
        this.newsMapper = newsMapper;
        this.seenNewsRepository = seenNewsRepository;
    }


    @Override
    public List<NewsListDto> getLatestNewsListDtos(int count) {
        LOG.trace("Fetching latest {} news", count);
        Pageable page = PageRequest.of(
            0,
            count,
            Sort.by("publishDate").ascending()
                .and(Sort.by("title").ascending())
        );
        List<News> newsList = newsRepository.findByExpirationDateGreaterThanOrderByExpirationDateAscPublishDateDesc(LocalDateTime.now(), page);
        List<NewsListDto> newsListDtoList = new ArrayList<>(newsList.size());
        for (News news : newsList) {
            newsListDtoList.add(newsMapper.toNewsListDto(news));
        }
        return newsListDtoList;
    }

    @Override
    public NewsDetailDto getNewsDetailDtoById(long id) {
        LOG.trace("Fetching news with id {}", id);
        News news = newsRepository.findNewsById(id);
        if (news == null) {
            throw new NotFoundException("News with id " + id + " not found");
        }
        return newsMapper.toNewsDetailDto(news);
    }

    @Override
    public byte[] getImageById(Long id) {
        LOG.trace("Fetching image for news with id {}", id);
        News news = newsRepository.findNewsById(id);
        if (news == null || news.getImage() == null) {
            throw new NotFoundException("Image for news id " + id + " not found");
        }
        return news.getImage();
    }

    @Override
    @Transactional
    public void deleteNews(Long id) {
        LOG.trace("Deleting news with id {}", id);
        News news = newsRepository.findNewsById(id);
        if (news == null) {
            throw new NotFoundException("News with id " + id + " not found");
        }
        seenNewsRepository.deleteAllByNews(news);
        newsRepository.delete(news);
    }

    @Override
    public NewsCreateDto create(NewsCreateDto newsCreateDto, MultipartFile picture) {
        LOG.trace("Create({})", newsCreateDto);

        News news = new News();
        news.setTitle(newsCreateDto.getTitle());
        news.setArticle(newsCreateDto.getArticle());
        news.setPublishDate(newsCreateDto.getPublishDate());
        news.setSummary(newsCreateDto.getSummary());
        news.setExpirationDate(newsCreateDto.getExpirationDate());

        if (newsCreateDto.getEventId() != null) {
            Event event = eventRepository.findById(newsCreateDto.getEventId())
                .orElseThrow(() -> new NotFoundException("Event with ID " + newsCreateDto.getEventId() + " not found"));
            news.setEvent(event);
        }

        if (picture != null && !picture.isEmpty()) {
            try {
                news.setImage(picture.getBytes());
            } catch (IOException e) {
                throw new RuntimeException("Failed to read image file", e);
            }
        }

        newsRepository.save(news);
        return newsMapper.toNewsCreateDto(news);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NewsListDto> searchNews(NewsSearchDto sp, Pageable pageable) {
        LOG.trace("Search for news with {}", sp);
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
