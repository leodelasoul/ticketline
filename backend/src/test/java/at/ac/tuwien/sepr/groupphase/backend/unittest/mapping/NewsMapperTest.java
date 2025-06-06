package at.ac.tuwien.sepr.groupphase.backend.unittest.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test"})
@Transactional
public class NewsMapperTest {
    private final NewsMapper mapper = new NewsMapper();

    @Test
    void toNewsDetailDto_withoutEventAndImage() {
        News news = new News();
        news.setId(1L);
        news.setTitle("Title");
        news.setSummary("Summary");
        LocalDateTime publishDate = LocalDateTime.of(2025, 5, 1, 10, 0);
        news.setPublishDate(publishDate);
        news.setArticle("Article");
        news.setExpirationDate(publishDate.plusDays(5));
        NewsDetailDto dto = mapper.toNewsDetailDto(news);
        assertEquals(1L, dto.getId());
        assertEquals("Title", dto.getTitle());
        assertEquals("Summary", dto.getSummary());
        assertEquals(publishDate, dto.getPublishDate());
        assertNull(dto.getImage());
        assertEquals("Article", dto.getArticle());
        assertNull(dto.getEventId());
        assertEquals(publishDate.plusDays(5), dto.getExpirationDate());
    }

    @Test
    void toNewsListDto_withEventAndImage() {
        News news = new News();
        news.setId(2L);
        news.setTitle("ListTitle");
        news.setSummary("ListSummary");
        LocalDateTime publishDate = LocalDateTime.of(2025, 5, 2, 9, 0);
        news.setPublishDate(publishDate);
        news.setArticle("ArticleList");
        news.setExpirationDate(publishDate.plusDays(3));
        Event event = new Event();
        event.setId(3L);
        event.setName("EventName");
        news.setEvent(event);
        byte[] imageBytes = new byte[] {1, 2, 3};
        news.setImage(imageBytes);
        NewsListDto dto = mapper.toNewsListDto(news);
        assertEquals(2L, dto.getId());
        assertEquals("ListTitle", dto.getTitle());
        assertEquals("ListSummary", dto.getSummary());
        assertEquals("ArticleList", dto.getArticle());
        assertEquals("EventName", dto.getEventName());
        assertEquals(publishDate, dto.getPublishDate());
        assertNotNull(dto.getImage());
        assertTrue(dto.getImage().endsWith("/api/v1/news/2/image"));
        assertEquals(publishDate.plusDays(3), dto.getExpirationDate());
    }

    @Test
    void toNewsCreateDto_withAllFields() {
        News news = new News();
        news.setArticle("CreateArticle");
        news.setTitle("CreateTitle");
        news.setSummary("CreateSummary");
        LocalDateTime publishDate = LocalDateTime.of(2025, 5, 10, 8, 0);
        news.setPublishDate(publishDate);
        news.setExpirationDate(publishDate.plusDays(7));

        byte[] image = {9, 8, 7};
        news.setImage(image);

        Event event = new Event();
        event.setId(42L);
        news.setEvent(event);

        NewsCreateDto dto = mapper.toNewsCreateDto(news);

        assertEquals("CreateArticle", dto.getArticle());
        assertEquals("CreateTitle", dto.getTitle());
        assertEquals("CreateSummary", dto.getSummary());
        assertEquals(publishDate, dto.getPublishDate());
        assertEquals(publishDate.plusDays(7), dto.getExpirationDate());
        assertEquals(42L, dto.getEventId());
        assertArrayEquals(image, dto.getImage());
    }


    @Test
    void toNewsEntity_shouldMapAllFields() {
        NewsCreateDto dto = new NewsCreateDto();
        dto.setTitle("MappedTitle");
        dto.setArticle("MappedArticle");
        dto.setSummary("MappedSummary");
        LocalDateTime publishDate = LocalDateTime.of(2025, 6, 1, 12, 0);
        dto.setPublishDate(publishDate);
        dto.setExpirationDate(publishDate.plusDays(2));

        News news = mapper.toNewsEntity(dto);

        assertEquals("MappedTitle", news.getTitle());
        assertEquals("MappedArticle", news.getArticle());
        assertEquals("MappedSummary", news.getSummary());
        assertEquals(publishDate, news.getPublishDate());
        assertEquals(publishDate.plusDays(2), news.getExpirationDate());
    }

}
