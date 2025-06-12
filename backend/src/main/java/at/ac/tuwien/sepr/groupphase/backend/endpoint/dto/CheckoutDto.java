package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckoutDto {
    private String firstName;
    private String lastName;
    private String email;
    private String country;
    private String city;
    private String postalCode;
    private Long phoneNumber;
    private String cardOwnerName;
    private String cardOwnerEmail;
    private Long cardNumber;
    private LocalDate dateOfBirth;
    private Long cvcNumber;
}
