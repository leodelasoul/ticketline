package at.ac.tuwien.sepr.groupphase.backend.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class NewsGenerationTest {

    @Autowired
    private NewsRepository newsRepository;

    @Test
    void getAllGeneratedNews() {
        List<News> news = newsRepository.findAll();
        assertThat(news).hasSize(30);
    }

    @Test
    void getFirstGeneratedNews() {
        News news = newsRepository.findNewsById(1L);
        assertThat(news.getTitle()).isEqualTo("Title 0");
        assertThat(news.getSummary()).isEqualTo("Summary 0");
        assertThat(news.getArticle()).isEqualTo("Article 0");
        assertThat(news.getImage()).isNotNull();
        assertThat(news.getPublishDate()).isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
    }

    @Test
    void getSecondGeneratedNews() {
        News news = newsRepository.findNewsById(2L);
        assertThat(news.getTitle()).isEqualTo("Title 1");
        assertThat(news.getSummary()).isEqualTo("Summary 1");
        assertThat(news.getArticle()).isEqualTo("Article 1");
        assertThat(news.getImage()).isNull();
        assertThat(news.getPublishDate()).isCloseTo(LocalDateTime.now().plusDays(1), within(1, ChronoUnit.MINUTES));
    }
}
