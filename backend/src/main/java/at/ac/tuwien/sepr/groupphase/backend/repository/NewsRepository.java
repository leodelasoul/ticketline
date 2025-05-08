package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for News entity.
 */
public interface NewsRepository extends JpaRepository<News, Long> {

    /**
     * Finds news by ID.
     *
     * @param id the news ID to search for
     * @return the news entity with the given ID
     */
    News findNewsById(Long id);

    /**
     * Retrieves all news from the database.
     *
     * @return list of all news entities
     */
    List<News> findAll();

    /**
     * Saves news entity.
     *
     * @param news the news to save
     * @return the saved news entity
     */
    News save(News news);
}
