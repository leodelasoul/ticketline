package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNews;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNewsId;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.ISeenNewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;


@Service
public class SeenNewsService implements ISeenNewsService {
    private final SeenNewsRepository seenNewsRepository;
    private final UserRepository userRepository;
    private final NewsRepository newsRepository;

    @Autowired
    public SeenNewsService(SeenNewsRepository seenNewsRepository, UserRepository userRepository, NewsRepository newsRepository) {
        this.seenNewsRepository = seenNewsRepository;
        this.userRepository = userRepository;
        this.newsRepository = newsRepository;
    }

    @Override
    public void markAsSeen(Long userId, Long newsId) {
        User user = userRepository.findUserById(userId);
        News news = newsRepository.findNewsById(newsId);
        SeenNewsId id = new SeenNewsId(userId, newsId);
        if (seenNewsRepository.findSeenNewsById(id) == null) {
            seenNewsRepository.save(new SeenNews(user, news));
        }
    }

    @Override
    public Set<Long> getSeenNewsIds(Long userId) {
        return seenNewsRepository.findAll()
            .stream()
            .filter(s -> s.getUser().getId().equals(userId))
            .map(s -> s.getNews().getId())
            .collect(Collectors.toSet());
    }
}

