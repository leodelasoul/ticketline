package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
