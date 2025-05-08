package at.ac.tuwien.sepr.groupphase.backend.repository;


import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Order entity.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {
    /**
     * Finds an order by ID.
     *
     * @param id the order ID to search for
     * @return the order entity with the given ID
     */
    Order findOrderById(Long id);

    /**
     * Retrieves all orders from the database.
     *
     * @return list of all order entities
     */
    List<Order> findAll();

    /**
     * Saves an order entity.
     *
     * @param order the order to save
     * @return the saved order entity
     */
    Order save(Order order);
}
