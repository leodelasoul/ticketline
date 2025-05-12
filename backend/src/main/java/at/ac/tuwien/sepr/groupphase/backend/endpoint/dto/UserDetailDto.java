package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class UserDetailDto {

    @NotNull(message = "user has to have a id")
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate dateOfBirth;
    private boolean blocked;
    private boolean admin;

    public UserDetailDto(Long id, String firstName, String lastName, String email,
                         LocalDate dateOfBirth, boolean blocked, boolean admin ) {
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
