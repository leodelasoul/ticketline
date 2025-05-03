package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Message;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.MessageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Profile("generateData")
@Component
public class DataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_MESSAGES_TO_GENERATE = 5;
    private static final String TEST_NEWS_TITLE = "Title";
    private static final String TEST_NEWS_SUMMARY = "Summary of the message";
    private static final String TEST_NEWS_TEXT = "This is the text of the message";
    private static final String USER_DATA_FILE = "test-data/users.csv";

    private final MessageRepository messageRepository;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public DataGenerator(MessageRepository messageRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @PostConstruct
    public void loadUserData() {
        if (userRepository.count() > 0) {
            LOGGER.info("Users already exist in database - skipping test data generation");
            return;
        }

        LOGGER.info("Loading test user data from file: {}", USER_DATA_FILE);

        List<User> users = readUsersFromCsv();
        userRepository.saveAll(users);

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
            return new User(null, // ID will be auto-generated
                values[2].trim(), // email
                passwordEncoder.encode(values[3].trim()), // password
                Boolean.parseBoolean(values[4].trim()), // admin
                values[0].trim(), // firstName
                values[1].trim(), // lastName
                LocalDate.parse(values[5].trim()), // dateOfBirth
                Boolean.parseBoolean(values[6].trim()) // blocked
            );
        } catch (Exception e) {
            LOGGER.warn("Failed to parse user record: {}", String.join(",", values), e);
            return null;
        }
    }

    @PostConstruct
    private void generateMessage() {
        if (messageRepository.findAll().size() > 0) {
            LOGGER.debug("message already generated");
        } else {
            LOGGER.debug("generating {} message entries", NUMBER_OF_MESSAGES_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_MESSAGES_TO_GENERATE; i++) {
                Message message = Message.MessageBuilder.aMessage().withTitle(TEST_NEWS_TITLE + " " + i)
                    .withSummary(TEST_NEWS_SUMMARY + " " + i).withText(TEST_NEWS_TEXT + " " + i)
                    .withPublishedAt(LocalDateTime.now().minusMonths(i)).build();
                LOGGER.debug("saving message {}", message);
                messageRepository.save(message);
            }
        }
    }

}
