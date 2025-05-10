package at.ac.tuwien.sepr.groupphase.backend.functionaltest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.NewsEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(NewsEndpointTest.TestConfig.class)
public class NewsEndpointTest {


    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private INewsService newsService;

    @Autowired
    private ObjectMapper objectMapper;

    private byte[] testImage = new byte[] { 0x01, 0x02, 0x03 };

    private News makeNews(Long id, String title, LocalDateTime when) {
        News n = new News();
        n.setId(id);
        n.setTitle(title);
        n.setSummary("summary-" + id);
        n.setArticle("article-" + id);
        n.setPublishDate(when);
        n.setImage(testImage);
        return n;
    }

    @Test
    @DisplayName("GET /api/v1/news without auth → 403 Forbidden")
    void getNews_Unauthenticated_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/v1/news"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice", roles = { "USER" })
    @DisplayName("GET /api/v1/news as USER → 200 + correct JSON structure")
    void getNews_AsUser_ShouldReturn200AndList() throws Exception {
        // prepare two news items
        LocalDateTime now = LocalDateTime.of(2025, 5, 10, 12, 0);
        News n1 = makeNews(1L, "First", now.minusHours(1));
        News n2 = makeNews(2L, "Second", now);

        when(newsService.getLatestNews(anyInt()))
            .thenReturn(List.of(n1, n2));

        mockMvc.perform(get("/api/v1/news")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].title").value("First"))
            .andExpect(jsonPath("$[0].summary").value("summary-1"))
            .andExpect(jsonPath("$[0].publishDate").value(now.minusHours(1).format(DateTimeFormatter.ISO_DATE_TIME)))
            .andExpect(jsonPath("$[0].image")
                .value("data:image/png;base64," + Base64.getEncoder().encodeToString(testImage)))
            .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    @WithMockUser(username = "bob", roles = { "ADMIN" })
    @DisplayName("GET /api/v1/news as ADMIN → 200 OK")
    void getNews_AsAdmin_ShouldReturn200() throws Exception {
        when(newsService.getLatestNews(anyInt())).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/news"))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    @Test
    @WithMockUser(roles = { "USER" })
    @DisplayName("GET /api/v1/news → empty list when no items")
    void getNews_EmptyServiceResponse_ShouldReturnEmptyArray() throws Exception {
        when(newsService.getLatestNews(anyInt())).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/news"))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    static class TestConfig {
        @Bean
        @Primary
        public INewsService mockNewsService() {
            return Mockito.mock(INewsService.class);
        }
    }
}
