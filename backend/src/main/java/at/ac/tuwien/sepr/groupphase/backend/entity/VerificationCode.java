package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

/**
 * Represents VerificationCode entity in persistent data store.
 */
@Entity
public class VerificationCode {
    @Id
    @UuidGenerator(style = UuidGenerator.Style.TIME)
    private UUID uuid;
    @Column(nullable = false)
    private String userData;

    // Required no-arg constructor
    public VerificationCode() {
    }

    // Convenience constructor
    public VerificationCode(String verificationCode) {
        this.userData = verificationCode;
    }

    // Accessors
    public UUID getUuid() {
        return uuid;
    }

    public String getUserData() {
        return userData;
    }

    public void setUserData(String verificationCode) {
        this.userData = verificationCode;
    }
}

