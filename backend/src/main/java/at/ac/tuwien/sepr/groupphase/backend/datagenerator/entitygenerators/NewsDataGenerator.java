package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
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

/**
 * Class for data generation for News.
 */
@Component
public class NewsDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_NEWS_TO_GENERATE = 30;
    private static final String[] TITLES = {
        "New Ticket Platform \"TixStream\" Revolutionizes Event Booking",
        "Local Theater Revival Draws Record Crowds",
        "AI-Generated Concerts Spark Debate Across Music Industry"
    };
    private static final String[] SUMMARIES = {
        "TixStream is a new AI-powered ticketing platform aiming to transform the live event experience with smarter booking, dynamic pricing, and user-friendly features.",
        "After years of decline, local theater venues are seeing a resurgence thanks to community-driven productions and modernized facilities.",
        "AI-driven musical performances raise questions about the future of live entertainment and artistic authenticity."
    };
    private static final String[] ARTICLES = {
        """
            TixStream, a newly launched ticket sales platform, is gaining rapid traction in the events industry with its
            promise to simplify and personalize the ticket-buying experience. Designed for concerts, sports events,
            theater shows, and festivals, TixStream uses AI-driven recommendations and dynamic pricing to help users find the best seats at the best prices.

            The platform officially went live last week and has already partnered with over 500 venues across North
            America and Europe. "We saw a huge gap in transparency and user experience when it comes to buying tickets,"
            said co-founder and CEO Marcus Lin. "TixStream is built to give fans more control and trust when booking live experiences."

            TixStream's key features include a smart search assistant that learns user preferences, verified digital
            ticketing to reduce fraud, and flexible payment options including crypto support. One of the most talked-about
            capabilities is its "Smart Price Tracker," which alerts users when ticket prices are likely to rise or drop.
            """,
        """
            In a surprising and heartening turn of events, community theaters across Europe and North America
            are experiencing a dramatic resurgence. Long overshadowed by blockbuster cinema and high-budget productions,
            local theaters are now drawing record crowds — and not just from older demographics, but increasingly from younger generations.

            Driven by grassroots efforts and new funding initiatives, these small venues are seeing revitalization
            through local storytelling, inclusive casting, and modernized facilities. "We've doubled our season subscribers
            in just two years," said Rosa Mendoza, artistic director of the Stratford Community Playhouse in Ontario. "People are craving shared, real-time experiences again."
            """,
        """
            A new trend is causing a stir in the world of live entertainment: AI-generated concerts.
            These performances, created and even "performed" in real-time by artificial intelligence, are drawing massive audiences — and equally massive debate.

            From holographic pop idols whose songs are generated on the fly, to entire jazz ensembles
            composed of algorithmic improvisation, the line between technology and artistry is being rewritten.
            Companies like SynthMuse and HarmoniqAI are leading the charge, offering unique, ever-changing musical experiences powered by neural networks trained on decades of recorded music.
            """
    };
    private static final LocalDateTime TEST_NEWS_DATE = LocalDateTime.now();
    private final NewsRepository newsRepository;
    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
    private final byte[][] image = new byte[3][];

    @Autowired
    public NewsDataGenerator(NewsRepository newsRepository, EventRepository eventRepository, PerformanceRepository performanceRepository) {
        this.newsRepository = newsRepository;
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (newsRepository.count() > 0) {
            LOGGER.info("News already generated");
        } else {
            LOGGER.info("Loading example image");
            try {
                image[0] = new ClassPathResource("test-data/newsPicture1.jpg").getContentAsByteArray();
                image[1] = new ClassPathResource("test-data/newsPicture2.jpg").getContentAsByteArray();
                image[2] = new ClassPathResource("test-data/newsPicture3.jpg").getContentAsByteArray();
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
                int variantIndex = i % 3;
                Event event = eventRepository.getReferenceById(i % (eventRepository.count() - 85) + 1);
                List<Performance> performance = performanceRepository.getPerformanceByEvent(event);
                LocalDateTime expirationDate;
                if (! performance.isEmpty()) {
                    expirationDate = performance.getFirst().getStartTime();
                    for (int j = 1; j < performance.size(); j++) {
                        Performance performance1 = performance.get(j);
                        if (performance1.getStartTime().isBefore(expirationDate)) {
                            expirationDate = performance1.getStartTime();
                        }
                    }
                } else {
                    expirationDate = LocalDateTime.now().plusDays(7 * (i + 1));
                }
                News.NewsBuilder newsBuild = News.builder()
                    .title(TITLES[variantIndex])
                    .summary(SUMMARIES[variantIndex])
                    .article(ARTICLES[variantIndex])
                    .publishDate(TEST_NEWS_DATE.plusDays(i))
                    .expirationDate(expirationDate).event(event);
                if (i % 4 == 0) {
                    newsBuild.image(image[variantIndex])
                        .mimeType("image/jpeg");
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