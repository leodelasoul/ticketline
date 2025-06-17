package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import org.springframework.stereotype.Component;

@Component
public class InvoiceMapper {

    /**
     * Maps given invoice entity to InvoiceDetailDto.
     *
     * @param invoice the invoice to map
     * @return Mapped InvoiceDetailDto with all parameters filled with data from given Invoice
     */
    public InvoiceDetailDto toInvoiceDetailDto(Invoice invoice) {
        return InvoiceDetailDto.builder()
            .id(invoice.getId())
            .invoiceNumber(invoice.getInvoiceNumber())
            .orderId(invoice.getOrder().getId())
            .creationDate(invoice.getCreationDate())
            .build();
    }
}
