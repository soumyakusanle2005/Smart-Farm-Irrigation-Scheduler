package com.smartfarm.irrigation.service;

import com.smartfarm.irrigation.model.IrrigationSchedule;
import com.smartfarm.irrigation.model.Valve;
import com.smartfarm.irrigation.model.Zone;
import com.smartfarm.irrigation.model.dto.DashboardResponse;
import com.smartfarm.irrigation.repository.FarmLocationRepository;
import com.smartfarm.irrigation.repository.ScheduleRepository;
import com.smartfarm.irrigation.repository.ValveRepository;
import com.smartfarm.irrigation.repository.ZoneRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Aggregates real-time dashboard counts, upcoming schedules, zone statistics,
 * and recent database activities from MySQL.
 */
@Service
public class DashboardService {

    private final ZoneRepository zoneRepository;
    private final ValveRepository valveRepository;
    private final ScheduleRepository scheduleRepository;
    private final FarmLocationRepository farmLocationRepository;

    public DashboardService(ZoneRepository zoneRepository,
                            ValveRepository valveRepository,
                            ScheduleRepository scheduleRepository,
                            FarmLocationRepository farmLocationRepository) {
        this.zoneRepository = zoneRepository;
        this.valveRepository = valveRepository;
        this.scheduleRepository = scheduleRepository;
        this.farmLocationRepository = farmLocationRepository;
    }

    public DashboardResponse getDashboardData(Integer userId) {
        DashboardResponse response = new DashboardResponse();

        response.setTotalZones(zoneRepository.countTotalZones());
        response.setTotalValves(valveRepository.countTotalValves());
        response.setActiveValves(valveRepository.countByStatus("ON"));
        response.setInactiveValves(valveRepository.countByStatus("OFF"));
        response.setTotalSchedules(scheduleRepository.countTotalSchedules());
        response.setTodaySchedules(scheduleRepository.countTodaySchedules());

        farmLocationRepository.findLatestByUserId(userId)
                .ifPresent(response::setFarmLocation);

        response.setUpcomingSchedules(scheduleRepository.findUpcomingSchedules(6));
        response.setZoneStatistics(zoneRepository.findDashboardZoneStatistics());
        response.setRecentActivities(buildRecentActivities(userId));

        return response;
    }

    private List<DashboardResponse.ActivityItem> buildRecentActivities(Integer userId) {
        List<DashboardResponse.ActivityItem> activities = new ArrayList<>();

        List<IrrigationSchedule> recentSchedules = scheduleRepository.findRecentSchedules(3);
        for (IrrigationSchedule s : recentSchedules) {
            activities.add(new DashboardResponse.ActivityItem(
                    "Schedule",
                    "Irrigation scheduled for " + s.getZoneName(),
                    "Valve: " + s.getValveName() + " | " + s.getScheduleDate() + " at " + s.getStartTime() + " (" + s.getDuration() + " min)",
                    "Schedule #" + s.getScheduleId()
            ));
        }

        List<Valve> recentValves = valveRepository.findAll(null, null, null);
        for (int i = 0; i < Math.min(2, recentValves.size()); i++) {
            Valve v = recentValves.get(i);
            activities.add(new DashboardResponse.ActivityItem(
                    "Valve",
                    v.getValveName() + " (" + v.getZoneName() + ")",
                    "Current database status: " + v.getValveStatus(),
                    v.getValveStatus()
            ));
        }

        List<Zone> recentZones = zoneRepository.findAll(null, null, null);
        for (int i = 0; i < Math.min(2, recentZones.size()); i++) {
            Zone z = recentZones.get(i);
            activities.add(new DashboardResponse.ActivityItem(
                    "Zone",
                    "Farm Zone: " + z.getZoneName(),
                    "Crop: " + z.getCropName() + " | Soil: " + z.getSoilType(),
                    "Zone #" + z.getZoneId()
            ));
        }

        farmLocationRepository.findLatestByUserId(userId).ifPresent(loc ->
                activities.add(new DashboardResponse.ActivityItem(
                        "Location",
                        "Farm location saved: " + loc.getLocationName(),
                        "Coordinates: " + loc.getLatitude() + ", " + loc.getLongitude(),
                        "Saved"
                ))
        );

        return activities;
    }
}
