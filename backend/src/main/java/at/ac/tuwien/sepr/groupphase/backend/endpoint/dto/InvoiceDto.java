package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDto extends InvoiceMinimalDto {

    @NotNull(message = "Invoice id can't be null")
    private long invoiceId;

    @NotNull(message = "Creation date can't be null")
    private LocalDateTime creationDate;
}
