package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public class UserRegisterDto {

    @NotNull
    private String firstName;
    @NotNull
    private String lastName;
    @NotNull
    @Valid()
    private String email;
    @NotNull
    private String verificationCode;

    public UserRegisterDto(String firstName, String lastName, String email, String verificationCode) {
    }
}
