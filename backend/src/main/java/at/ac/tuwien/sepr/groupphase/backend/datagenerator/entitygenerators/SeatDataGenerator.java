package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.lang.invoke.MethodHandles;

/**
 * Class for data generation for Seat.
 */
@Component
public class SeatDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final SeatRepository seatRepository;
    private final SectorRepository sectorRepository;
    private final StageRepository stageRepository;


    @Autowired
    public SeatDataGenerator(SeatRepository seatRepository, SectorRepository sectorRepository, StageRepository stageRepository) {
        this.seatRepository = seatRepository;
        this.sectorRepository = sectorRepository;
        this.stageRepository = stageRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (seatRepository.count() > 0) {
            LOGGER.info("Seats already generated");
        } else {
            int seatsSmall = generateSeatsSmall();
            LOGGER.info("Successfully generated {} seats in small Stages", seatsSmall);
            int total = seatsSmall;
            int seatsMedium = generateSeatsMedium();
            LOGGER.info("Successfully generated {} seats in medium Stages", seatsMedium);
            total += seatsMedium;
            int seatsBig = generateSeatsBig();
            LOGGER.info("Successfully generated {} seats in big Stages", seatsBig);
            total += seatsBig;
            LOGGER.info("Successfully generated {} seats", total);
        }
    }

    private int generateSeatsSmall() {
        int count = 0;
        try {
            LOGGER.info("generating {} seats entries in {} small Stages", 50, stageRepository.count() / 3);
            for (long i = 0; i < stageRepository.count() / 3; i++) {
                for (int j = 0; j < 5; j++) {
                    for (int k = 0; k < 10; k++) {
                        Seat.SeatBuilder seatBuild = Seat.builder()
                            .columnNumber(k + 1)
                            .rowNumber(j + 1)
                            .stage(stageRepository.findStageById(i + 1));
                        if (j < 2) {
                            seatBuild.type(SeatType.STANDING);
                            seatBuild.sector(sectorRepository.findSectorById((long) 1));
                        } else {
                            seatBuild.type(SeatType.SEATING);
                            seatBuild.sector(sectorRepository.findSectorById((long) 2));
                        }
                        Seat seat = seatBuild.build();
                        LOGGER.debug("Generated seat {} in small Stage", seat);
                        seatRepository.save(seat);
                        count++;
                    }
                }

            }
        } catch (Exception e) {
            LOGGER.error("error generating seat", e);
        }
        return count;
    }

    private int generateSeatsMedium() {
        int count = 0;
        try {
            LOGGER.info("generating {} seats entries in {} medium Stages", 100, stageRepository.count() / 3);
            for (long i = stageRepository.count() / 3; i < (stageRepository.count() / 3) * 2; i++) {
                for (int j = 0; j < 10; j++) {
                    for (int k = 0; k < 10; k++) {
                        Seat.SeatBuilder seatBuild = Seat.builder()
                            .columnNumber(k + 1)
                            .rowNumber(j + 1)
                            .stage(stageRepository.findStageById(i + 1));
                        if (j < 3) {
                            seatBuild.type(SeatType.STANDING);
                            seatBuild.sector(sectorRepository.findSectorById((long) 1));
                        } else if (j < 5) {
                            seatBuild.type(SeatType.SEATING);
                            seatBuild.sector(sectorRepository.findSectorById((long) 2));
                        } else {
                            seatBuild.type(SeatType.SEATING);
                            seatBuild.sector(sectorRepository.findSectorById((long) 3));
                        }
                        Seat seat = seatBuild.build();
                        LOGGER.debug("Generated seat {} in medium stage", seat);
                        seatRepository.save(seat);
                        count++;
                    }
                }

            }
        } catch (Exception e) {
            LOGGER.error("error generating seat", e);
        }
        return count;
    }

    private int generateSeatsBig() {
        int count = 0;
        try {
            LOGGER.info("generating {} seats entries in {} big Stages", 150, stageRepository.count() / 3);
            for (long i = (stageRepository.count() / 3) * 2; i < stageRepository.count(); i++) {
                for (int j = 0; j < 10; j++) {
                    for (int k = 0; k < 15; k++) {
                        Seat.SeatBuilder seatBuild = Seat.builder()
                            .columnNumber(k + 1)
                            .rowNumber(j + 1)
                            .stage(stageRepository.findStageById(i + 1));
                        if (j < 3) {
                            seatBuild.type(SeatType.STANDING);
                            seatBuild.sector(sectorRepository.findSectorById((long) 1));
                        } else if (j < 5) {
                            seatBuild.type(SeatType.SEATING);
                            seatBuild.sector(sectorRepository.findSectorById((long) 2));
                        } else if (j < 7) {
                            seatBuild.type(SeatType.SEATING);
                            seatBuild.sector(sectorRepository.findSectorById((long) 3));
                        } else {
                            seatBuild.type(SeatType.STANDING);
                            seatBuild.sector(sectorRepository.findSectorById((long) 4));
                        }
                        Seat seat = seatBuild.build();
                        LOGGER.debug("Generated seat {} in big Stage", seat);
                        seatRepository.save(seat);
                        count++;
                    }
                }

            }
        } catch (Exception e) {
            LOGGER.error("error generating seat", e);
        }
        return count;
    }
}


