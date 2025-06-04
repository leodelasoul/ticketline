package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNews;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNewsId;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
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
    public void markAsSeen(String email, Long newsId) {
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
}

