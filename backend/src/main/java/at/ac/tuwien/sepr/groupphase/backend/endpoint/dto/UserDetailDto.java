package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class UserDetailDto {

    private String firstName;
    private String lastName;
    private String email;
    private LocalDate dateOfBirth;
    private boolean blocked;
    private boolean admin;
    @NotNull(message = "user has to have a id")
    private Long id;

}
