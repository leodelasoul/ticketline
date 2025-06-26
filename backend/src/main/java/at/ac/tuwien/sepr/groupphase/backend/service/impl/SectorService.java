package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.ReservationMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapping.SectorMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.ISectorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;

@Service
public class SectorService implements ISectorService {

    private final SectorRepository sectorRepository;
    private final SectorMapper sectorMapper;

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public SectorService(SectorRepository sectorRepository, SectorMapper sectorMapper) {
        this.sectorRepository = sectorRepository;
        this.sectorMapper = sectorMapper;
    }

    @Override
    public List<SectorDto> getSectorsOfStageId(Long id) {
        LOG.debug("Find sectors of stage with id {}", id);
        List<Sector> sectors = sectorRepository.findByStageId(id);
        if (sectors == null) {
            throw new NotFoundException(String.format("Could not find stage with id %d", id));
        }
        return sectorMapper.sectorToSectorDto(sectors);
    }
}
