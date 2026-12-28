package com.smartfarm.irrigation.service;

import com.smartfarm.irrigation.config.ConflictException;
import com.smartfarm.irrigation.config.ResourceNotFoundException;
import com.smartfarm.irrigation.model.Zone;
import com.smartfarm.irrigation.model.dto.ZoneRequest;
import com.smartfarm.irrigation.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for farm zone management.
 */
@Service
public class ZoneService {

    private final ZoneRepository zoneRepository;

    public ZoneService(ZoneRepository zoneRepository) {
        this.zoneRepository = zoneRepository;
    }

    public List<Zone> getAllZones(String search, String soilType, String cropName) {
        return zoneRepository.findAll(search, soilType, cropName);
    }

    public Zone getZoneById(Integer zoneId) {
        return zoneRepository.findById(zoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Farm zone not found with ID: " + zoneId));
    }

    @Transactional
    public Zone createZone(ZoneRequest request) {
        Zone zone = new Zone();
        zone.setZoneName(request.getZoneName().trim());
        zone.setSoilType(request.getSoilType().trim());
        zone.setCropName(request.getCropName().trim());
        return zoneRepository.save(zone);
    }

    @Transactional
    public Zone updateZone(Integer zoneId, ZoneRequest request) {
        getZoneById(zoneId);
        Zone zone = new Zone();
        zone.setZoneName(request.getZoneName().trim());
        zone.setSoilType(request.getSoilType().trim());
        zone.setCropName(request.getCropName().trim());
        return zoneRepository.update(zoneId, zone);
    }

    @Transactional
    public void deleteZone(Integer zoneId) {
        getZoneById(zoneId);
        int dependentValves = zoneRepository.countDependentValves(zoneId);
        int dependentSchedules = zoneRepository.countDependentSchedules(zoneId);
        if (dependentValves > 0 || dependentSchedules > 0) {
            throw new ConflictException(
                    "Cannot delete zone because it has " + dependentValves + " valve(s) and " +
                    dependentSchedules + " irrigation schedule(s). Delete or reassign related records first."
            );
        }
        zoneRepository.deleteById(zoneId);
    }
}
