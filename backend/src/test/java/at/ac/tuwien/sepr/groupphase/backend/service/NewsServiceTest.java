package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.NewsService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.*;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "generateData"})
@Transactional
class NewsServiceTest {
    @Mock private NewsRepository newsRepository;
    @Mock private NewsMapper newsMapper;
    @Mock private SeenNewsRepository seenNewsRepository;
    @InjectMocks private NewsService newsService;

    @Test
    void getLatestNewsListDtos_shouldReturnMappedList() {
        News news1 = new News(); news1.setId(1L);
        News news2 = new News(); news2.setId(2L);
        List<News> newsList = List.of(news1, news2);
        when(newsRepository
            .findByExpirationDateGreaterThanOrderByExpirationDateAscPublishDateDesc(
                any(LocalDateTime.class), any(Pageable.class)
            )).thenReturn(newsList);
        NewsListDto dto1 = new NewsListDto(); NewsListDto dto2 = new NewsListDto();
        when(newsMapper.toNewsListDto(news1)).thenReturn(dto1);
        when(newsMapper.toNewsListDto(news2)).thenReturn(dto2);

        List<NewsListDto> result = newsService.getLatestNewsListDtos(2);
        assertEquals(List.of(dto1, dto2), result);
    }

    @Test
    void getNewsDetailDtoById_notFound_shouldThrow() {
        when(newsRepository.findNewsById(5L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> newsService.getNewsDetailDtoById(5L));
    }

    @Test
    void getNewsDetailDtoById_found_shouldReturnMapped() {
        News news = new News(); news.setId(1L);
        when(newsRepository.findNewsById(1L)).thenReturn(news);
        NewsDetailDto dto = new NewsDetailDto(); when(newsMapper.toNewsDetailDto(news)).thenReturn(dto);
        assertEquals(dto, newsService.getNewsDetailDtoById(1L));
    }

    @Test
    void getImageById_notFoundOrNoImage_shouldThrow() {
        when(newsRepository.findNewsById(1L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> newsService.getImageById(1L));
        News news = new News(); news.setImage(null);
        when(newsRepository.findNewsById(2L)).thenReturn(news);
        assertThrows(NotFoundException.class, () -> newsService.getImageById(2L));
    }

    @Test
    void getImageById_found_shouldReturnImage() {
        News news = new News(); byte[] img = new byte[]{1,2}; news.setImage(img);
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
        verify(seenNewsRepository).deleteAllByNews(news);
        verify(newsRepository).delete(news);
    }

    @Test
    void searchNews_valid_shouldReturnMappedPage() {
        NewsSearchDto sp = new NewsSearchDto(); sp.setSearchTerm("foo");
        Pageable pageable = PageRequest.of(0, 10);
        Page<News> page = new PageImpl<>(List.of());
        when(newsRepository.searchNewsPage(anyString(), any(), any(), eq(pageable))).thenReturn(page);
        when(newsMapper.toNewsListDto(any())).thenReturn(new NewsListDto());
        Page<NewsListDto> result = newsService.searchNews(sp, pageable);
        assertNotNull(result);
        verify(newsRepository).searchNewsPage(anyString(), any(), any(), eq(pageable));
    }
}