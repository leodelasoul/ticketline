package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeenNewsDetailDto;
import java.util.List;
import java.util.Set;

public interface ISeenNewsService {

    void markAsSeen(String email, Long newsId);

    Set<Long> getSeenNewsIds(String email);

    List<SeenNewsDetailDto> getSeenNews(String email);

    ImageDto getImageByNewsId(Long newsId);
}
