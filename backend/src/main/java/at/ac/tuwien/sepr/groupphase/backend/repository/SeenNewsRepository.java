package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNews;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNewsId;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository for Seen News entity.
 */
public interface SeenNewsRepository extends JpaRepository<SeenNews, Long> {
    /**
     * Finds seen news by SeenNewsID.
     *
     * @param id the seen news SeenNewsID object to search for
     * @return the seen news entity with the given ID
     */
    SeenNews findSeenNewsById(SeenNewsId id);

    /**
     * Retrieves all seen news from the database.
     *
     * @return list of all seen news entities
     */
    List<SeenNews> findAll();

    /**
     * Saves seen news entity.
     *
     * @param seenNews the seen news to save
     * @return the saved seen news entity
     */
    SeenNews save(SeenNews seenNews);

    /**
     * Delete all seen‐news entries for a given News.
     */
    @Transactional
    @Modifying
    void deleteAllByNews(at.ac.tuwien.sepr.groupphase.backend.entity.News news);

    /**
     * Finds seen news for given user and orders it by expiration date.
     *
     * @param user user for which seen news should be fetched
     * @return list of seen news ordered by descending expiration date
     */
    List<SeenNews> findByUserOrderByNews_ExpirationDateDesc(User user);
}
