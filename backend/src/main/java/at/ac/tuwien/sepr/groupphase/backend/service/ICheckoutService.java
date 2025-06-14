package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutExistingDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;

import java.util.Map;

public interface ICheckoutService {

    CheckoutExistingDataDto getExistingCheckoutData(String email);

    //sectorId und Price
    Map<Long, Float> getPrice(ReservationGroupDto reservationGroupDto);
}
