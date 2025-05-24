package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles({"test", "generateData"})
class UpcomingNewsTest {

    @Autowired
    private NewsRepository newsRepository;

    @Test
    @DisplayName("Empty DB → findTop10… returns empty list")
    void returnsEmptyListWhenNoNewsExist() {
        Pageable limit10 = PageRequest.of(0, 10);
        List<News> newsList =
            newsRepository.findByExpirationDateGreaterThanOrderByExpirationDateAscPublishDateDesc(LocalDateTime.now(), limit10);

        assertThat(newsList).isEmpty();
    }

    @Test
    @DisplayName("Only news with expirationDate ≥ now are returned")
    void returnsOnlyNewsAfterNow() {
        Pageable limit10 = PageRequest.of(0, 10);
        // older than now → should be filtered out
        // the given dates are increased by a day to simulate the "past" news to be old
        LocalDateTime base = LocalDateTime.now();

        LocalDateTime oldDate = base.plusDays(1);
        LocalDateTime newDate = base.plusDays(3);

        News past = News.NewsBuilder.aNews()
            .withTitle("Old News")
            .withSummary("older")
            .withArticle("older article")
            .withPublishDate(base)
            .withExpirationDate(oldDate)
            .build();
        newsRepository.save(past);


        News future = News.NewsBuilder.aNews()
            .withTitle("Future")
            .withSummary("new")
            .withArticle("new article")
            .withPublishDate(base)
            .withExpirationDate(newDate)
            .build();
        newsRepository.save(future);

        LocalDateTime simulatedNow = LocalDateTime.now().plusDays(2);

        List<News> newsList =
            newsRepository.findByExpirationDateGreaterThanOrderByExpirationDateAscPublishDateDesc(simulatedNow, limit10);

        assertThat(newsList)
            .hasSize(1)
            .first()
            .isEqualTo(future);
    }

    @Test
    @DisplayName("Sorting: by expirationDate, then by publishDate when expiration dates are equal")
    void returnsNewsSortedByExpirationDateAndPublishDate() {
        Pageable limit10 = PageRequest.of(0, 10);
        LocalDateTime base = LocalDateTime.now();
        LocalDateTime sameDate = LocalDateTime.now().plusDays(2);

        News bNews = News.NewsBuilder.aNews()
            .withTitle("B Title")
            .withSummary("B")
            .withArticle("B")
            .withPublishDate(base.minusDays(1))
            .withExpirationDate(sameDate)
            .build();
        News aNews = News.NewsBuilder.aNews()
            .withTitle("A Title")
            .withSummary("A")
            .withArticle("A")
            .withPublishDate(base)
            .withExpirationDate(sameDate)
            .build();

        newsRepository.save(bNews);
        newsRepository.save(aNews);

        List<News> newsList =
            newsRepository.findByExpirationDateGreaterThanOrderByExpirationDateAscPublishDateDesc(LocalDateTime.now(), limit10);

        assertThat(newsList)
            .hasSize(2)
            .containsExactly(aNews, bNews);
    }

    @Test
    @DisplayName("Limiting results to 10 items")
    void returnsAtMostTenResults() {
        Pageable limit10 = PageRequest.of(0, 10);
        LocalDateTime base = LocalDateTime.now().plusDays(1);

        // create 15 future items on consecutive days
        for (int i = 0; i < 15; i++) {
            News n = News.NewsBuilder.aNews()
                .withTitle("Title " + i)
                .withSummary("sum")
                .withArticle("art")
                .withPublishDate(LocalDateTime.now())
                .withExpirationDate(base.plusDays(i))
                .build();
            newsRepository.save(n);
        }

        List<News> newsList =
            newsRepository.findByExpirationDateGreaterThanOrderByExpirationDateAscPublishDateDesc(LocalDateTime.now(), limit10);

        assertThat(newsList)
            .hasSize(10)
            .extracting(News::getExpirationDate)
            .first()
            .isEqualTo(base);
        assertThat(newsList.get(9).getExpirationDate()).isEqualTo(base.plusDays(9));
    }

}
