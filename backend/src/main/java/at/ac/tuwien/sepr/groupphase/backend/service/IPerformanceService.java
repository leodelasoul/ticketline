package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;

public interface IPerformanceService {


    ImageDto getImageById(Long id);

}
