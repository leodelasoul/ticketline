package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class NewsService implements INewsService {

    private final NewsRepository newsRepository;
    private final NewsMapper newsMapper;

    @Autowired
    public NewsService(NewsRepository newsRepository, NewsMapper newsMapper) {
        this.newsRepository = newsRepository;
        this.newsMapper = newsMapper;
    }

    @Override
    public List<NewsListDto> getLatestNewsListDtos(int count) {
        Pageable page = PageRequest.of(
            0,
            count,
            Sort.by("publishDate").ascending()
                .and(Sort.by("title").ascending())
        );
        List<News> newsList = newsRepository.findByPublishDateGreaterThanEqualOrderByPublishDateAscTitleAsc(LocalDate.now(), page);
        List<NewsListDto> newsListDtoList = new ArrayList<>(newsList.size());
        for (News news : newsList) {
            newsListDtoList.add(newsMapper.toNewsListDto(news));
        }
        return newsListDtoList;
    }

    @Override
    public NewsDetailDto getNewsDetailDtoById(long id) {
        News news = newsRepository.findNewsById(id);
        if (news == null) {
            throw new NotFoundException("News with id " + id + " not found");
        }
        return newsMapper.toNewsDetailDto(news);
    }
}
