package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDetailDto;

public interface IInvoiceService {

    /**
     * Generates and gets the Invoice for given order.
     *
     * @param orderId id of order for which invoice should be generated
     * @return generated invoice as pdf.
     */
    ImageDto getInvoice(Long orderId);

    /**
     * Generates and gets the cancellation Invoice for given order.
     *
     * @param orderId id of order for which cancellation invoice should be generated
     * @return generated cancellation invoice as pdf.
     */
    ImageDto getCancellationInvoice(Long orderId);

    /**
     * Creates new Invoice Entity and returns its details.
     *
     * @param orderId id of order for which invoice should be created
     * @return detail of created Invoice Entity.
     */
    InvoiceDetailDto createInvoice(Long orderId);

    /**
     * Gets the Invoice for given order.
     *
     * @param orderId id of order for which invoice should be generated
     * @return generated invoice as pdf.
     */
    InvoiceDetailDto getProperInvoice(Long orderId, boolean cancellation);
}
