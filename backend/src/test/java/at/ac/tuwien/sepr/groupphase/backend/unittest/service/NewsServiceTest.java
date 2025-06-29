package at.ac.tuwien.sepr.groupphase.backend.unittest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.NewsService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.SeenNewsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test"})
@Transactional
class NewsServiceTest {
    @Mock
    private NewsRepository newsRepository;
    @Mock
    private NewsMapper newsMapper;
    @Mock
    private SeenNewsRepository seenNewsRepository;
    @InjectMocks
    private NewsService newsService;
    @Mock
    private SeenNewsService seenNewsService;
    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        User normalUser = User.builder()
            .email("jane.doe@test.com")
            .password("{noop}password")
            .admin(false)
            .firstName("Jane")
            .lastName("Doe")
            .dateOfBirth(LocalDate.of(1984, 7, 7))
            .blocked(false)
            .build();
        userRepository.save(normalUser);

        when(seenNewsService.getSeenNewsIds(anyString()))
            .thenReturn(Collections.emptySet());
    }

    @Test
    void getLatestNewsListDtos_shouldReturnMappedList() {
        News news1 = new News();
        news1.setId(1L);
        News news2 = new News();
        news2.setId(2L);
        List<News> newsList = List.of(news1, news2);
        when(newsRepository
            .findByExpirationDateGreaterThanOrderByExpirationDateAscPublishDateDesc(
                any(LocalDateTime.class), any(Pageable.class)
            )).thenReturn(newsList);
        NewsListDto dto1 = new NewsListDto();
        NewsListDto dto2 = new NewsListDto();
        when(newsMapper.toNewsListDto(news1)).thenReturn(dto1);
        when(newsMapper.toNewsListDto(news2)).thenReturn(dto2);

        List<NewsListDto> result = newsService.getLatestNewsListDtos("jane.doe@test.com", 2);
        assertEquals(List.of(dto1, dto2), result);
    }

    @Test
    void getNewsDetailDtoById_notFound_shouldThrow() {
        when(newsRepository.findNewsById(5L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> newsService.getNewsDetailDtoById(5L));
    }

    @Test
    void getNewsDetailDtoById_found_shouldReturnMapped() {
        News news = new News();
        news.setId(1L);
        when(newsRepository.findNewsById(1L)).thenReturn(news);
        NewsDetailDto dto = new NewsDetailDto();
        when(newsMapper.toNewsDetailDto(news)).thenReturn(dto);
        assertEquals(dto, newsService.getNewsDetailDtoById(1L));
    }

    @Test
    void getImageById_notFoundOrNoImage_shouldThrow() {
        when(newsRepository.findNewsById(1L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> newsService.getImageById(1L));
        News news = new News();
        news.setImage(null);
        when(newsRepository.findNewsById(2L)).thenReturn(news);
        assertThrows(NotFoundException.class, () -> newsService.getImageById(2L));
    }

    @Test
    void getImageById_found_shouldReturnImage() {
        News news = new News();
        byte[] img = new byte[] {1, 2};
        news.setImage(img);
        when(newsRepository.findNewsById(3L)).thenReturn(news);
        assertArrayEquals(img, newsService.getImageById(3L));
    }

    @Test
    void deleteNews_notFound_shouldThrow() {
        when(newsRepository.findNewsById(1L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> newsService.deleteNews(1L));
    }

    @Test
    void deleteNews_found_shouldDelete() {
        News news = new News();
        when(newsRepository.findNewsById(1L)).thenReturn(news);
        doNothing().when(seenNewsRepository).deleteAllByNews(news);
        newsService.deleteNews(1L);
        verify(newsRepository).delete(news);
    }

    @Test
    void searchNews_valid_shouldReturnMappedPage() {
        NewsSearchDto sp = new NewsSearchDto();
        sp.setSearchTerm("foo");
        Pageable pageable = PageRequest.of(0, 10);
        Page<News> page = new PageImpl<>(List.of());
        when(newsRepository.searchNewsPage(anyString(), any(), any(), eq(pageable))).thenReturn(page);
        when(newsMapper.toNewsListDto(any())).thenReturn(new NewsListDto());
        Page<NewsListDto> result = newsService.searchNews(sp, pageable);
        assertNotNull(result);
        verify(newsRepository).searchNewsPage(anyString(), any(), any(), eq(pageable));
    }

    @Test
    void create_withoutEventAndImage_shouldSaveNews() {
        NewsCreateDto input = new NewsCreateDto();
        input.setTitle("Title");
        input.setArticle("Article");
        input.setSummary("Summary");
        input.setPublishDate(LocalDateTime.now());
        input.setExpirationDate(LocalDateTime.now().plusDays(10));

        News savedNews = new News();
        when(newsRepository.save(any())).thenReturn(savedNews);
        when(newsMapper.toNewsCreateDto(any())).thenReturn(input);

        NewsCreateDto result = newsService.create(input, null);
        assertEquals(input, result);
        verify(newsRepository).save(any());
    }

    @Test
    void create_withImage_shouldStoreImage() {
        NewsCreateDto input = new NewsCreateDto();
        input.setTitle("Title");

        byte[] imageBytes = {1, 2, 3};
        MockMultipartFile image = new MockMultipartFile("image", "image.jpg", "image/jpeg", imageBytes);

        when(newsRepository.save(any())).thenAnswer(invocation -> {
            News news = invocation.getArgument(0);
            assertArrayEquals(imageBytes, news.getImage());
            return news;
        });
        when(newsMapper.toNewsCreateDto(any())).thenReturn(input);
        when(newsMapper.toNewsEntity(any())).thenReturn(new News());

        NewsCreateDto result = newsService.create(input, image);
        assertEquals(input, result);
        verify(newsRepository).save(any());
    }
}
