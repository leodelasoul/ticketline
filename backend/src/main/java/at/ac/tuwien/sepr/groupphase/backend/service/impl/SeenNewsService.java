package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNews;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNewsId;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.NewsMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.ISeenNewsService;
import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SeenNewsService implements ISeenNewsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final SeenNewsRepository seenNewsRepository;
    private final UserRepository userRepository;
    private final NewsRepository newsRepository;
    private final NewsMapper newsMapper;

    @Autowired
    public SeenNewsService(SeenNewsRepository seenNewsRepository, UserRepository userRepository, NewsRepository newsRepository, NewsMapper newsMapper) {
        this.seenNewsRepository = seenNewsRepository;
        this.userRepository = userRepository;
        this.newsRepository = newsRepository;
        this.newsMapper = newsMapper;
    }

    @Override
    public void markAsSeen(String email, Long newsId) {
        LOGGER.debug("Marking as seen: newsID {} with email {}", newsId, email);
        User user = userRepository.findUserByEmail(email);
        if (user == null) {
            throw new NotFoundException("User not found");
        }
        News news = newsRepository.findNewsById(newsId);
        if (news == null) {
            throw new NotFoundException("News not found");
        }
        SeenNewsId id = new SeenNewsId(user.getId(), newsId);
        if (seenNewsRepository.findSeenNewsById(id) == null) {
            seenNewsRepository.save(new SeenNews(user, news));
        }
    }

    @Override
    public Set<Long> getSeenNewsIds(String email) {
        LOGGER.debug("Getting seen news ids for email {}", email);
        User user = userRepository.findUserByEmail(email);
        if (user == null) {
            throw new NotFoundException("User not found");
        }
        return seenNewsRepository.findAll()
            .stream()
            .filter(s -> s.getUser().getId().equals(user.getId()))
            .map(s -> s.getNews().getId())
            .collect(Collectors.toSet());
    }

    @Override
    public List<NewsDetailDto> getSeenNews(String email) {
        LOGGER.debug("Fetching seen news for user with email: {}", email);

        User user = userRepository.findUserByEmail(email);
        if (user == null) {
            throw new NotFoundException("User not found");
        }

        return seenNewsRepository.findByUserOrderByNews_ExpirationDateDesc(user)
            .stream()
            .filter(s -> s.getUser().getId().equals(user.getId()))
            .map(SeenNews::getNews)
            .map(news -> {
                NewsDetailDto dto = newsMapper.toNewsDetailDto(news);
                if (news.getImage() != null) {
                    dto.setImage("/api/v1/news/image/" + news.getId());
                }
                return dto;
            })
            .collect(Collectors.toList());
    }

    @Override
    public ImageDto getImageByNewsId(Long newsId) {
        LOGGER.debug("Retrieving image for news ID {}", newsId);
        News news = newsRepository.findById(newsId)
            .orElseThrow(() -> new NotFoundException("News not found"));

        return ImageDto.builder()
            .image(news.getImage())
            .mimeType(news.getMimeType() != null ? news.getMimeType() : "image/jpeg")
            .build();
    }
}

