package at.ac.tuwien.sepr.groupphase.backend.integrationtest.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
@Disabled
class OrderGenerationTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void getAllGeneratedOrders() {
        List<Order> orders = orderRepository.findAll();
        assertThat(orders).hasSize(400);
    }

    @Test
    void getFirstGeneratedOrder() {
        Order order = orderRepository.findOrderById(1L);
        assertThat(order.getDateOfPurchase()).isEqualTo(LocalDate.now());
    }

    @Test
    void getThirdGeneratedOrder() {
        Order order = orderRepository.findOrderById(3L);
        assertThat(order.getDateOfPurchase()).isEqualTo(LocalDate.now().plusDays(1));
    }
}

