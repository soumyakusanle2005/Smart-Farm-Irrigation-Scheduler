package com.smartfarm.irrigation.service;

import com.smartfarm.irrigation.config.ResourceNotFoundException;
import com.smartfarm.irrigation.model.UserFarmLocation;
import com.smartfarm.irrigation.model.dto.LocationRequest;
import com.smartfarm.irrigation.repository.FarmLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for user-selected farm locations stored in user_farm_locations.
 */
@Service
public class FarmLocationService {

    private final FarmLocationRepository farmLocationRepository;

    public FarmLocationService(FarmLocationRepository farmLocationRepository) {
        this.farmLocationRepository = farmLocationRepository;
    }

    public List<UserFarmLocation> getUserLocations(Integer userId) {
        return farmLocationRepository.findByUserId(userId);
    }

    public Optional<UserFarmLocation> getLatestLocation(Integer userId) {
        return farmLocationRepository.findLatestByUserId(userId);
    }

    @Transactional
    public UserFarmLocation saveLocation(Integer userId, LocationRequest request) {
        UserFarmLocation location = new UserFarmLocation();
        location.setUserId(userId);
        location.setLocationName(request.getLocationName().trim());
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        return farmLocationRepository.save(location);
    }

    @Transactional
    public UserFarmLocation updateLocation(Integer locationId, Integer userId, LocationRequest request) {
        farmLocationRepository.findByIdAndUserId(locationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved farm location not found."));

        UserFarmLocation location = new UserFarmLocation();
        location.setLocationName(request.getLocationName().trim());
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        return farmLocationRepository.update(locationId, userId, location);
    }

    @Transactional
    public void deleteLocation(Integer locationId, Integer userId) {
        farmLocationRepository.findByIdAndUserId(locationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved farm location not found."));
        farmLocationRepository.deleteByIdAndUserId(locationId, userId);
    }
}
