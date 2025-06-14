package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Class for data generation for Order.
 */
@Component
public class OrderDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_ORDERS_TO_GENERATE = 300;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;


    @Autowired
    public OrderDataGenerator(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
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
            long counter = 1;
            long orderCounter = 0;
            LOGGER.info("generating {} order entries", NUMBER_OF_ORDERS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_ORDERS_TO_GENERATE; i++) {
                User user = userRepository.findUserById(counter);
                Order order = Order.builder()
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .email(user.getEmail())
                    .city("city" + counter)
                    .street("street" + counter)
                    .country("country" + counter)
                    .zipCode("zip" + counter)
                    .build();
                LOGGER.debug("saving order {}", order);
                orderRepository.save(order);
                orders.add(order);
                orderCounter++;
                if (counter % 2 == 0) {
                    if (orderCounter == 5) {
                        counter++;
                        orderCounter = 0;
                    }
                } else {
                    if (orderCounter == 4) {
                        orderCounter = 0;
                        counter++;
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("error generating order", e);
        }
        return orders;
    }
}
