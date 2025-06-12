package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UnblockScheduler {
    private static final Logger LOGGER = LoggerFactory.getLogger(UnblockScheduler.class);

    @Autowired
    private UserRepository userRepository;

    @Transactional
    @Scheduled(cron = "${app.scheduler.unblock-admins.cron:0 0 * * * *}")
    public void unblockAllAdmins() {
        LOGGER.info("Starting scheduled admin unblocking");
        try {
            int unblockedCount = userRepository.unblockAllAdmins();
            LOGGER.info("Successfully unblocked {} admin accounts", unblockedCount);
        } catch (RuntimeException e) {
            LOGGER.error("Failed to unblock admin accounts", e);
        }
    }
}