package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutExistingDataDto;

public interface ICheckoutService {
    CheckoutExistingDataDto getExistingCheckoutData(String email);
}
