package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class UserRegisterResponseDto {

    private final String firstName;
    private final String lastName;
    private final String email;
    private final String verificationCode;
}
