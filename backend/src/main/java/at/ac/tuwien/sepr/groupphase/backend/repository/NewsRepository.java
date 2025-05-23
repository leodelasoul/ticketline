package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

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

    /**
     * Finds the upcoming ten news ordered by date, then title.
     *
     * @return the list of news to be previewed
     */
    List<News> findByPublishDateGreaterThanEqualOrderByPublishDateAscTitleAsc(@FutureOrPresent(message = "News date can't be in the past") @NotNull(message = "News date can't be null") LocalDateTime publishDate, Pageable pageable);
}
