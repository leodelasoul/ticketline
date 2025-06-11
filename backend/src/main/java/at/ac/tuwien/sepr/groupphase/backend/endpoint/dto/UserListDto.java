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
public class UserListDto {

    private final boolean blocked;
    private final boolean admin;
    @NotNull(message = "user has to have a id")
    private long id;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
}
