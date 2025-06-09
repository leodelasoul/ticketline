package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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
            List<Seat> seatsSmall = generateSeatsSmall();
            LOGGER.info("Successfully generated {} seats in small Stages", seatsSmall.size());
            int total = seatsSmall.size();
            List<Seat> seatsMedium = generateSeatsMedium();
            LOGGER.info("Successfully generated {} seats in medium Stages", seatsMedium.size());
            total += seatsMedium.size();
            List<Seat> seatsBig = generateSeatsBig();
            LOGGER.info("Successfully generated {} seats in big Stages", seatsBig.size());
            total += seatsBig.size();
            LOGGER.info("Successfully generated {} seats", total);
        }
    }

    private List<Seat> generateSeatsSmall() {
        List<Seat> seats = new ArrayList<>();
        try {
            LOGGER.info("generating {} seats entries in {} small Stages", 100, stageRepository.count() / 2);
            for (long i = 0; i < stageRepository.count() / 2; i++) {
                for (int j = 0; j < 10; j++) {
                    for (int k = 0; k < 10; k++) {
                        Seat.SeatBuilder seatBuild = Seat.builder()
                            .columnNumber(k + 1)
                            .rowNumber(j + 1)

                            .stage(stageRepository.findStageById(i + 1));
                        if (j < 3) {
                            seatBuild.type(SeatType.STANDING);
                            seatBuild.sector(sectorRepository.findSectorById((long) (j / 2)));
                        } else {
                            seatBuild.type(SeatType.SEATING);
                            seatBuild.sector(sectorRepository.findSectorById((long) (j / 2 + 1)));
                        }
                        Seat seat = seatBuild.build();
                        LOGGER.debug("Generated seat {} in small Stage", seat);
                        seatRepository.save(seat);
                        seats.add(seat);
                    }
                }

            }
        } catch (Exception e) {
            LOGGER.error("error generating seat", e);
        }
        return seats;
    }

    private List<Seat> generateSeatsMedium() {
        List<Seat> seats = new ArrayList<>();
        try {
            LOGGER.info("generating {} seats entries in {} medium Stages", 200, stageRepository.count() / 4);
            for (long i = stageRepository.count() / 2; i < (stageRepository.count() / 4) * 3; i++) {
                for (int j = 0; j < 10; j++) {
                    for (int k = 0; k < 20; k++) {
                        Seat.SeatBuilder seatBuild = Seat.builder()
                            .columnNumber(k + 1)
                            .rowNumber(j + 1)
                            .sector(sectorRepository.findSectorById((long) (j / 5 + 1)))
                            .stage(stageRepository.findStageById(i + 1));
                        if (j < 5) {
                            seatBuild.type(SeatType.STANDING);
                            seatBuild.sector(sectorRepository.findSectorById((long) (j / 3)));
                        } else {
                            seatBuild.type(SeatType.SEATING);
                            seatBuild.sector(sectorRepository.findSectorById((long) (j / 3 + 1)));
                        }
                        Seat seat = seatBuild.build();
                        LOGGER.debug("Generated seat {} in medium stage", seat);
                        seatRepository.save(seat);
                        seats.add(seat);
                    }
                }

            }
        } catch (Exception e) {
            LOGGER.error("error generating seat", e);
        }
        return seats;
    }

    private List<Seat> generateSeatsBig() {
        List<Seat> seats = new ArrayList<>();
        try {
            LOGGER.info("generating {} seats entries in {} big Stages", 400, stageRepository.count() / 4);
            for (long i = (stageRepository.count() / 4) * 3; i < stageRepository.count(); i++) {
                for (int j = 0; j < 20; j++) {
                    for (int k = 0; k < 20; k++) {
                        Seat.SeatBuilder seatBuild = Seat.builder()
                            .columnNumber(k + 1)
                            .rowNumber(j + 1)
                            .sector(sectorRepository.findSectorById((long) (j / 4 + 1)))
                            .stage(stageRepository.findStageById(i + 1));
                        if (j < 10) {
                            seatBuild.type(SeatType.STANDING);
                            seatBuild.sector(sectorRepository.findSectorById((long) (j / 5)));
                        } else {
                            seatBuild.type(SeatType.SEATING);
                            seatBuild.sector(sectorRepository.findSectorById((long) (j / 5 + 1)));
                        }
                        Seat seat = seatBuild.build();
                        LOGGER.debug("Generated seat {} in big Stage", seat);
                        seatRepository.save(seat);
                        seats.add(seat);
                    }
                }

            }
        } catch (Exception e) {
            LOGGER.error("error generating seat", e);
        }
        return seats;
    }
}


