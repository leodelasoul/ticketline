package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public class UserRegisterDto {

    private String firstName;
    private String lastName;
    private String email;
    private String verificationCode;

    public UserRegisterDto(String firstName, String lastName, String email, String verificationCode) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.verificationCode = verificationCode;
    }
    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getVerificationCode() {
        return verificationCode;
    }
}
