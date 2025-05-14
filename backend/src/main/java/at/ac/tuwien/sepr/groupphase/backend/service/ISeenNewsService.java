package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;

import java.util.Set;

public interface ISeenNewsService {

    void markAsSeen(Long userId, Long newsId);

    Set<Long> getSeenNewsIds(Long userId);
}
