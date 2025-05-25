package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Component
public class NewsMapper {
    public NewsListDto toNewsListDto(News news) {
        NewsListDto dto = new NewsListDto(
            news.getId(),
            news.getTitle(),
            news.getSummary(),
            news.getPublishDate(),
            buildImageUrl(news),
            news.getExpirationDate()
        );
        dto.setArticle(news.getArticle());
        dto.setEventName(news.getEvent() != null ? news.getEvent().getName() : null);
        return dto;
    }

    public NewsDetailDto toNewsDetailDto(News news) {
        Long eventId = news.getEvent() != null ? news.getEvent().getId() : null;
        return new NewsDetailDto(
            news.getId(),
            news.getTitle(),
            news.getSummary(),
            news.getPublishDate(),
            buildImageUrl(news),
            news.getArticle(),
            eventId,
            news.getExpirationDate()
        );
    }

    public NewsCreateDto toNewsCreateDto(News news) {
        Long eventId = news.getEvent() != null ? news.getEvent().getId() : null;
        return new NewsCreateDto(
            news.getArticle(),
            news.getTitle(),
            news.getSummary(),
            news.getPublishDate(),
            eventId,
            news.getImage(),
            news.getExpirationDate()
        );
    }

    public News toNewsEntity(NewsCreateDto dto) {
        if (dto == null) {
            return null;
        }

        News news = new News();
        news.setTitle(dto.getTitle());
        news.setArticle(dto.getArticle());
        news.setSummary(dto.getSummary());
        news.setPublishDate(dto.getPublishDate());
        news.setExpirationDate(dto.getExpirationDate());
        return news;
    }

    private String buildImageUrl(News news) {
        if (news.getImage() == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/api/v1/news/")
            .path(news.getId().toString())
            .path("/image")
            .toUriString();
    }
}
