package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.NewsEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import at.ac.tuwien.sepr.groupphase.backend.service.ISeenNewsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Order(9)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test"})
@Import({NewsEndpointTest.TestConfig.class})
@Transactional
public class NewsEndpointTest {


    private static final DateTimeFormatter PUBLISH_DATE_FMT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy'T'HH:mm:ss");
    private final byte[] testImage = new byte[] {0x01, 0x02, 0x03};
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private INewsService newsService;
    @Autowired
    private ISeenNewsService seenNewsService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private NewsEndpoint newsEndpoint;
    private User normalUser;
    private User adminUser;

    @BeforeEach
    void setUpUsers() {
        normalUser = User.builder()
            .email("jane.doe@test.com")
            .password("{noop}password")
            .admin(false)
            .firstName("Jane")
            .lastName("Doe")
            .dateOfBirth(LocalDate.of(1984, 7, 7))
            .blocked(false)
            .build();
        userRepository.save(normalUser);

        adminUser = User.builder()
            .email("alice.admin@test.com")
            .password("{noop}password1")
            .admin(true)
            .firstName("Alice")
            .lastName("Admin")
            .dateOfBirth(LocalDate.of(1984, 7, 7))
            .blocked(false)
            .build();
        userRepository.save(adminUser);
    }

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
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expirationDate = LocalDateTime.of(2025, 5, 10, 10, 10);
        NewsListDto dto1 = new NewsListDto();
        NewsListDto dto2 = new NewsListDto();
        dto1.setId(1L);
        dto2.setId(2L);
        dto1.setTitle("First");
        dto2.setTitle("Second");
        dto1.setSummary("summary-1");
        dto2.setSummary("summary-2");
        dto1.setPublishDate(now);
        dto2.setPublishDate(now);
        dto1.setExpirationDate(expirationDate);
        dto2.setExpirationDate(expirationDate);
        dto1.setImage("data:image/png;base64," + Base64.getEncoder().encodeToString(testImage));
        dto2.setImage("data:image/png;base64," + Base64.getEncoder().encodeToString(testImage));


        when(newsService.getLatestNewsListDtos(anyInt()))
            .thenReturn(List.of(dto1, dto2));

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
            .andExpect(jsonPath("$[0].publishDate").value(now.format(PUBLISH_DATE_FMT)))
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
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expirationDate = LocalDateTime.of(2025, 5, 10, 10, 10);

        NewsDetailDto dto = NewsDetailDto.builder()
            .id(1L)
            .title("DetailTitle")
            .summary("summary-1")
            .publishDate(now)
            .expirationDate(expirationDate)
            .image("data:image/png;base64," + Base64.getEncoder().encodeToString(testImage))
            .article("article-1")
            .eventId(5L)
            .build();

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
            .andExpect(jsonPath("$.eventId").value(5))
            .andExpect(jsonPath("$.expirationDate").value(expirationDate.format(PUBLISH_DATE_FMT)));

        verify(seenNewsService).markAsSeen(normalUser.getEmail(), 1L);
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


    @Test
    @DisplayName("POST /api/v1/news as ADMIN with image → 201 Created")
    @WithMockUser(roles = "ADMIN")
    void createNews_AsAdminWithImage_ShouldReturn201() throws Exception {
        NewsCreateDto dto = new NewsCreateDto("Test Title", "Test Summary", "Test Article",
            LocalDateTime.now(), LocalDateTime.now().plusDays(10), null, null);

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        MockMultipartFile newsJson = new MockMultipartFile(
            "news", "", "application/json",
            mapper.writeValueAsBytes(dto)
        );

        MockMultipartFile picture = new MockMultipartFile(
            "picture", "image.png", "image/png", new byte[] {1, 2, 3}
        );

        NewsCreateDto savedNews = new NewsCreateDto();
        savedNews.setTitle("Test Title");

        when(newsService.create(Mockito.any(), Mockito.any())).thenReturn(savedNews);

        mockMvc.perform(
                multipart("/api/v1/news")
                    .file(newsJson)
                    .file(picture)
                    .contentType(MediaType.MULTIPART_FORM_DATA))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Test Title"));
    }


    @Test
    @DisplayName("POST /api/v1/news as ADMIN with invalid DTO → 400 Bad Request")
    @WithMockUser(roles = "ADMIN")
    void createNews_InvalidData_ShouldReturn400() throws Exception {
        NewsCreateDto invalidDto = new NewsCreateDto("", "", "", null, LocalDateTime.now().plusDays(10), null, null);

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        MockMultipartFile newsJson = new MockMultipartFile(
            "news", "", "application/json",
            mapper.writeValueAsBytes(invalidDto)
        );

        mockMvc.perform(
                multipart("/api/v1/news")
                    .file(newsJson)
                    .contentType(MediaType.MULTIPART_FORM_DATA))
            .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /api/v1/news as USER → 403 Forbidden")
    @WithMockUser(roles = "USER")
    void createNews_AsUser_ShouldReturn403() throws Exception {
        NewsCreateDto dto = new NewsCreateDto(
            "Test Title",
            "Test Summary",
            "Test Article",
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(10),
            null,
            null
        );

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        MockMultipartFile newsJson = new MockMultipartFile(
            "news", "", "application/json",
            mapper.writeValueAsBytes(dto)
        );

        mockMvc.perform(
            multipart("/api/v1/news")
                .file(newsJson)
                .contentType(MediaType.MULTIPART_FORM_DATA)
        ).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteNews_AsAdmin_ShouldReturn204AndInvokeService() throws Exception {
        doNothing().when(newsService).deleteNews(1L);
        mockMvc.perform(delete("/api/v1/news/1"))
            .andExpect(status().isNoContent());
        verify(newsService).deleteNews(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteNews_AsUser_ShouldReturn403() throws Exception {
        mockMvc.perform(delete("/api/v1/news/1"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteNews_NotFound_ShouldReturn404() throws Exception {
        doThrow(new NotFoundException("News not found")).when(newsService).deleteNews(2L);
        mockMvc.perform(delete("/api/v1/news/2"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void searchNews_AsUser_ShouldReturn403() throws Exception {
        mockMvc.perform(get("/api/v1/news/search"))
            .andExpect(status().isForbidden());
    }

    @Test
    void searchNews_Unauthenticated_ShouldReturn403() throws Exception {
        mockMvc.perform(get("/api/v1/news/search"))
            .andExpect(status().isForbidden());
    }

  @Test
  @DisplayName("GET /api/v1/news/seen as USER → 200 OK with list")
  @WithMockUser(roles = "USER", username = "jane.doe@test.com")
  void getSeenNews_AsUser_ShouldReturn200AndList() throws Exception {
    NewsDetailDto dto = new NewsDetailDto();
    dto.setId(1L);
    dto.setTitle("Seen News");
    dto.setSummary("Seen summary");

    when(seenNewsService.getSeenNews("jane.doe@test.com")).thenReturn(List.of(dto));

    mockMvc.perform(get("/api/v1/news/seen"))
      .andExpect(status().isOk())
      .andExpect(content().contentType(MediaType.APPLICATION_JSON))
      .andExpect(jsonPath("$[0].id").value(1))
      .andExpect(jsonPath("$[0].title").value("Seen News"));
  }

  @Test
  @DisplayName("GET /api/v1/news/seen as ADMIN → 200 OK with list")
  @WithMockUser(roles = "ADMIN", username = "alice.admin@test.com")
  void getSeenNews_AsAdmin_ShouldReturn200AndList() throws Exception {
    when(seenNewsService.getSeenNews("alice.admin@test.com")).thenReturn(List.of());

    mockMvc.perform(get("/api/v1/news/seen"))
      .andExpect(status().isOk())
      .andExpect(content().json("[]"));
  }

  @Test
  @DisplayName("GET /api/v1/news/seen unauthenticated → 403 Forbidden")
  void getSeenNews_Unauthenticated_ShouldReturn403() throws Exception {
    mockMvc.perform(get("/api/v1/news/seen"))
      .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("GET /api/v1/news/image/1 as USER → 200 OK with image content")
  @WithMockUser(roles = "USER")
  void getSeenNewsImage_AsUser_ShouldReturn200WithImage() throws Exception {
    ImageDto imageDto = new ImageDto(testImage, "image/png");

    when(seenNewsService.getImageByNewsId(1L)).thenReturn(imageDto);

    mockMvc.perform(get("/api/v1/news/image/1"))
      .andExpect(status().isOk())
      .andExpect(content().contentType("image/png"))
      .andExpect(content().bytes(testImage));
  }

  @Test
  @DisplayName("GET /api/v1/news/image/99 with null image → 404 Not Found")
  @WithMockUser(roles = "USER")
  void getSeenNewsImage_EmptyImage_ShouldReturn404() throws Exception {
    when(seenNewsService.getImageByNewsId(99L)).thenReturn(new ImageDto(null, "image/png"));

    mockMvc.perform(get("/api/v1/news/image/99"))
      .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("GET /api/v1/news/image/{id} unauthenticated → 403 Forbidden")
  void getSeenNewsImage_Unauthenticated_ShouldReturn403() throws Exception {
    mockMvc.perform(get("/api/v1/news/image/1"))
      .andExpect(status().isForbidden());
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
