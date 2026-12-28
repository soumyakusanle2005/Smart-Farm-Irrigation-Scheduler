package com.smartfarm.irrigation.service;

import com.smartfarm.irrigation.config.BadRequestException;
import com.smartfarm.irrigation.config.ResourceNotFoundException;
import com.smartfarm.irrigation.model.IrrigationSchedule;
import com.smartfarm.irrigation.model.Valve;
import com.smartfarm.irrigation.model.dto.ScheduleRequest;
import com.smartfarm.irrigation.repository.ScheduleRepository;
import com.smartfarm.irrigation.repository.ValveRepository;
import com.smartfarm.irrigation.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Business logic and validation for irrigation schedules.
 */
@Service
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final ZoneRepository zoneRepository;
    private final ValveRepository valveRepository;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           ZoneRepository zoneRepository,
                           ValveRepository valveRepository) {
        this.scheduleRepository = scheduleRepository;
        this.zoneRepository = zoneRepository;
        this.valveRepository = valveRepository;
    }

    public List<IrrigationSchedule> getSchedules(LocalDate date,
                                                   Integer zoneId,
                                                   Integer valveId,
                                                   String search,
                                                   String scope) {
        return scheduleRepository.findAll(date, zoneId, valveId, search, scope);
    }

    public IrrigationSchedule getScheduleById(Integer scheduleId) {
        return scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Irrigation schedule not found with ID: " + scheduleId));
    }

    @Transactional
    public IrrigationSchedule createSchedule(ScheduleRequest request) {
        validateScheduleRequest(request);
        IrrigationSchedule schedule = toEntity(request);
        return scheduleRepository.save(schedule);
    }

    @Transactional
    public IrrigationSchedule updateSchedule(Integer scheduleId, ScheduleRequest request) {
        getScheduleById(scheduleId);
        validateScheduleRequest(request);
        IrrigationSchedule schedule = toEntity(request);
        return scheduleRepository.update(scheduleId, schedule);
    }

    @Transactional
    public void deleteSchedule(Integer scheduleId) {
        getScheduleById(scheduleId);
        scheduleRepository.deleteById(scheduleId);
    }

    private void validateScheduleRequest(ScheduleRequest request) {
        if (request.getZoneId() == null || request.getValveId() == null) {
            throw new BadRequestException("Farm zone and water valve are required.");
        }
        if (request.getDuration() == null || request.getDuration() <= 0) {
            throw new BadRequestException("Duration must be greater than zero minutes.");
        }
        if (request.getScheduleDate() == null || request.getStartTime() == null) {
            throw new BadRequestException("Schedule date and start time are required.");
        }
        if (!zoneRepository.existsById(request.getZoneId())) {
            throw new BadRequestException("Selected farm zone does not exist (Zone ID: " + request.getZoneId() + ").");
        }

        Valve valve = valveRepository.findById(request.getValveId())
                .orElseThrow(() -> new BadRequestException("Selected water valve does not exist (Valve ID: " + request.getValveId() + ")."));

        if (!valve.getZoneId().equals(request.getZoneId())) {
            throw new BadRequestException("The selected valve (" + valve.getValveName() +
                    ") does not belong to the selected farm zone.");
        }
    }

    private IrrigationSchedule toEntity(ScheduleRequest request) {
        IrrigationSchedule schedule = new IrrigationSchedule();
        schedule.setZoneId(request.getZoneId());
        schedule.setValveId(request.getValveId());
        schedule.setStartTime(request.getStartTime());
        schedule.setDuration(request.getDuration());
        schedule.setScheduleDate(request.getScheduleDate());
        return schedule;
    }
}
