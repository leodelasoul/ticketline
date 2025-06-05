package at.ac.tuwien.sepr.groupphase.backend.service;

import java.util.Set;

public interface ISeenNewsService {

    void markAsSeen(String email, Long newsId);

    Set<Long> getSeenNewsIds(String email);
}
