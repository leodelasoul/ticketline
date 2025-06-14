package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import java.util.List;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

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

    /**
     * Finds Invoice with given orderId.
     *
     * @param orderId to find Invoice
     * @return Invoice with a given orderId
     */
    List<Invoice> findInvoicesByOrderId(Long orderId);

    /**
     * Finds Invoice with highest InvoiceNumber.
     *
     * @return highest InvoiceNumber
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT MAX(invoiceNumber) FROM Invoice")
    Long findMaxInvoiceNumber();

}
