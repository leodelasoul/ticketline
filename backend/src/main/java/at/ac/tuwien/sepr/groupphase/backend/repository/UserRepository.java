package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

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
     * @param id        the ID of the user to update
     * @param firstName the new first name
     * @param lastName  the new last name
     * @param email     the new email
     * @param password  the new password (hashed)
     */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.firstName = :firstName, u.lastName = :lastName, u.email = :email,"
        + " u.password = :password, u.admin = :admin, u.dateOfBirth = :dateOfBirth, u.blocked = :blocked WHERE u.id = :id")
    User updateUser(@Param("id") Long id,
                    @Param("firstName") String firstName,
                    @Param("lastName") String lastName,
                    @Param("email") String email,
                    @Param("password") String password,
                    @Param("admin") Boolean admin,
                    @Param("dateOfBirth") LocalDate dateOfBirth,
                    @Param("blocked") Boolean blocked);

    /**
     * blocks a user for given id, so that no more logins can be made or any other interaction.
     *
     * @param id the users id
     */
    @Modifying
    @Transactional
    @Query("UPDATE User u Set u.blocked = true WHERE u.id = :id")
    void blockUser(@Param("id") Long id);


    @Query("""
        SELECT u FROM User u
        WHERE
            (:fullName IS NULL OR LOWER(CONCAT(u.firstName, ' ', u.lastName)) LIKE LOWER(CONCAT('%', :fullName, '%'))) AND
            (:dateOfBirthAfter IS NULL OR u.dateOfBirth >= :dateOfBirthAfter) AND
            (:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND
            (:admin IS NULL OR u.admin = :admin) AND
            (:blocked IS NULL OR u.blocked = :blocked)
        """)
    Page<User> findBySearchParams(
        @Param("fullName") String fullName,
        @Param("dateOfBirthAfter") LocalDate dateOfBirthAfter,
        @Param("email") String email,
        @Param("admin") Boolean admin,
        @Param("blocked") Boolean blocked,
        Pageable pageable
    );

    /**
     * unblock a user.
     *
     * @param id the users id
     */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.blocked = false WHERE u.id = :id")
    void unblockUser(@Param("id") Long id);


    /**
     * counts all curent admin with blocked = false.
     *
     * @return the count of unblocked admins
     */
    int countByAdminIsTrueAndBlockedIsFalse();

    /**
     * Checks if a user exists by email.
     *
     * @param email the email to check
     * @return true if a user with the given email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Finds a user by email.
     *
     * @param email the email to search for
     * @return containing the user if found
     */
    User findByEmail(String email);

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

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.blocked = false WHERE u.admin = true")
    int unblockAllAdmins();


    /**
     * selects a only user if the email matches a given one and is not the same user id.
     *
     * @return returns true if id is different, returns false if id is the same, if both cases have an existent email present.
     */
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email AND u.id <> :id")
    boolean existsByEmailAndIdNot(@Param("email") String email, @Param("id") Long id);

}