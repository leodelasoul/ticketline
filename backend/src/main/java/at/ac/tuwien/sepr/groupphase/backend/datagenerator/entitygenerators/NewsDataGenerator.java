package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class NewsDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final NewsRepository newsRepository;
    private final EventRepository eventRepository;

    private static final int NUMBER_OF_NEWS_TO_GENERATE = 30;
    private static final String TEST_NEWS_TITLE = "Title";
    private static final String TEST_NEWS_SUMMARY = "Summary";
    private static final String TEST_NEWS_ARTICLE = "Article";
    private static final LocalDateTime TEST_NEWS_DATE = LocalDateTime.now().plusMinutes(10);
    private byte[] image;


    @Autowired
    public NewsDataGenerator(NewsRepository newsRepository, EventRepository eventRepository) {
        this.newsRepository = newsRepository;
        this.eventRepository = eventRepository;
    }

    public void generateData() {
        if (newsRepository.count() > 0) {
            LOGGER.info("News already generated");
        } else {
            LOGGER.info("Loading example image");
            try {
                image = new ClassPathResource("test-data/example.png").getContentAsByteArray();
            } catch (IOException e) {
                LOGGER.error("Could not read test-data/example.png", e);
            }
            List<News> news = generateNews();
            LOGGER.info("Successfully generated {} news", news.size());
        }
    }

    private List<News> generateNews() {
        List<News> newsList = new ArrayList<>();
        try {
            LOGGER.info("generating {} newsList entries", NUMBER_OF_NEWS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_NEWS_TO_GENERATE; i++) {
                News.NewsBuilder newsBuild = News.NewsBuilder.aNews()
                    .withTitle(TEST_NEWS_TITLE + " " + i)
                    .withSummary(TEST_NEWS_SUMMARY + " " + i)
                    .withArticle(TEST_NEWS_ARTICLE + " " + i)
                    .withPublichedAt(TEST_NEWS_DATE.plusDays(i % 3))
                    .withEvent(eventRepository.getReferenceById(i % (eventRepository.count() - 85) + 1));
                if (i % 10 == 0) {
                    newsBuild.withImage(image);
                }
                News news = newsBuild.build();
                LOGGER.debug("saving news {}", news);
                newsRepository.save(news);
                newsList.add(news);
            }
        } catch (Exception e) {
            LOGGER.error("error generating news", e);
        }
        return newsList;
    }
}

