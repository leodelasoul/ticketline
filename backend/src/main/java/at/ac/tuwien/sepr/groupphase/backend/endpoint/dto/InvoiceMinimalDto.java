package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueOrder;
import jakarta.validation.constraints.NotNull;

@UniqueOrder
public class InvoiceMinimalDto {

    @NotNull(message = "Order can't be null")
    private long orderId;

    public InvoiceMinimalDto() {
    }

    public InvoiceMinimalDto(long orderId) {
        this.orderId = orderId;
    }

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public long getInvoiceId() {
        return 0;
    }


}
