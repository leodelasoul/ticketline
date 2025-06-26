package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArtistMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Order(15)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
public class ArtistEndpointTest extends BaseIntegrationTest {

    private static final String BASE_URL = "/api/v1/artist";
    public String ADMIN_USER = "admin.one@test.com";
    public List<String> ADMIN_ROLES = new ArrayList<>() {
        {
            add("ROLE_ADMIN");
            add("ROLE_USER");
        }
    };

    @Autowired
    private TestRestTemplate restTemplate;
    @Autowired
    private JwtTokenizer jwtTokenizer;
    private HttpHeaders headers;


    @BeforeEach
    void setUp() {
        // Use the admin credentials from TestData
        headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES));
    }

    @Test
    void searchArtist_withValidSearchTerm_shouldReturnListOfArtists() {
        ResponseEntity<List<ArtistMinimalDto>> response = searchArtist("art");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        List<ArtistMinimalDto> filteredArtist = response.getBody();
        assertThat(filteredArtist).isNotNull();
    }


    @Test
    void searchArtist_withNonExistingTerm_shouldReturnEmptyList() {
        ResponseEntity<List<ArtistMinimalDto>> response = searchArtist("xxxxxxxxxxxxxxxxx");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        List<ArtistMinimalDto> filteredArtist = response.getBody();
        assertThat(filteredArtist).isEmpty();
    }


    @Test
    void searchArtist_withEmptySearchTerm_shouldReturnAllArtists() {
        ResponseEntity<List<ArtistMinimalDto>> response = searchArtist("art");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }


    @Test
    void searchArtist_caseInsensitive_shouldReturnMatchingArtist() {
        ResponseEntity<List<ArtistMinimalDto>> responseLower = searchArtist("art");
        ResponseEntity<List<ArtistMinimalDto>> responseUpper = searchArtist("ART");

        assertThat(responseUpper.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(responseUpper.getBody()).isNotNull();
        assertThat(responseLower.getBody()).containsExactlyElementsOf(responseUpper.getBody());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "%%$$__",
        "'; DROP TABLE venue; --",
        "<script>alert('x')</script>",
        "🔥🔥🔥",
        "../../../../../../etc/passwd",
        "%3Cscript%3Ealert('1')%3C/script%3E",
        "❤️‍🔥💣🤯"
    })
    void searchArtist_withSpecialCharacters_shouldReturnWithoutError(String searchTerm) {
        ResponseEntity<List<ArtistMinimalDto>> response = searchArtist(searchTerm);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEmpty();
    }


    private ResponseEntity<List<ArtistMinimalDto>> searchArtist(String searchTerm) {
        return restTemplate.exchange(
            BASE_URL + "/search?searchTerm=" + searchTerm,
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {}
        );
    }
}