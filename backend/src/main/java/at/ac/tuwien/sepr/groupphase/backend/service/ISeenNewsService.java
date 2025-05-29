package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeenNewsDetailDto;
import java.util.List;
import java.util.Set;

public interface ISeenNewsService {

    void markAsSeen(String email, Long newsId);

    Set<Long> getSeenNewsIds(String email);

    /**
    * Retrieves a list of news articles that have already been seen by the user.
    *
    * @param email the email address of the user
    * @return a list of {@link SeenNewsDetailDto} representing the seen news articles
    */
    List<SeenNewsDetailDto> getSeenNews(String email);

    /**
    * Retrieves the image associated with a specific news item.
    *
    * @param newsId the ID of the news item
    * @return an {@link ImageDto} containing the image byte array and MIME type
    */
    ImageDto getImageByNewsId(Long newsId);
}
