package at.ac.tuwien.sepr.groupphase.backend.service.impl;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateOrderDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IInvoiceService;
import at.ac.tuwien.sepr.groupphase.backend.service.IOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OrderService implements IOrderService {

    private final OrderRepository orderRepository;
    private final ReservationRepository reservationRepository;
    private final IInvoiceService invoiceService;

    @Autowired
    public OrderService(OrderRepository orderRepository, ReservationRepository reservationRepository, IInvoiceService invoiceService) {
        this.orderRepository = orderRepository;
        this.reservationRepository = reservationRepository;
        this.invoiceService = invoiceService;
    }

    @Override
    public void cancelOrder(long orderId) {
        reservationRepository.updateReservationStatusByOrderId(orderId);
        invoiceService.createInvoice(orderId);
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

    @Override
  public CheckoutDto createOrder(CreateOrderDto createOrderDto) {
        return null;
    }
}
