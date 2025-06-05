package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDetailDto;

public interface IInvoiceService {

    ImageDto getInvoice(Long orderId);

    ImageDto getCancellationInvoice(Long orderId);

    InvoiceDetailDto createInvoice(Long orderId);

    boolean verifyCaller(String email, Long orderId);
}
