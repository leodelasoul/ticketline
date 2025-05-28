package at.ac.tuwien.sepr.groupphase.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNews;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNewsId;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.SeenNewsService;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "generateData"})
@Transactional
class SeenNewsServiceTest {
    @Mock
    private SeenNewsRepository seenNewsRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NewsRepository newsRepository;
    @InjectMocks
    private SeenNewsService seenNewsService;

    @Test
    void markAsSeen_notPreviouslySeen_shouldSave() {
        Long userId = 1L, newsId = 2L;
        User user = new User();
        user.setEmail("email@email.com");
        user.setId(userId);
        News news = new News();
        news.setId(newsId);
        SeenNewsId id = new SeenNewsId(userId, newsId);
        when(userRepository.findUserByEmail("email@email.com")).thenReturn(user);
        when(newsRepository.findNewsById(newsId)).thenReturn(news);
        when(seenNewsRepository.findSeenNewsById(id)).thenReturn(null);
        seenNewsService.markAsSeen("email@email.com", newsId);
        verify(seenNewsRepository).save(any(SeenNews.class));
    }

    @Test
    void markAsSeen_alreadySeen_shouldNotSave() {
        Long userId = 1L, newsId = 2L;
        User user = new User();
        user.setId(userId);
        user.setEmail("email@email.com");
        News news = new News();
        news.setId(newsId);
        SeenNewsId id = new SeenNewsId(userId, newsId);
        when(userRepository.findUserByEmail("email@email.com")).thenReturn(user);
        when(newsRepository.findNewsById(newsId)).thenReturn(news);
        when(seenNewsRepository.findSeenNewsById(id)).thenReturn(new SeenNews(user, news));
        seenNewsService.markAsSeen("email@email.com", newsId);
        verify(seenNewsRepository, never()).save(any());
    }

    @Test
    void getSeenNewsIds_shouldReturnSetOfIds() {
        User user1 = new User();
        user1.setId(1L);
        user1.setEmail("email@email.com");
        News news1 = new News();
        news1.setId(10L);
        News news2 = new News();
        news2.setId(20L);
        SeenNews s1 = new SeenNews(user1, news1);
        SeenNews s2 = new SeenNews(user1, news2);
        when(seenNewsRepository.findAll()).thenReturn(List.of(s1, s2));
        when(userRepository.findUserByEmail("email@email.com")).thenReturn(user1);
        Set<Long> result = seenNewsService.getSeenNewsIds("email@email.com");
        assertEquals(Set.of(10L, 20L), result);
    }
}