package at.ac.tuwien.sepr.groupphase.backend.service.impl;


import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.ICallerVerificationService;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import java.lang.invoke.MethodHandles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CallerVerificationService implements ICallerVerificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final ReservationRepository reservationRepository;
    private final IUserService userService;


    @Autowired
    public CallerVerificationService(ReservationRepository reservationRepository, IUserService userService) {
        this.reservationRepository = reservationRepository;
        this.userService = userService;
    }

    @Override
    public boolean verifyCallerWithOrder(String email, Long orderId) {
        LOGGER.debug("Verify caller with order id {}", orderId);
        String emailDB = reservationRepository.findEmailByOrderId(orderId);
        if (emailDB == null) {
            return true;
        }
        return email.equals(emailDB);
    }

    @Override
    public boolean verifyCallerWithReservationNumber(String email, Long reservationNumber) {
        LOGGER.debug("Verify caller with reservation number {}", reservationNumber);
        String emailDB = reservationRepository.findEmailByReservationNumber(reservationNumber);
        if (emailDB == null) {
            return true;
        }
        return email.equals(emailDB);
    }

    @Override
    public boolean verifyCallerWithUser(String email, Long userId) {
        LOGGER.debug("Verify caller with user id {}", userId);
        String emailDB = userService.getById(userId).getEmail();
        if (email == null) {
            return true;
        }
        return email.equals(emailDB);
    }

    @Override
    public boolean verifyCallerByReservation(String email, Long reservationId) {
        LOGGER.debug("Verify caller with reservation id {}", reservationId);
        Reservation reservation = reservationRepository.findReservationById(reservationId);
        if (reservation == null) {
            return true;
        }
        return reservation.getUser().getEmail().equals(email);
    }


}
