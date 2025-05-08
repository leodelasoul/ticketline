package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import jakarta.validation.Valid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Repository for Invoice entity.
 */
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    /**
     * Finds an invoice by ID.
     *
     * @param id the invoice ID to search for
     * @return the invoice entity with the given ID
     */
    Invoice findInvoiceById(Long id);

    /**
     * Retrieves all invoices from the database.
     *
     * @return list of all invoice entities
     */
    List<Invoice> findAll();

    /**
     * Saves an invoice entity.
     *
     * @param invoice the invoice to save
     * @return the saved invoice entity
     */
    Invoice save(Invoice invoice);

    boolean existsByOrder(Order order);

}
