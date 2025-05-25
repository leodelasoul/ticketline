package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class UserListDto {

    @NotNull(message = "user has to have a id")
    private long id;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private final boolean blocked;
    private final boolean admin;


    public UserListDto(long id, String fullName, String email, LocalDate dateOfBirth, boolean blocked, boolean admin) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.blocked = blocked;
        this.admin = admin;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public boolean isAdmin() {
        return admin;
    }
}
