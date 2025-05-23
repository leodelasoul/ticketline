package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class NewsMapper {
    public NewsListDto toNewsListDto(News news) {
        return new NewsListDto(
            news.getId(),
            news.getTitle(),
            news.getSummary(),
            news.getPublishDate(),
            encodeImage(news.getImage())
        );
    }

    public NewsDetailDto toNewsDetailDto(News news) {
        String img = encodeImage(news.getImage());
        Long eventId = news.getEvent() != null ? news.getEvent().getId() : null;
        return new NewsDetailDto(
            news.getId(),
            news.getTitle(),
            news.getSummary(),
            news.getPublishDate(),
            img,
            news.getArticle(),
            eventId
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

    private String encodeImage(byte[] img) {
        if (img == null) {
            return null;
        }
        String base64 = Base64.getEncoder().encodeToString(img);
        return "data:image/png;base64," + base64;
    }
}
