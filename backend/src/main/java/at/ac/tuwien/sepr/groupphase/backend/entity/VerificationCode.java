package at.ac.tuwien.sepr.groupphase.backend.entity;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EMAIL_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDate;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

/**
 * Represents VerificationCode entity in persistent data store.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class VerificationCode {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.TIME)
    private UUID uuid;

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String firstName;

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String lastName;

    @Column(unique = true, nullable = false, length = MAX_EMAIL_LENGTH)
    private String email;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false)
    private Boolean admin;

    @Column(nullable = false)
    private Boolean blocked;

    @Column(nullable = false)
    private String password;

    public VerificationCode(String firstName, String lastName, String email, LocalDate dateOfBirth, Boolean admin, String password, boolean blocked) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.admin = admin;
        this.password = password;
        this.blocked = blocked;
    }

    @Override
    public String toString() {
        return "VerificationCode{"
            + "uuid=" + uuid
            + '}';
    }
}

