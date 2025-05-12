package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
public class VerificationCode {
    @Id
    @UuidGenerator(style = UuidGenerator.Style.TIME)
    private UUID uuid;
    @Column(nullable = false)
    private String verificationCode;

    // Required no-arg constructor
    public VerificationCode() {}

    // Convenience constructor
    public VerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }

    // Accessors
    public UUID getUuid() {
        return uuid;
    }

    public String getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }
}

