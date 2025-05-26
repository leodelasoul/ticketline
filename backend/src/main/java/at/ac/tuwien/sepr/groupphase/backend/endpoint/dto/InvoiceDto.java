package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class InvoiceDto extends InvoiceMinimalDto {

    @NotNull(message = "Invoice id can't be null")
    private long invoiceId;

    @NotNull(message = "Creation date can't be null")
    private LocalDateTime creationDate;

    public InvoiceDto() {
    }

    public InvoiceDto(long invoiceId, long orderId) {
        super(orderId);
        this.invoiceId = invoiceId;
    }

    public long getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }
}
