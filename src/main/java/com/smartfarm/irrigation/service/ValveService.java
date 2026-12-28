package com.smartfarm.irrigation.service;

import com.smartfarm.irrigation.config.BadRequestException;
import com.smartfarm.irrigation.config.ConflictException;
import com.smartfarm.irrigation.config.ResourceNotFoundException;
import com.smartfarm.irrigation.model.Valve;
import com.smartfarm.irrigation.model.dto.ValveRequest;
import com.smartfarm.irrigation.repository.ValveRepository;
import com.smartfarm.irrigation.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for water valve management (database status only).
 */
@Service
public class ValveService {

    private final ValveRepository valveRepository;
    private final ZoneRepository zoneRepository;

    public ValveService(ValveRepository valveRepository, ZoneRepository zoneRepository) {
        this.valveRepository = valveRepository;
        this.zoneRepository = zoneRepository;
    }

    public List<Valve> getAllValves(Integer zoneId, String status, String search) {
        return valveRepository.findAll(zoneId, status, search);
    }

    public Valve getValveById(Integer valveId) {
        return valveRepository.findById(valveId)
                .orElseThrow(() -> new ResourceNotFoundException("Water valve not found with ID: " + valveId));
    }

    @Transactional
    public Valve createValve(ValveRequest request) {
        validateZoneExists(request.getZoneId());
        Valve valve = new Valve();
        valve.setZoneId(request.getZoneId());
        valve.setValveName(request.getValveName().trim());
        valve.setValveStatus(normalizeStatus(request.getValveStatus()));
        return valveRepository.save(valve);
    }

    @Transactional
    public Valve updateValve(Integer valveId, ValveRequest request) {
        Valve existing = getValveById(valveId);
        validateZoneExists(request.getZoneId());
        if (!existing.getZoneId().equals(request.getZoneId())) {
            int dependentSchedules = valveRepository.countDependentSchedules(valveId);
            if (dependentSchedules > 0) {
                throw new ConflictException(
                        "Cannot move valve to another zone because it is linked to " + dependentSchedules +
                        " irrigation schedule(s). Update or remove those schedules first."
                );
            }
        }
        Valve valve = new Valve();
        valve.setZoneId(request.getZoneId());
        valve.setValveName(request.getValveName().trim());
        valve.setValveStatus(normalizeStatus(request.getValveStatus()));
        return valveRepository.update(valveId, valve);
    }

    @Transactional
    public Valve updateValveStatus(Integer valveId, String status) {
        getValveById(valveId);
        return valveRepository.updateStatus(valveId, normalizeStatus(status));
    }

    @Transactional
    public void deleteValve(Integer valveId) {
        getValveById(valveId);
        int dependentSchedules = valveRepository.countDependentSchedules(valveId);
        if (dependentSchedules > 0) {
            throw new ConflictException(
                    "Cannot delete valve because it is linked to " + dependentSchedules +
                    " irrigation schedule(s). Remove those schedules first."
            );
        }
        valveRepository.deleteById(valveId);
    }

    private void validateZoneExists(Integer zoneId) {
        if (!zoneRepository.existsById(zoneId)) {
            throw new BadRequestException("Selected farm zone does not exist (Zone ID: " + zoneId + ").");
        }
    }

    private String normalizeStatus(String status) {
        if (status == null) {
            throw new BadRequestException("Valve status must be ON or OFF.");
        }
        String upper = status.trim().toUpperCase();
        if (!"ON".equals(upper) && !"OFF".equals(upper)) {
            throw new BadRequestException("Valve status must be ON or OFF.");
        }
        return upper;
    }
}
