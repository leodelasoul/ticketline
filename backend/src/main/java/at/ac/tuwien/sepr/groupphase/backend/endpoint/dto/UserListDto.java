package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class UserListDto {

    @NotNull(message = "user has to have a id")
    private long id;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private final boolean blocked;
    private final boolean admin;
}
