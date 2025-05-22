package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents Order entity in persistent data store.
 */
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "date_of_purchase")
    @FutureOrPresent(message = "Date of purchase can't be in the past")
    @NotNull(message = "Date of purchase can't be null")
    private LocalDate dateOfPurchase;

    //Setters and getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateOfPurchase() {
        return dateOfPurchase;
    }

    public void setDateOfPurchase(LocalDate dateOfPurchase) {
        this.dateOfPurchase = dateOfPurchase;
    }

    //Constructors
    public Order() {
    }

    public Order(Long id, LocalDate dateOfPurchase) {
        this.id = id;
        this.dateOfPurchase = dateOfPurchase;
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
        Order order = (Order) o;
        return Objects.equals(id, order.id) && Objects.equals(dateOfPurchase, order.dateOfPurchase);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, dateOfPurchase);
    }

    @Override
    public String toString() {
        return "Order{"
            + "id=" + id
            + ", dateOfPurchase=" + dateOfPurchase
            + '}';
    }

    //Builder definition
    public static final class OrderBuilder {
        private Long id;
        private LocalDate dateOfPurchase;

        private OrderBuilder() {
        }

        public static OrderBuilder anOrder() {
            return new OrderBuilder();
        }

        public OrderBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public OrderBuilder withDateOfPurchase(LocalDate dateOfPurchase) {
            this.dateOfPurchase = dateOfPurchase;
            return this;
        }

        public Order build() {
            Order order = new Order();
            order.setId(id);
            order.setDateOfPurchase(dateOfPurchase);
            return order;
        }
    }

}
