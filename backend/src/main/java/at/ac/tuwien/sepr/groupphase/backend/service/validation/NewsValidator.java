package at.ac.tuwien.sepr.groupphase.backend.service.validation;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.service.INewsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;

@Component
public class NewsValidator {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final INewsService newsService;

    @Autowired
    public NewsValidator(INewsService newsService) {
        this.newsService = newsService;
    }

    public void validateExists(Long newsId) {
        LOG.trace("validateExists({})", newsId);
        NewsDetailDto news = newsService.getNewsDetailDtoById(newsId);
        if (news == null) {
            throw new NotFoundException("News with id " + newsId + " not found");
        }
    }
}
