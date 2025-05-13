package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class UserDetailDto {

    private final String firstName;
    private final String lastName;
    private final String email;
    //@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private final LocalDate dateOfBirth;
    private final boolean blocked;
    private final boolean admin;
    @NotNull(message = "user has to have a id")
    private Long id;

    public UserDetailDto(Long id, String firstName, String lastName, String email, LocalDate dateOfBirth, boolean blocked, boolean admin) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.blocked = blocked;
        this.admin = admin;
    }

    public String getEmail() {
        return email;
    }

    public Long getId() {
        return id;
    }

    public boolean isAdmin() {
        return admin;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public boolean isBlocked() {
        return blocked;
    }
}
