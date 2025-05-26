package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.UserStatusSearchParameter;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class UserSearchDto {

    @Size(max = 40, message = "Full name search can't exceed " + 30 + " characters")
    String fullName;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate dateOfBirthAfter;
    @Size(max = 30, message = "Email search can't exceed " + 30 + " characters")
    String email;
    UserStatusSearchParameter admin;
    UserStatusSearchParameter blocked;


    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getDateOfBirthAfter() {
        return dateOfBirthAfter;
    }

    public void setDateOfBirthAfter(LocalDate dateOfBirthAfter) {
        this.dateOfBirthAfter = dateOfBirthAfter;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserStatusSearchParameter getAdmin() {
        return admin;
    }

    public void setAdmin(UserStatusSearchParameter admin) {
        this.admin = admin;
    }

    public UserStatusSearchParameter getBlocked() {
        return blocked;
    }

    public void setBlocked(UserStatusSearchParameter blocked) {
        this.blocked = blocked;
    }

}
