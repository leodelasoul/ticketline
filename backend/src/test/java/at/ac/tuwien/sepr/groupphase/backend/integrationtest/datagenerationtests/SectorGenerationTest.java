package at.ac.tuwien.sepr.groupphase.backend.integrationtest.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
@Disabled
class SectorGenerationTest {

    @Autowired
    private SectorRepository sectorRepository;

    @Test
    void getAllGeneratedSectors() {
        List<Sector> sectors = sectorRepository.findAll();
        assertThat(sectors).hasSize(10);
    }

    @Test
    void getFirstGeneratedSector() {
        Sector sector = sectorRepository.findSectorById(1L);
        assertThat(sector.getName()).isEqualTo("Sector 0");
    }
}

