package com.smartfarm.irrigation.service;

import com.smartfarm.irrigation.model.dto.AnalyticsResponse;
import com.smartfarm.irrigation.repository.ScheduleRepository;
import com.smartfarm.irrigation.repository.ValveRepository;
import com.smartfarm.irrigation.repository.ZoneRepository;
import org.springframework.stereotype.Service;

/**
 * Computes analytics strictly from stored MySQL records without fabricated metrics.
 */
@Service
public class AnalyticsService {

    private final ZoneRepository zoneRepository;
    private final ValveRepository valveRepository;
    private final ScheduleRepository scheduleRepository;

    public AnalyticsService(ZoneRepository zoneRepository,
                            ValveRepository valveRepository,
                            ScheduleRepository scheduleRepository) {
        this.zoneRepository = zoneRepository;
        this.valveRepository = valveRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public AnalyticsResponse getAnalyticsData() {
        AnalyticsResponse response = new AnalyticsResponse();
        response.setTotalZones(zoneRepository.countTotalZones());
        response.setTotalValves(valveRepository.countTotalValves());
        response.setActiveValves(valveRepository.countByStatus("ON"));
        response.setInactiveValves(valveRepository.countByStatus("OFF"));
        response.setTotalSchedules(scheduleRepository.countTotalSchedules());
        response.setTotalScheduledMinutes(scheduleRepository.sumTotalDurationMinutes());

        response.setSoilTypeDistribution(zoneRepository.findSoilTypeDistribution());
        response.setZoneScheduleStats(zoneRepository.findZoneScheduleStats());
        response.setDailyScheduleSummaries(scheduleRepository.findDailySummaries());
        response.setMonthlyScheduleSummaries(scheduleRepository.findMonthlySummaries());

        return response;
    }
}
