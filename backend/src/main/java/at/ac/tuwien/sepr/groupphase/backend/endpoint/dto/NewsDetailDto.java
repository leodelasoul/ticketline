package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NewsDetailDto {
    private Long id;
    private String title;
    private String summary;
    private String article;
    private LocalDateTime publishDate;
    private LocalDateTime expirationDate;
    private Long eventId;
    private String image;
}
