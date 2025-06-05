package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

/**
 * Represents VerificationCode entity in persistent data store.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class VerificationCode {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.TIME)
    private UUID uuid;

    @Column(nullable = false)
    private String userData;

    // Convenience constructor
    public VerificationCode(String verificationCode) {
        this.userData = verificationCode;
    }

    @Override
    public String toString() {
        return "VerificationCode{"
            + "uuid=" + uuid
            + '}';
    }
}

