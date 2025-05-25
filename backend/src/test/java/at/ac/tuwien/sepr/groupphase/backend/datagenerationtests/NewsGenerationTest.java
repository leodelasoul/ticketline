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

  private static final String[] TITLES = {"New Ticket Platform \"TixStream\" Revolutionizes Event Booking", "Local Theater Revival Draws Record Crowds",
    "AI-Generated Concerts Spark Debate Across Music Industry"};
  private static final String[] SUMMARIES = {"TixStream is a new AI-powered ticketing platform aiming to transform the live event experience with smarter booking, dynamic pricing, and user-friendly features.",
    "After years of decline, local theater venues are seeing a resurgence thanks to community-driven productions and modernized facilities.",
    "AI-driven musical performances raise questions about the future of live entertainment and artistic authenticity."};
  private static final String[] ARTICLES = {"""
    TixStream, a newly launched ticket sales platform, is gaining rapid traction in the events industry with its
     promise to simplify and personalize the ticket-buying experience. Designed for concerts, sports events, 
     theater shows, and festivals, TixStream uses AI-driven recommendations and dynamic pricing to help users find the best seats at the best prices.
    
    The platform officially went live last week and has already partnered with over 500 venues across North 
    America and Europe. “We saw a huge gap in transparency and user experience when it comes to buying tickets,” 
    said co-founder and CEO Marcus Lin. “TixStream is built to give fans more control and trust when booking live experiences.”
    
    TixStream’s key features include a smart search assistant that learns user preferences, verified digital 
    ticketing to reduce fraud, and flexible payment options including crypto support. One of the most talked-about 
    capabilities is its “Smart Price Tracker,” which alerts users when ticket prices are likely to rise or drop.
    """, """
    In a surprising and heartening turn of events, community theaters across Europe and North America 
    are experiencing a dramatic resurgence. Long overshadowed by blockbuster cinema and high-budget productions, 
    local theaters are now drawing record crowds — and not just from older demographics, but increasingly from younger generations.
    
    Driven by grassroots efforts and new funding initiatives, these small venues are seeing revitalization
    through local storytelling, inclusive casting, and modernized facilities. “We’ve doubled our season subscribers
    in just two years,” said Rosa Mendoza, artistic director of the Stratford Community Playhouse in Ontario. “People are craving shared, real-time experiences again.”
    """, """
    A new trend is causing a stir in the world of live entertainment: AI-generated concerts. 
    These performances, created and even "performed" in real-time by artificial intelligence, are drawing massive audiences — and equally massive debate.
    
    From holographic pop idols whose songs are generated on the fly, to entire jazz ensembles 
    composed of algorithmic improvisation, the line between technology and artistry is being rewritten. 
    Companies like SynthMuse and HarmoniqAI are leading the charge, offering unique, ever-changing musical experiences powered by neural networks trained on decades of recorded music.
    
    “These systems can adapt to the mood of the audience,” explains Dr. Lena Kovac, an AI researcher and musician. 
    “They use biometric data, audience noise levels, and even social media activity during the event to change tempo, key, or lyrics in real-time. It’s a new form of co-creation.”
    """};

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
        assertThat(news.getTitle()).isEqualTo(TITLES[0]);
        assertThat(news.getSummary()).isEqualTo(SUMMARIES[0]);
        assertThat(news.getArticle()).isEqualTo(ARTICLES[0]);
        assertThat(news.getImage()).isNotNull();
        assertThat(news.getPublishDate()).isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
    }

    @Test
    void getSecondGeneratedNews() {
        News news = newsRepository.findNewsById(2L);
        assertThat(news.getTitle()).isEqualTo(TITLES[1]);
        assertThat(news.getSummary()).isEqualTo(SUMMARIES[1]);
        assertThat(news.getArticle()).isEqualTo(ARTICLES[1]);
        assertThat(news.getImage()).isNull();
        assertThat(news.getPublishDate()).isCloseTo(LocalDateTime.now().plusDays(1), within(1, ChronoUnit.MINUTES));
    }
}
