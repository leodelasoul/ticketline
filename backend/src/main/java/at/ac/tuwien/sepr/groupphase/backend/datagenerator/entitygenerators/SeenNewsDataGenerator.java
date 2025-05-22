package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;


import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNews;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for data generation for SeenNews.
 */
@Component
public class SeenNewsDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final SeenNewsRepository seenNewsRepository;
    private final NewsRepository newsRepository;
    private final UserRepository userRepository;

    private static final int NUMBER_OF_SEEN_NEWS_TO_GENERATE = 10;

    @Autowired
    public SeenNewsDataGenerator(SeenNewsRepository seenNewsRepository, NewsRepository newsRepository, UserRepository userRepository) {
        this.seenNewsRepository = seenNewsRepository;
        this.newsRepository = newsRepository;
        this.userRepository = userRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (seenNewsRepository.count() > 0) {
            LOGGER.info("Seen news already generated");
        } else {
            List<SeenNews> seenNews = generateSeenNews();
            LOGGER.info("Successfully generated {} seenNews", seenNews.size());
        }
    }

    private List<SeenNews> generateSeenNews() {
        List<SeenNews> seenNews = new ArrayList<>();
        try {
            LOGGER.info("generating {} seenNews entries", NUMBER_OF_SEEN_NEWS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_SEEN_NEWS_TO_GENERATE; i++) {
                SeenNews seenNew = SeenNews.SeenNewsBuilder.aSeenNews()
                    .withNews(newsRepository.getReferenceById((long) i + 1))
                    .withUser(userRepository.getReferenceById(1L))
                    .build();
                LOGGER.debug("saving seenNews {}", seenNew);
                seenNewsRepository.save(seenNew);
                seenNews.add(seenNew);
            }
        } catch (Exception e) {
            LOGGER.error("error generating seenNews", e);
        }
        return seenNews;
    }
}

