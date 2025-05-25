package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
     * Finds the upcoming ten news ordered by expiration date, then publish date.
     *
     * @param publishDate probably not needed anymore? WIP
     * @param pageable    pagination, number of items to be retrieved
     * @return the list of news to be previewed
     */
    List<News> findByExpirationDateGreaterThanOrderByExpirationDateAscPublishDateDesc(
        @NotNull(message = "Publish date can't be null") LocalDateTime publishDate,
        Pageable pageable);


    /**
     * Searches the news database and filters them out based on given parameters.
     *
     * @param searchTerm          text search that goes over news title, summary, article and event name
     * @param publishDateAfter    publish date search that filters out the news with publish dates before this date
     * @param expirationDateAfter expiration date search that filters out the news with expiration dates before this date
     * @param pageable            pagination and the number of items per page
     * @return news list that fit the search criteria
     */
    @Query("""
            SELECT n
            FROM News n
            LEFT JOIN n.event e
            WHERE (:searchTerm IS NULL
                   OR LOWER(n.title) LIKE LOWER(CONCAT('%',:searchTerm,'%'))
                   OR LOWER(n.summary) LIKE LOWER(CONCAT('%',:searchTerm,'%'))
                   OR LOWER(n.article) LIKE LOWER(CONCAT('%',:searchTerm,'%'))
                   OR LOWER(e.name) LIKE LOWER(CONCAT('%',:searchTerm,'%')))
              AND (:publishDateAfter IS NULL
                   OR n.publishDate >= :publishDateAfter)
              AND (:expirationDateAfter IS NULL
                   OR n.expirationDate >= :expirationDateAfter)
        """)
    Page<News> searchNewsPage(
        @Param("searchTerm") String searchTerm,
        @Param("publishDateAfter") LocalDateTime publishDateAfter,
        @Param("expirationDateAfter") LocalDateTime expirationDateAfter,
        Pageable pageable
    );
}
