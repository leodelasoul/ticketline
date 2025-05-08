package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "invoices")
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "creation_date")
    @NotNull(message = "Creation date can't be blank")
    private LocalDateTime creationDate;

    @UniqueOrder(message = "Order needs to be unique")
    @OneToOne
    @JoinColumn(name = "order_number", referencedColumnName = "id", nullable = false, unique = true)
    @NotNull(message = "Order can't be null")
    private Order order;

    //Setters and getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    //Constructors
    public Invoice() {
    }

    public Invoice(Long id, LocalDateTime creationDate, Order order) {
        this.id = id;
        this.creationDate = creationDate;
        this.order = order;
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
        Invoice invoice = (Invoice) o;
        return Objects.equals(id, invoice.id) && Objects.equals(order, invoice.order);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, order);
    }

    @Override
    public String toString() {
        return "Invoice{"
            + "id=" + id
            + ", creation_date=" + creationDate
            + ", order=" + order
            + '}';
    }

    public static final class InvoiceBuilder {
        private Long id;
        private LocalDateTime creationDate;
        private Order order;

        private InvoiceBuilder() {
        }

        public static InvoiceBuilder anInvoice() {
            return new InvoiceBuilder();
        }

        public InvoiceBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public InvoiceBuilder withCreationDate(LocalDateTime creationDate) {
            this.creationDate = creationDate;
            return this;
        }

        public InvoiceBuilder withOrder(Order order) {
            this.order = order;
            return this;
        }

        public Invoice build() {
            Invoice invoice = new Invoice();
            invoice.setId(id);
            invoice.setCreationDate(creationDate);
            invoice.setOrder(order);
            return invoice;
        }
    }


}
