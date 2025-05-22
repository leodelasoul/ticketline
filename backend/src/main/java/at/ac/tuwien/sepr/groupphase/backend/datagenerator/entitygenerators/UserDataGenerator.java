package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for data generation for User.
 */
@Component
public class UserDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_USERS_TO_GENERATE = 970;
    private static final int NUMBER_OF_ADMINS_TO_GENERATE = 30;
    private static final String TEST_USER_FIRST_NAME = "User";
    private static final String TEST_USER_LAST_NAME = "Lastname";
    private static final String TEST_EMAIL = "@test.com";
    private static final String TEST_ADMIN_FIRST_NAME = "Admin";
    private static final String TEST_ADMIN_LAST_NAME = "Lastname";
    private static final LocalDate TEST_DATE_OF_BIRTH = LocalDate.of(1960, 1, 1);

    private final UserRepository userRepository;
    private final String userPassword;
    private final String adminPassword;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserDataGenerator(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        userPassword = passwordEncoder.encode("Password");
        adminPassword = passwordEncoder.encode("Password1");
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (userRepository.count() > 0) {
            LOGGER.info("Users already exist in database - skipping test data generation");
            return;
        }
        List<User> admins = generateAdmin();
        LOGGER.info("Successfully loaded {} test admins", admins.size());
        List<User> users = generateUser();
        LOGGER.info("Successfully loaded {} test users", users.size());
    }

    private List<User> generateAdmin() {
        List<User> admins = new ArrayList<>();
        try {
            LOGGER.info("generating {} admins entries", NUMBER_OF_ADMINS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_ADMINS_TO_GENERATE; i++) {
                User admin = User.UserBuilder.anUser()
                    .withFirstName(TEST_ADMIN_FIRST_NAME)
                    .withLastName(TEST_ADMIN_LAST_NAME + " " + i)
                    .withAdmin(true)
                    .withBlocked(9 == i % 10)
                    .withPassword(adminPassword)
                    .withEmail(TEST_ADMIN_FIRST_NAME + TEST_ADMIN_LAST_NAME + i + TEST_EMAIL)
                    .withDateOfBirth(TEST_DATE_OF_BIRTH.plusYears(i))
                    .build();
                LOGGER.debug("Saving admin {}", admin);
                userRepository.save(admin);
                admins.add(admin);
            }
        } catch (Exception e) {
            LOGGER.error("error generating venue", e);
        }
        return admins;
    }


    private List<User> generateUser() {
        List<User> users = new ArrayList<>();
        try {
            LOGGER.info("generating {} users entries", NUMBER_OF_USERS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_USERS_TO_GENERATE; i++) {
                User user = User.UserBuilder.anUser()
                    .withFirstName(TEST_USER_FIRST_NAME)
                    .withLastName(TEST_USER_LAST_NAME + " " + i)
                    .withAdmin(false)
                    .withBlocked(99 == i % 100)
                    .withPassword(userPassword)
                    .withEmail(TEST_USER_FIRST_NAME + TEST_USER_LAST_NAME + i + TEST_EMAIL)
                    .withDateOfBirth(TEST_DATE_OF_BIRTH.plusWeeks(i))
                    .build();
                LOGGER.debug("Saving user {}", user);
                userRepository.save(user);
                users.add(user);
            }
        } catch (Exception e) {
            LOGGER.error("error generating venue", e);
        }
        return users;
    }
}
