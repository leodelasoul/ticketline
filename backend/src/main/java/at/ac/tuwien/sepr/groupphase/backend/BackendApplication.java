package at.ac.tuwien.sepr.groupphase.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import java.util.TimeZone;

@SpringBootApplication
@EnableWebSecurity
@EnableScheduling
public class BackendApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("GMT+02:00"));
        SpringApplication.run(BackendApplication.class, args);
    }

}
