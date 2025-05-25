package at.ac.tuwien.sepr.groupphase.backend.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.PriceId;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class PriceGenerationTest {

    @Autowired
    private PriceRepository priceRepository;

    @Test
    void getAllGeneratedPrices() {
        List<Price> prices = priceRepository.findAll();
        assertThat(prices).hasSize(200);
    }

    @Test
    void getFirstGeneratedPrice() {
        Price price = priceRepository.findPriceById(new PriceId(1L, 1L));
        assertThat(price.getPrice()).isEqualTo(100);
    }
}

