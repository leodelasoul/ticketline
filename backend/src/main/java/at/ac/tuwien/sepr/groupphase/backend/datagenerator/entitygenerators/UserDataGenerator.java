package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Component
public class UserDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final String USER_DATA_FILE = "test-data/users.csv";

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserDataGenerator(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void loadUserData() {
        if (userRepository.count() > 0) {
            LOGGER.info("Users already exist in database - skipping test data generation");
            return;
        }

        LOGGER.info("Loading test user data from file: {}", USER_DATA_FILE);

        List<User> users = readUsersFromCsv();


        LOGGER.info("Successfully loaded {} test users", users.size());
    }

    private List<User> readUsersFromCsv() {
        List<User> users = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new ClassPathResource(USER_DATA_FILE).getInputStream()));
            // Skip header line
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                User user = parseUser(values);
                if (user != null) {
                    users.add(user);
                }
            }
        } catch (IOException e) {
            LOGGER.error("Error reading user test data file", e);
        }
        return users;
    }

    private User parseUser(String[] values) {
        try {
            User user = User.UserBuilder.anUser()
                .withPassword(passwordEncoder.encode(values[3].trim()))
                .withAdmin(Boolean.parseBoolean(values[4].trim()))
                .withEmail(values[2].trim())
                .withFirstName(values[0].trim())
                .withLastName(values[1].trim())
                .withDateOfBirth(LocalDate.parse(values[5].trim()))
                .withBlocked(Boolean.parseBoolean(values[6].trim()))
                .build();
            userRepository.save(user);
            return user;
        } catch (Exception e) {
            LOGGER.warn("Failed to parse user record: {}", String.join(",", values), e);
            return null;
        }
    }
}
