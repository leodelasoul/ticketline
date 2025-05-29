package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeenNewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Component
public class NewsMapper {
    public NewsListDto toNewsListDto(News news) {
        return NewsListDto.builder()
            .id(news.getId())
            .article(news.getArticle())
            .image(buildImageUrl(news))
            .title(news.getTitle())
            .summary(news.getSummary())
            .publishDate(news.getPublishDate())
            .expirationDate(news.getExpirationDate())
            .eventName(news.getEvent() != null ? news.getEvent().getName() : null)
            .build();
    }

    public NewsDetailDto toNewsDetailDto(News news) {
        Long eventId = news.getEvent() != null ? news.getEvent().getId() : null;
        return NewsDetailDto.builder()
            .id(news.getId())
            .title(news.getTitle())
            .summary(news.getSummary())
            .publishDate(news.getPublishDate())
            .expirationDate(news.getExpirationDate())
            .article(news.getArticle())
            .eventId(eventId)
            .image(buildImageUrl(news))
            .build();
    }

    public SeenNewsDetailDto toSeenNewsDetailDto(News news) {
        Long eventId = news.getEvent() != null ? news.getEvent().getId() : null;
        return SeenNewsDetailDto.builder()
          .id(news.getId())
          .title(news.getTitle())
          .summary(news.getSummary())
          .publishDate(news.getPublishDate())
          .expirationDate(news.getExpirationDate())
          .article(news.getArticle())
          .eventId(eventId)
          .imageUrl(news.getImage() != null ? "/api/v1/news/image/" + news.getId() : null)
          .build();
    }

    public NewsCreateDto toNewsCreateDto(News news) {
        Long eventId = news.getEvent() != null ? news.getEvent().getId() : null;
        return NewsCreateDto.builder()
            .eventId(eventId)
            .title(news.getTitle())
            .summary(news.getSummary())
            .article(news.getArticle())
            .publishDate(news.getPublishDate())
            .expirationDate(news.getExpirationDate())
            .image(news.getImage())
            .build();
    }

    public News toNewsEntity(NewsCreateDto dto) {
        if (dto == null) {
            return null;
        }
        return News.builder()
            .title(dto.getTitle())
            .article(dto.getArticle())
            .summary(dto.getSummary())
            .publishDate(dto.getPublishDate())
            .expirationDate(dto.getExpirationDate())
            .build();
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
