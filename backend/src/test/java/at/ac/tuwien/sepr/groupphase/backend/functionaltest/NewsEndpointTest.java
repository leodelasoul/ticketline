package at.ac.tuwien.sepr.groupphase.backend.functionaltest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.NewsEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import at.ac.tuwien.sepr.groupphase.backend.service.ISeenNewsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "generateData"})
@Import(NewsEndpointTest.TestConfig.class)
@Transactional
public class NewsEndpointTest {


    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private INewsService newsService;

    @Autowired
    private ISeenNewsService seenNewsService;

    @Autowired
    private UserRepository userRepository;

    private User normalUser;
    private User adminUser;

    private static final DateTimeFormatter PUBLISH_DATE_FMT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @BeforeEach
    void setUpUsers() {
        normalUser = User.UserBuilder.anUser()
            .withEmail("jane.doe@test.com")
            .withPassword("{noop}password")
            .withAdmin(false)
            .withFirstName("Jane")
            .withLastName("Doe")
            .withDateOfBirth(LocalDate.of(1984,7,7))
            .withBlocked(false)
            .build();
        userRepository.save(normalUser);

        adminUser = User.UserBuilder.anUser()
            .withEmail("alice.admin@test.com")
            .withPassword("{noop}password1")
            .withAdmin(true)
            .withFirstName("Alice")
            .withLastName("Admin")
            .withDateOfBirth(LocalDate.of(1984,7,7))
            .withBlocked(false)
            .build();
        userRepository.save(adminUser);
    }

    private byte[] testImage = new byte[] { 0x01, 0x02, 0x03 };

    @Test
    @DisplayName("GET /api/v1/news without auth → 403 Forbidden")
    void getNews_Unauthenticated_ShouldReturn403() throws Exception {
        mockMvc.perform(get("/api/v1/news")
                .param("userId", normalUser.getId().toString()))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/v1/news as USER → 200 + correct JSON structure")
    void getNews_AsUser_ShouldReturn200AndList() throws Exception {
        LocalDate now = LocalDate.of(2025, 5, 10);

        when(newsService.getLatestNewsListDtos(anyInt()))
            .thenReturn(List.of(
                new NewsListDto(
                    1L,
                    "First",
                    "summary-1",
                    now.minusDays(1),
                    "data:image/png;base64," + Base64.getEncoder().encodeToString(testImage)
                ),
                new NewsListDto(
                    2L,
                    "Second",
                    "summary-2",
                    now,
                    "data:image/png;base64," + Base64.getEncoder().encodeToString(testImage)
                )
            ));

        mockMvc.perform(get("/api/v1/news")
                .with(SecurityMockMvcRequestPostProcessors.user(normalUser.getEmail())
                    .roles("USER"))
                .param("userId", normalUser.getId().toString())
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].title").value("First"))
            .andExpect(jsonPath("$[0].summary").value("summary-1"))
            .andExpect(jsonPath("$[0].publishDate").value(now.minusDays(1).format(PUBLISH_DATE_FMT)))
            .andExpect(jsonPath("$[0].image")
                .value("data:image/png;base64," + Base64.getEncoder().encodeToString(testImage)))
            .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    @DisplayName("GET /api/v1/news as ADMIN → 200 OK")
    void getNews_AsAdmin_ShouldReturn200() throws Exception {
        when(newsService.getLatestNewsListDtos(anyInt())).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/news")
                .with(SecurityMockMvcRequestPostProcessors.user(adminUser.getEmail())
                    .roles("ADMIN"))
                .param("userId", adminUser.getId().toString()))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("GET /api/v1/news → empty list when no items")
    void getNews_EmptyServiceResponse_ShouldReturnEmptyArray() throws Exception {
        when(newsService.getLatestNewsListDtos(anyInt())).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/news")
                .with(SecurityMockMvcRequestPostProcessors.user(normalUser.getEmail())
                    .roles("USER"))
            .param("userId", normalUser.getId().toString()))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("GET /api/v1/news/{id} without auth → 403 Forbidden")
    void getNewsDetail_Unauthenticated_ShouldReturn403() throws Exception {
        mockMvc.perform(get("/api/v1/news/1")
                .param("userId", "1"))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/v1/news/{id} as USER → 200 + correct JSON structure")
    void getNewsDetail_AsUser_ShouldReturn200AndDetail() throws Exception {
        LocalDate now = LocalDate.of(2025, 5, 10);

        NewsDetailDto dto = new NewsDetailDto(
            1L,
            "DetailTitle",
            "summary-1",
            now,
            "data:image/png;base64," + Base64.getEncoder().encodeToString(testImage),
            "article-1",
            5L
        );
        when(newsService.getNewsDetailDtoById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/news/1")
                .with(SecurityMockMvcRequestPostProcessors.user(normalUser.getEmail())
                    .roles("USER"))
                .param("userId", normalUser.getId().toString())
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("DetailTitle"))
            .andExpect(jsonPath("$.summary").value("summary-1"))
            .andExpect(jsonPath("$.publishDate").value(now.format(PUBLISH_DATE_FMT)))
            .andExpect(jsonPath("$.image")
                .value("data:image/png;base64," + Base64.getEncoder().encodeToString(testImage)))
            .andExpect(jsonPath("$.article").value("article-1"))
            .andExpect(jsonPath("$.eventId").value(5));

        verify(seenNewsService).markAsSeen(normalUser.getId(), 1L);
    }

    @Test
    @DisplayName("GET /api/v1/news/{id} not found → 404 Not Found")
    void getNewsDetail_NotFound_ShouldReturn404() throws Exception {
        when(newsService.getNewsDetailDtoById(999L))
            .thenThrow(new NotFoundException("News with id 999 not found"));

        mockMvc.perform(get("/api/v1/news/999")
                .with(SecurityMockMvcRequestPostProcessors.user(normalUser.getEmail())
                    .roles("USER"))
                .param("userId", normalUser.getId().toString()))
            .andExpect(status().isNotFound());
    }

    static class TestConfig {
        @Bean
        @Primary
        public INewsService mockNewsService() {
            return Mockito.mock(INewsService.class);
        }

        @Bean
        @Primary
        public ISeenNewsService mockSeenNewsService() {
            return Mockito.mock(ISeenNewsService.class);
        }
    }
}
