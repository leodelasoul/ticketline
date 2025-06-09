package at.ac.tuwien.sepr.groupphase.backend.service;

public interface IOrderService {

    void cancelOrder(long orderId);

    boolean verifyCaller(String email, Long orderId);
}
