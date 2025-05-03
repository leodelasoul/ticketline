package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  @NotBlank(message = "Email cannot be blank")
  @Email(message = "Email should be valid")
  private String email;

  @Column(nullable = false)
  @NotBlank(message = "Password cannot be blank")
  @Size(min = 8, message = "Password must be at least 8 characters long")
  private String password;

  @Column(nullable = false)
  @NotNull(message = "Admin status must be specified")
  private Boolean admin;

  @Column(nullable = false)
  @NotBlank(message = "First name cannot be blank")
  private String firstName;

  @Column(nullable = false)
  @NotBlank(message = "Last name cannot be blank")
  private String lastName;

  @Column(nullable = false)
  @NotNull(message = "Date of birth cannot be null")
  @Past(message = "Date of birth must be in the past")
  private LocalDate dateOfBirth;

  @Column(nullable = false)
  @NotNull(message = "Blocked status must be specified")
  private Boolean blocked;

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
}