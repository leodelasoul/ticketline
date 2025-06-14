package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ADDRESS_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EMAIL_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_PASSWORD_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ZIP_CODE_LENGTH;

/**
 * Represents Order entity in persistent data store.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@EqualsAndHashCode
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_EMAIL_LENGTH)
    private String email;

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String firstName;

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String lastName;

    @Column(nullable = false, length = MAX_ADDRESS_LENGTH)
    private String street;

    @Column(nullable = false, length = MAX_ADDRESS_LENGTH)
    private String city;

    @Column(nullable = false, length = MAX_ADDRESS_LENGTH)
    private String country;

    @Column(nullable = false, length = MAX_ZIP_CODE_LENGTH, name = "zip_code")
    private String zipCode;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @EqualsAndHashCode.Exclude
    private List<Invoice> invoices;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @EqualsAndHashCode.Exclude
    private List<Reservation> reservations;

    @Override
    public String toString() {
        return "Order{"
            + "id=" + id
            + ", street='" + street + '\''
            + ", city='" + city + '\''
            + ", country='" + country + '\''
            + ", zipCode='" + zipCode + '\''
            + '}';
    }
}
