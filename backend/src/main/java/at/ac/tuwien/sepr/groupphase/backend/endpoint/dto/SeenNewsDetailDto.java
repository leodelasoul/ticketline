package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SeenNewsDetailDto {
    private Long id;
    private String title;
    private String summary;
    private String article;
    private LocalDateTime publishDate;
    private LocalDateTime expirationDate;
    private Long eventId;
    private String imageUrl;
}
