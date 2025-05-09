package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentStage;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.OrderOnlyWhenBoughtOrCacelled;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Objects;

@Entity
@Table(name = "reservations", uniqueConstraints = {
    @UniqueConstraint(name = "UniqueNumberAndUser", columnNames = {"number", "user_id"})
})
@OrderOnlyWhenBoughtOrCacelled
@ConsistentStage
@UniquePerformanceSeatWhenActiveStatus
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "reservation status can't be null")
    private ReservationStatus status;

    @Column(nullable = false, name = "number")
    @Positive(message = "Reservation number needs to be positiv")
    @NotNull(message = "reservation number can't be null")
    private Long number;

    @ManyToOne
    @JoinColumn(name = "performance_id", referencedColumnName = "id", nullable = false)
    @NotNull(message = "performance can't be null")
    private Performance performance;

    @ManyToOne
    @JoinColumn(name = "seat_id", referencedColumnName = "id", nullable = false)
    @NotNull(message = "seat can't be null")
    private Seat seat;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    @NotNull(message = "user can't be null")
    private User user;

    @ManyToOne
    @JoinColumn(name = "order_number", referencedColumnName = "id")
    private Order order;

    //Setters and getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getNumber() {
        return number;
    }

    public void setNumber(Long number) {
        this.number = number;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public Performance getPerformance() {
        return performance;
    }

    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    //Constructors
    public Reservation() {
    }

    public Reservation(Long id, Long number, Order order, ReservationStatus status, Performance performance, Seat seat, User user) {
        this.id = id;
        this.number = number;
        this.order = order;
        this.status = status;
        this.performance = performance;
        this.seat = seat;
        this.user = user;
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

    //Builder definition
    public static final class ReservationBuilder {
        private Long id;
        private Order order;
        private Long number;
        private ReservationStatus status;
        private Performance performance;
        private Seat seat;
        private User user;

        private ReservationBuilder() {
        }

        public static ReservationBuilder aReservation() {
            return new ReservationBuilder();
        }

        public ReservationBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public ReservationBuilder withNumber(Long number) {
            this.number = number;
            return this;
        }

        public ReservationBuilder withOrder(Order order) {
            this.order = order;
            return this;
        }

        public ReservationBuilder withStatus(ReservationStatus status) {
            this.status = status;
            return this;
        }

        public ReservationBuilder withPerformance(Performance performance) {
            this.performance = performance;
            return this;
        }

        public ReservationBuilder withSeat(Seat seat) {
            this.seat = seat;
            return this;
        }

        public ReservationBuilder withUser(User user) {
            this.user = user;
            return this;
        }

        public Reservation build() {
            Reservation reservation = new Reservation();
            reservation.setId(id);
            reservation.setNumber(number);
            reservation.setOrder(order);
            reservation.setStatus(status);
            reservation.setPerformance(performance);
            reservation.setSeat(seat);
            reservation.setUser(user);
            return reservation;
        }
    }
}
