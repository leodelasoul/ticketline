package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;

import java.util.List;

public interface INewsService {
    /**
     * Fetches the latest n amount of news.
     *
     * @param count n amount of news to be delivered
     * @return the N most recent news, ordered descending by publishDate
     */
    List<NewsListDto> getLatestNewsListDtos(int count);

    NewsDetailDto getNewsDetailDtoById(long id);
}
