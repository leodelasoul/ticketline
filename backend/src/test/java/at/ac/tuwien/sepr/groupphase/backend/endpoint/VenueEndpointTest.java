package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDto;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class VenueEndpointTest implements TestData {

    private static final String BASE_URL = "/api/v1/venue";
    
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
        ResponseEntity<List<VenueDto>> response = getAllVenues();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    void getVenueById_withValidId_shouldReturnVenue() {
        ResponseEntity<List<VenueDto>> allVenuesResponse = getAllVenues();
        
        assertThat(allVenuesResponse.getBody()).isNotEmpty();
        List<VenueDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        Long validId = venues != null ? venues.get(0).getId() : null;
        assertThat(validId).isNotNull();

        ResponseEntity<VenueDto> response = getVenueById(validId);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        VenueDto venueDTO = response.getBody() != null ? response.getBody() : null;
        assertThat(venueDTO).isNotNull();
        Long responseID = venueDTO.getId() != null ? venueDTO.getId() : null;
        assertThat(responseID).isEqualTo(validId);
    }

    @Test
    void getVenueById_withInvalidId_shouldReturn404() {
        ResponseEntity<VenueDto> response = getVenueById(999999L);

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
        
        ResponseEntity<List<VenueDto>> response = restTemplate.exchange(
            BASE_URL,
            HttpMethod.GET,
            new HttpEntity<>(unauthenticatedHeaders),
            new ParameterizedTypeReference<>() {}
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }
    
    @Test
    void updateVenue_withValidIdAndDto_shouldReturnUpdatedVenue() {
        ResponseEntity<List<VenueDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();
        
        List<VenueDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        VenueDto existingVenue = venues.get(9);
        Long validId = existingVenue.getId();
        assertThat(validId).isNotNull();
        
        String updatedName = "Updated Venue Name";
        existingVenue.setName(updatedName);
        
        ResponseEntity<VenueDto> response = restTemplate.exchange(
            BASE_URL + "/" + validId,
            HttpMethod.PUT,
            new HttpEntity<>(existingVenue, headers),
            VenueDto.class
        );
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        VenueDto updatedVenue = response.getBody();
        assertThat(updatedVenue).isNotNull();
        assertThat(updatedVenue.getId()).isEqualTo(validId);
        assertThat(updatedVenue.getName()).isEqualTo(updatedName);
        
        ResponseEntity<VenueDto> getResponse = getVenueById(validId);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        VenueDto retrievedVenue = getResponse.getBody();
        assertThat(retrievedVenue).isNotNull();
        assertThat(retrievedVenue.getName()).isEqualTo(updatedName);
    }
    
    @Test
    void updateVenue_withInvalidId_shouldReturn404() {
        ResponseEntity<List<VenueDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();
        
        List<VenueDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        VenueDto existingVenue = venues.get(0);
        
        Long nonExistentId = 999999L;
        existingVenue.setId(nonExistentId);
        
        ResponseEntity<String> response = restTemplate.exchange(
            BASE_URL + "/" + nonExistentId,
            HttpMethod.PUT,
            new HttpEntity<>(existingVenue, headers),
            String.class
        );
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("Could not find");
    }
    
    @Test
    void updateVenue_withoutRequiredFields_shouldReturn400() {
        ResponseEntity<List<VenueDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();
        
        List<VenueDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        VenueDto existingVenue = venues.get(0);
        Long validId = existingVenue.getId();
        assertThat(validId).isNotNull();
        
        VenueDto incompleteVenue = new VenueDto();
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
        ResponseEntity<List<VenueDto>> allVenuesResponse = getAllVenues();
        assertThat(allVenuesResponse.getBody()).isNotEmpty();
        
        List<VenueDto> venues = allVenuesResponse.getBody();
        assertThat(venues).isNotNull();
        Long validVenueId = venues.get(0).getId();
        assertThat(validVenueId).isNotNull();
        
        ResponseEntity<List<StageDto>> response = restTemplate.exchange(
            BASE_URL + "/" + validVenueId + "/stages",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {}
        );
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        List<StageDto> stages = response.getBody();
        assertThat(stages).isNotNull();
    }
    
    private ResponseEntity<List<VenueDto>> getAllVenues() {
        return restTemplate.exchange(
            BASE_URL,
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<>() {}
        );
    }
    
    private ResponseEntity<VenueDto> getVenueById(Long id) {
        return restTemplate.exchange(
            BASE_URL + "/" + id,
            HttpMethod.GET,
            new HttpEntity<>(headers),
            VenueDto.class
        );
    }
}