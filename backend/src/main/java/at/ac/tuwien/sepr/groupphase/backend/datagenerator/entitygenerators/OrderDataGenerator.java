package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for data generation for Order.
 */
@Component
public class OrderDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_ORDERS_TO_GENERATE = 400;
    private final OrderRepository orderRepository;


    @Autowired
    public OrderDataGenerator(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (orderRepository.count() > 0) {
            LOGGER.info("Orders already generated");
        } else {
            List<Order> orders = generateOrders();
            LOGGER.info("Successfully generated {} orders", orders.size());
        }
    }

    private List<Order> generateOrders() {
        List<Order> orders = new ArrayList<>();
        try {
            LOGGER.info("generating {} order entries", NUMBER_OF_ORDERS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_ORDERS_TO_GENERATE; i++) {
                Order order = Order.builder()
                    .city("city" + i)
                    .street("street" + i)
                    .country("country" + i)
                    .zipCode("zip" + i)
                    .build();
                LOGGER.debug("saving order {}", order);
                orderRepository.save(order);
                orders.add(order);
            }
        } catch (Exception e) {
            LOGGER.error("error generating order", e);
        }
        return orders;
    }
}
