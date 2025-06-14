package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.datagenerator.DataGenerator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles({"test", "generateData"})
@SpringBootTest
@AutoConfigureMockMvc
public abstract class BaseIntegrationTest {

    private static boolean dataLoaded = false;
    @Autowired
    protected DataGenerator dataGenerator;

    @BeforeAll
    void setupTestData() {
        if (! dataLoaded) {
            dataGenerator.generateData();
            dataLoaded = true;
        }
    }
}