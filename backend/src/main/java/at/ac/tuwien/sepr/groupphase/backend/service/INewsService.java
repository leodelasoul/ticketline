package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface INewsService {
    /**
     * Fetches the latest news for a specific user.
     *
     * @param email email of the user we're fetching news for
     * @param pageSize the amount of news on a page
     * @return a list of unseen news for the user to view
     */
    List<NewsListDto> getLatestNewsListDtos(String email, int pageSize);

    /**
     * Creates and persists a new news entry in the system, optionally with an image.
     *
     * @param newsCreateDto the data transfer object containing the details of the news to be created;
     *                      must not be null and must fulfill all validation constraints
     * @param picture       an optional image file to be associated with the news; can be null
     * @return the persisted {@link News} entity with a generated ID and all associated fields
     */
    NewsCreateDto create(NewsCreateDto newsCreateDto, MultipartFile picture);

    /**
     * Fetches the details of a specific news entity.
     *
     * @param id id of the news to be retrieved. This is needed to check if the user has seen the news before.
     * @return details of the news.
     */
    NewsDetailDto getNewsDetailDtoById(long id);

    /**
     * Fetches the image of a specific news entity if it has one.
     *
     * @param id id of the news to query.
     * @return image of the news if it exists.
     */
    byte[] getImageById(Long id);

    /**
     * Deletes the news with the given id (and any SeenNews entries pointing to it).
     *
     * @param id the news id to delete
     */
    void deleteNews(Long id);

    /**
     * Searches through the news and filters them out based on given search parameters.
     *
     * @param searchParameters given search parameters to filter through the news
     * @param pageable         pagination, page index to retrieve, maximum number of items per page and sort order
     * @return a page of {@link NewsListDto} matching the given filters
     */
    Page<NewsListDto> searchNews(NewsSearchDto searchParameters, Pageable pageable);
}
