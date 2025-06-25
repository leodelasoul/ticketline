package at.ac.tuwien.sepr.groupphase.backend.service.impl;


import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.IInvoiceService;
import at.ac.tuwien.sepr.groupphase.backend.service.IOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OrderService implements IOrderService {

    private final ReservationRepository reservationRepository;
    private final IInvoiceService invoiceService;
    private final IEmailService emailService;

    @Autowired
    public OrderService(ReservationRepository reservationRepository, IInvoiceService invoiceService, IEmailService emailService) {
        this.reservationRepository = reservationRepository;
        this.invoiceService = invoiceService;
        this.emailService = emailService;
    }

    @Override
    public void cancelOrder(long orderId) {
        reservationRepository.updateReservationStatusByOrderId(orderId);
        invoiceService.createInvoice(orderId);
        emailService.sendOrderCancellationEmail(orderId);
    }

    @Override
    public boolean verifyCaller(String email, Long orderId) {
        List<Order> orders = reservationRepository.findOrderByUserEmail(email);
        for (Order order : orders) {
            if (order.getId().equals(orderId)) {
                return true;
            }
        }
        return false;
    }
}
