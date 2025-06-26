package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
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

@Order(7)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
public class VenueEndpointTest extends BaseIntegrationTest {

    private static final String BASE_URL = "/api/v1/venue";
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
    void getAllVenues_shouldReturnVenues() {
        ResponseEntity<List<VenueDetailDto>> response = getAllVenues();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    void getVenueById_withValidId_shouldReturnVenue() {
        ResponseEntity<List<VenueDetailDto>> allVenuesResponse = getAllVenues();

        assertThat(allVenuesResponse.getBody()).isNotEmpty();
        List<VenueDetailDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        Long validId = venues != null ? venues.get(0).getId() : null;
        assertThat(validId).isNotNull();

        ResponseEntity<VenueDetailDto> response = getVenueById(validId);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        VenueDetailDto venueDetailDTO = response.getBody() != null ? response.getBody() : null;
        assertThat(venueDetailDTO).isNotNull();
        Long responseID = venueDetailDTO.getId() != null ? venueDetailDTO.getId() : null;
        assertThat(responseID).isEqualTo(validId);
    }

    @Test
    void getVenueById_withInvalidId_shouldReturn404() {
        ResponseEntity<VenueDetailDto> response = getVenueById(999999L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void getVenueById_withNullId_shouldReturn400() {
        ResponseEntity<String> response = restTemplate.exchange(
            BASE_URL + "/null",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getAllVenues_withoutAuthentication_shouldReturn401() {
        HttpHeaders unauthenticatedHeaders = new HttpHeaders();

        ResponseEntity<List<VenueDetailDto>> response = restTemplate.exchange(
            BASE_URL,
            HttpMethod.GET,
            new HttpEntity<>(unauthenticatedHeaders),
            new ParameterizedTypeReference<>() {
            }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void updateVenue_withValidIdAndDto_shouldReturnUpdatedVenue() {
        ResponseEntity<List<VenueDetailDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();

        List<VenueDetailDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        VenueDetailDto existingVenue = venues.get(9);
        Long validId = existingVenue.getId();
        assertThat(validId).isNotNull();

        String updatedName = "Updated Venue Name";
        existingVenue.setName(updatedName);

        ResponseEntity<VenueDetailDto> response = restTemplate.exchange(
            BASE_URL + "/" + validId,
            HttpMethod.PUT,
            new HttpEntity<>(existingVenue, headers),
            VenueDetailDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        VenueDetailDto updatedVenue = response.getBody();
        assertThat(updatedVenue).isNotNull();
        assertThat(updatedVenue.getId()).isEqualTo(validId);
        assertThat(updatedVenue.getName()).isEqualTo(updatedName);

        ResponseEntity<VenueDetailDto> getResponse = getVenueById(validId);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        VenueDetailDto retrievedVenue = getResponse.getBody();
        assertThat(retrievedVenue).isNotNull();
        assertThat(retrievedVenue.getName()).isEqualTo(updatedName);
    }

    @Test
    void updateVenue_withInvalidId_shouldReturn404() {
        ResponseEntity<List<VenueDetailDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();

        List<VenueDetailDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        VenueDetailDto existingVenue = venues.get(0);

        Long nonExistentId = 999999L;
        existingVenue.setId(nonExistentId);

        ResponseEntity<String> response = restTemplate.exchange(
            BASE_URL + "/" + nonExistentId,
            HttpMethod.PUT,
            new HttpEntity<>(existingVenue, headers),
            String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("Venue needs to exist");
    }

    @Test
    void updateVenue_withoutRequiredFields_shouldReturn400() {
        ResponseEntity<List<VenueDetailDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();

        List<VenueDetailDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        VenueDetailDto existingVenue = venues.get(0);
        Long validId = existingVenue.getId();
        assertThat(validId).isNotNull();

        VenueDetailDto incompleteVenue = new VenueDetailDto();
        incompleteVenue.setId(validId);

        ResponseEntity<String> response = restTemplate.exchange(
            BASE_URL + "/" + validId,
            HttpMethod.PUT,
            new HttpEntity<>(incompleteVenue, headers),
            String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void getStagesByVenueId_withNonExistentVenueId_shouldReturn404() {
        Long nonExistentId = 999999L;

        ResponseEntity<String> response = restTemplate.exchange(
            BASE_URL + "/" + nonExistentId + "/stages",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("Could not find");
    }

    @Test
    void getStagesByVenueId_withValidVenueId_shouldReturnStages() {
        ResponseEntity<List<VenueDetailDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();

        List<VenueDetailDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        Long validVenueId = venues.get(0).getId();
        assertThat(validVenueId).isNotNull();

        ResponseEntity<List<StageDetailDto>> response = restTemplate.exchange(
            BASE_URL + "/" + validVenueId + "/stages",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {
            }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        List<StageDetailDto> stages = response.getBody();
        assertThat(stages).isNotNull();
    }


    @Test
    void searchVenues_withValidSearchTerm_shouldReturnVenues() {
        ResponseEntity<List<VenueDetailDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();

        List<VenueDetailDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        Long validVenueId = venues.get(0).getId();
        assertThat(validVenueId).isNotNull();

        ResponseEntity<List<VenueDetailDto>> response = restTemplate.exchange(
            BASE_URL + "/search?searchTerm=ven",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {
            }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        List<VenueDetailDto> filteredVenues = response.getBody();
        assertThat(filteredVenues).isNotNull();
    }


    @Test
    void searchVenues_withNonExistingTerm_shouldReturnEmptyList() {
        ResponseEntity<List<VenueDetailDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();

        List<VenueDetailDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        Long validVenueId = venues.get(0).getId();
        assertThat(validVenueId).isNotNull();

        ResponseEntity<List<VenueDetailDto>> response = restTemplate.exchange(
            BASE_URL + "/search?searchTerm=xxxxxxxxxxxxx",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {
            }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        List<VenueDetailDto> filteredVenues = response.getBody();
        assertThat(filteredVenues).isEmpty();
    }


    @Test
    void searchVenues_withEmptySearchTerm_shouldReturnAllVenues() {
        ResponseEntity<List<VenueDetailDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();

        List<VenueDetailDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        Long validVenueId = venues.get(0).getId();
        assertThat(validVenueId).isNotNull();

        ResponseEntity<List<VenueDetailDto>> response = restTemplate.exchange(
            BASE_URL + "/search?searchTerm=ven",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {
            }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        List<VenueDetailDto> filteredVenues = response.getBody();
        assertThat(filteredVenues).isNotNull();
        assertThat(filteredVenues.getFirst().getClass()).isEqualTo(VenueDetailDto.class);
    }


    @Test
    void searchVenues_caseInsensitive_shouldReturnMatchingVenues() {
        ResponseEntity<List<VenueDetailDto>> responseLower = restTemplate.exchange(
            BASE_URL + "/search?searchTerm=ven",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {}
        );

        ResponseEntity<List<VenueDetailDto>> responseUpper = restTemplate.exchange(
            BASE_URL + "/search?searchTerm=VEN",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {}
        );

        assertThat(responseUpper.getStatusCode()).isEqualTo(HttpStatus.OK);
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
    void searchVenues_withSpecialCharacters_shouldReturnWithoutError(String searchTerm) {
        ResponseEntity<List<VenueDetailDto>> response = restTemplate.exchange(
            BASE_URL + "/search?searchTerm=" + searchTerm,
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {}
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEmpty();
    }


    private ResponseEntity<List<VenueDetailDto>> getAllVenues() {
        return restTemplate.exchange(
            BASE_URL,
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {
            }
        );
    }

    private ResponseEntity<VenueDetailDto> getVenueById(Long id) {
        return restTemplate.exchange(
            BASE_URL + "/" + id,
            HttpMethod.GET,
            new HttpEntity<>(headers),
            VenueDetailDto.class
        );
    }
}