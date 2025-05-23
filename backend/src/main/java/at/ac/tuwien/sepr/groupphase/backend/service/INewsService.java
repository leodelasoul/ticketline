package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import org.springframework.web.multipart.MultipartFile;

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

  /**
   * Creates and persists a new news entry in the system, optionally with an image.
   *
   * @param newsCreateDto the data transfer object containing the details of the news to be created;
   *                      must not be null and must fulfill all validation constraints
   * @param picture       an optional image file to be associated with the news; can be null
   * @return the persisted {@link News} entity with a generated ID and all associated fields
   */
  NewsCreateDto create(NewsCreateDto newsCreateDto, MultipartFile picture);
}
