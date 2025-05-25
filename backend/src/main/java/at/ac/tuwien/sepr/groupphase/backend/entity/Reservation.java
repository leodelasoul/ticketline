package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

/**
 * Represents Reservation entity in persistent data store.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "reservations", uniqueConstraints = {
    @UniqueConstraint(name = "UniqueNumberAndUser", columnNames = {"number", "user_id"})
})
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(nullable = false, name = "number")
    private Long number;

    @ManyToOne
    @JoinColumn(name = "performance_id", referencedColumnName = "id", nullable = false)
    private Performance performance;

    @ManyToOne
    @JoinColumn(name = "seat_id", referencedColumnName = "id", nullable = false)
    private Seat seat;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "order_number", referencedColumnName = "id")
    private Order order;


    //Mandatory funktion definitions
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Reservation reservation = (Reservation) o;
        return Objects.equals(id, reservation.id) && Objects.equals(user, reservation.user)
            && Objects.equals(seat, reservation.seat) && Objects.equals(performance, reservation.performance)
            && Objects.equals(status, reservation.status) && Objects.equals(number, reservation.number);

    }

    @Override
    public int hashCode() {
        return Objects.hash(id, user, seat, performance, status, number);
    }

    @Override
    public String toString() {
        return "Reservation{"
            + "id=" + id
            + ", number=" + number
            + ", status=" + status
            + ", order=" + order
            + ", performance=" + performance
            + ", seat=" + seat
            + ", user=" + user
            + '}';
    }

}
