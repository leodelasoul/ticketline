package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles({"test", "generateData"})
@Transactional
class NewsDetailTest {

    @Autowired
    private NewsMapper mapper;

    @Test
    void toNewsDetailDto_ShouldMapAllFields_WhenEventAndImagePresent() {
        News news = new News();
        news.setId(10L);
        news.setTitle("Test Title");
        news.setSummary("Test Summary");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expirationDate = LocalDateTime.of(2025, 5, 12, 10, 10);
        news.setPublishDate(now);
        byte[] img = new byte[]{(byte) 0xFF, (byte) 0x00};
        news.setImage(img);
        news.setArticle("This is an article.");
        Event event = new Event();
        event.setId(20L);
        news.setEvent(event);
        news.setExpirationDate(expirationDate);

        NewsDetailDto dto = mapper.toNewsDetailDto(news);

        assertEquals(10L, dto.getId());
        assertEquals("Test Title", dto.getTitle());
        assertEquals("Test Summary", dto.getSummary());
        assertEquals(now, dto.getPublishDate());
        String expectedImg = "http://localhost/api/v1/news/10/image";
        assertEquals(expectedImg, dto.getImage());
        assertEquals("This is an article.", dto.getArticle());
        assertEquals(20L, dto.getEventId());
        assertEquals(expirationDate, dto.getExpirationDate());
    }

    @Test
    void toNewsDetailDto_ShouldHandleNullImageAndNullEvent() {
        News news = new News();
        news.setId(11L);
        news.setTitle("Title2");
        news.setSummary("Summary2");
        LocalDateTime now2 = LocalDateTime.now();
        news.setPublishDate(now2);
        news.setImage(null);
        news.setArticle("Article2");
        news.setEvent(null);
        LocalDateTime expirationDate2 = LocalDateTime.of(2025, 5, 12, 10, 10);
        news.setExpirationDate(expirationDate2);

        NewsDetailDto dto = mapper.toNewsDetailDto(news);

        assertEquals(11L, dto.getId());
        assertEquals("Title2", dto.getTitle());
        assertEquals("Summary2", dto.getSummary());
        assertEquals(now2, dto.getPublishDate());
        assertNull(dto.getImage());
        assertEquals("Article2", dto.getArticle());
        assertNull(dto.getEventId());
        assertEquals(expirationDate2, dto.getExpirationDate());
    }
}
