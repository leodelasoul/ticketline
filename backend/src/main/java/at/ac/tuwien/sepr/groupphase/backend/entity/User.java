package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "users")
public class User {
    //String parameters
    //TODO: set string length
    private static final int MAXNAMELENGHT = 100;
    private static final int MAXMAILLENGHT = 100;
    private static final int MAXPASSWORDLENGHT = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = MAXMAILLENGHT)
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email should be valid")
    @Size(max = MAXMAILLENGHT, message = "Email cannot exceed " + MAXMAILLENGHT + " characters")
    private String email;

    @Column(nullable = false, length = MAXPASSWORDLENGHT)
    @NotBlank(message = "Password cannot be blank")
    @Size(min = 8, max = MAXPASSWORDLENGHT, message = "Password must be at least 8 characters long and less than " + MAXPASSWORDLENGHT + " characters")
    private String password;

    @Column(nullable = false)
    @NotNull(message = "Admin status must be specified")
    private Boolean admin;

    @Column(nullable = false, length = MAXNAMELENGHT)
    @NotBlank(message = "First name cannot be blank")
    @Size(max = MAXNAMELENGHT, message = "First name cannot exceed " + MAXNAMELENGHT + " characters")
    private String firstName;

    @Column(nullable = false, length = MAXNAMELENGHT)
    @NotBlank(message = "Last name cannot be blank")
    @Size(max = MAXNAMELENGHT, message = "Last name cannot exceed " + MAXNAMELENGHT + " characters")
    private String lastName;

    @Column(nullable = false)
    @NotNull(message = "Date of birth cannot be null")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Column(nullable = false)
    @NotNull(message = "Blocked status must be specified")
    private Boolean blocked;

    //Setters and getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Boolean isAdmin() {
        return admin;
    }

    public void setAdmin(Boolean admin) {
        this.admin = admin;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(Boolean blocked) {
        this.blocked = blocked;
    }

    //Constructors
    public User() {
    }

    public User(Long id, String email, String password, Boolean admin, String firstName,
                String lastName, LocalDate dateOfBirth, Boolean blocked) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.admin = admin;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.blocked = blocked;
    }

    //Mandatory funktion definitions
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        User user = (User) o;
        return Objects.equals(id, user.id) && Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    @Override
    public String toString() {
        return "User{"
            + "id=" + id
            + ", email='" + email + '\''
            + ", password='" + password + '\''
            + ", admin=" + admin
            + ", firstName='" + firstName + '\''
            + ", lastName='" + lastName + '\''
            + ", dateOfBirth=" + dateOfBirth
            + ", blocked=" + blocked
            + '}';
    }

    //Builder definition
    public static final class UserBuilder {
        private Long id;
        private String email;
        private String password;
        private Boolean admin;
        private String firstName;
        private String lastName;
        private LocalDate dateOfBirth;
        private Boolean blocked;

        private UserBuilder() {
        }

        public static UserBuilder anUser() {
            return new UserBuilder();
        }

        public UserBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public UserBuilder withEmail(String email) {
            this.email = email;
            return this;
        }

        public UserBuilder withPassword(String password) {
            this.password = password;
            return this;
        }

        public UserBuilder withAdmin(Boolean admin) {
            this.admin = admin;
            return this;
        }

        public UserBuilder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public UserBuilder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public UserBuilder withDateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }

        public UserBuilder withBlocked(Boolean blocked) {
            this.blocked = blocked;
            return this;
        }

        public User build() {
            User user = new User();
            user.setId(id);
            user.setEmail(email);
            user.setPassword(password);
            user.setAdmin(admin);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setDateOfBirth(dateOfBirth);
            user.setBlocked(blocked);
            return user;
        }
    }
}