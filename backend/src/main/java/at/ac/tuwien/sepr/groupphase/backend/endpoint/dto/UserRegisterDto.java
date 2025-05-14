package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public class UserRegisterDto {

    private final String firstName;
    private final String lastName;
    private final String email;
    private final String verificationCode;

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
