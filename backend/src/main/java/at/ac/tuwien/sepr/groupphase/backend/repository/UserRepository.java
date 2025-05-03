package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository for User entity with full CRUD operations.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by email.
     *
     * @param email the email to search for
     * @return the user entity with the given email
     */
    User findUserByEmail(String email);

    /**
     * Finds a user by ID.
     *
     * @param id the user ID to search for
     * @return the user entity with the given ID
     */
    User findUserById(Long id);

    /**
     * Retrieves all users from the database.
     *
     * @return list of all user entities
     */
    List<User> findAll();

    /**
     * Saves a user entity.
     *
     * @param user the user to save
     * @return the saved user entity
     */
    User save(User user);


    /**
     * Updates a user's information.
     *
     * @param id the ID of the user to update
     * @param firstName the new first name
     * @param lastName the new last name
     * @param email the new email
     * @param password the new password (hashed)
     */
    @Modifying
    @Transactional
    @Query("UPDATE Users u SET u.firstName = :firstName, u.lastName = :lastName, u.email = :email, u.password = :password WHERE u.id = :id")
    void updateUser(@Param("id") Long id,
                    @Param("firstName") String firstName,
                    @Param("lastName") String lastName,
                    @Param("email") String email,
                    @Param("password") String password);

    /**
     * Deletes a user by ID.
     *
     * @param id the ID of the user to delete
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Users u WHERE u.id = :id")
    void deleteById(@Param("id") Long id);

    /**
     * Checks if a user exists by email.
     *
     * @param email the email to check
     * @return true if a user with the given email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Finds a user by email (returns Optional).
     *
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds users by first name containing the given string (case-insensitive).
     *
     * @param firstName the string to search for in first names
     * @return list of matching users
     */
    List<User> findByFirstNameContainingIgnoreCase(String firstName);

    /**
     * Finds users by last name containing the given string (case-insensitive).
     *
     * @param lastName the string to search for in last names
     * @return list of matching users
     */
    List<User> findByLastNameContainingIgnoreCase(String lastName);

    /**
     * Finds users by either first name or last name containing the given string (case-insensitive).
     *
     * @param name the string to search for in first or last names
     * @return list of matching users
     */
    @Query("SELECT u FROM Users u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> findByFirstNameOrLastNameContainingIgnoreCase(@Param("name") String name);
}