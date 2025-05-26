package at.ac.tuwien.sepr.groupphase.backend.service;

import java.util.Set;

public interface ISeenNewsService {

    void markAsSeen(Long userId, Long newsId);

    Set<Long> getSeenNewsIds(Long userId);
}
