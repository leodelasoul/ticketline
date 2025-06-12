package at.ac.tuwien.sepr.groupphase.backend.unittest.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNews;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNewsId;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.SeenNewsService;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test"})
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
    @Mock
    private NewsMapper newsMapper;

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

  @Test
  void getSeenNews_userWithSeenNews_shouldReturnDtosWithImageUrl() {
    User user = new User();
    user.setId(1L);
    user.setEmail("jane.doe@test.com");
    News news = new News();
    news.setId(10L);
    news.setTitle("News Title");
    news.setImage(new byte[]{1, 2, 3});
    SeenNews seenNews = new SeenNews();
    seenNews.setUser(user);
    seenNews.setNews(news);
    NewsDetailDto dto = new NewsDetailDto();

    dto.setId(10L);
    dto.setTitle("News Title");

    when(seenNewsRepository.findByUserOrderByNews_ExpirationDateDesc(user)).thenReturn(List.of(seenNews));
    when(newsMapper.toNewsDetailDto(news)).thenReturn(dto);
    when(userRepository.findUserByEmail("jane.doe@test.com")).thenReturn(user);
    List<NewsDetailDto> result = seenNewsService.getSeenNews("jane.doe@test.com");

    assertEquals(1, result.size());
    assertEquals("News Title", result.getFirst().getTitle());
    assertEquals("/api/v1/news/image/10", result.getFirst().getImage());
  }

  @Test
  void getSeenNews_userWithSeenNews_noImage_shouldHaveNullImageUrl() {
    User user = new User();
    user.setId(2L);
    News news = new News();
    news.setId(20L);
    SeenNews seenNews = new SeenNews();
    seenNews.setUser(user);
    seenNews.setNews(news);

    NewsDetailDto dto = new NewsDetailDto();
    dto.setId(20L);

    when(seenNewsRepository.findByUserOrderByNews_ExpirationDateDesc(user)).thenReturn(List.of(seenNews));
    when(newsMapper.toNewsDetailDto(news)).thenReturn(dto);
    when(userRepository.findUserByEmail("test@test.com")).thenReturn(user);

    List<NewsDetailDto> result = seenNewsService.getSeenNews("test@test.com");

    assertEquals(1, result.size());
    assertEquals(20L, result.getFirst().getId());
    assertNull(result.getFirst().getImage());
  }

  @Test
  void getImageByNewsId_found_shouldReturnImageDto() {
    News news = new News();
    news.setImage(new byte[]{1, 2, 3});
    news.setMimeType("image/png");

    when(newsRepository.findById(1L)).thenReturn(Optional.of(news));
    ImageDto result = seenNewsService.getImageByNewsId(1L);

    assertNotNull(result);
    assertArrayEquals(new byte[]{1, 2, 3}, result.getImage());
    assertEquals("image/png", result.getMimeType());
  }

  @Test
  void getImageByNewsId_mimeTypeNull_shouldUseDefault() {
    News news = new News();
    news.setImage(new byte[]{9, 8, 7});
    news.setMimeType(null);

    when(newsRepository.findById(2L)).thenReturn(Optional.of(news));

    ImageDto result = seenNewsService.getImageByNewsId(2L);
    assertEquals("image/jpeg", result.getMimeType());
  }
}