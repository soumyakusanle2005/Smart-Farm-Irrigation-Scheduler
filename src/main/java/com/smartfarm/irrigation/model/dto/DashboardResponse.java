package com.smartfarm.irrigation.model.dto;

import com.smartfarm.irrigation.model.IrrigationSchedule;
import com.smartfarm.irrigation.model.UserFarmLocation;

import java.util.List;

/**
 * Aggregated dashboard response backed by actual MySQL queries.
 */
public class DashboardResponse {

    private int totalZones;
    private int totalValves;
    private int activeValves;
    private int inactiveValves;
    private int totalSchedules;
    private int todaySchedules;
    private UserFarmLocation farmLocation;
    private List<IrrigationSchedule> upcomingSchedules;
    private List<ZoneStat> zoneStatistics;
    private List<ActivityItem> recentActivities;

    public static class ZoneStat {
        private Integer zoneId;
        private String zoneName;
        private String soilType;
        private String cropName;
        private int valveCount;
        private int activeValveCount;
        private int scheduleCount;

        public Integer getZoneId() {
            return zoneId;
        }

        public void setZoneId(Integer zoneId) {
            this.zoneId = zoneId;
        }

        public String getZoneName() {
            return zoneName;
        }

        public void setZoneName(String zoneName) {
            this.zoneName = zoneName;
        }

        public String getSoilType() {
            return soilType;
        }

        public void setSoilType(String soilType) {
            this.soilType = soilType;
        }

        public String getCropName() {
            return cropName;
        }

        public void setCropName(String cropName) {
            this.cropName = cropName;
        }

        public int getValveCount() {
            return valveCount;
        }

        public void setValveCount(int valveCount) {
            this.valveCount = valveCount;
        }

        public int getActiveValveCount() {
            return activeValveCount;
        }

        public void setActiveValveCount(int activeValveCount) {
            this.activeValveCount = activeValveCount;
        }

        public int getScheduleCount() {
            return scheduleCount;
        }

        public void setScheduleCount(int scheduleCount) {
            this.scheduleCount = scheduleCount;
        }
    }

    public static class ActivityItem {
        private String category;
        private String title;
        private String detail;
        private String badge;

        public ActivityItem() {
        }

        public ActivityItem(String category, String title, String detail, String badge) {
            this.category = category;
            this.title = title;
            this.detail = detail;
            this.badge = badge;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDetail() {
            return detail;
        }

        public void setDetail(String detail) {
            this.detail = detail;
        }

        public String getBadge() {
            return badge;
        }

        public void setBadge(String badge) {
            this.badge = badge;
        }
    }

    public int getTotalZones() {
        return totalZones;
    }

    public void setTotalZones(int totalZones) {
        this.totalZones = totalZones;
    }

    public int getTotalValves() {
        return totalValves;
    }

    public void setTotalValves(int totalValves) {
        this.totalValves = totalValves;
    }

    public int getActiveValves() {
        return activeValves;
    }

    public void setActiveValves(int activeValves) {
        this.activeValves = activeValves;
    }

    public int getInactiveValves() {
        return inactiveValves;
    }

    public void setInactiveValves(int inactiveValves) {
        this.inactiveValves = inactiveValves;
    }

    public int getTotalSchedules() {
        return totalSchedules;
    }

    public void setTotalSchedules(int totalSchedules) {
        this.totalSchedules = totalSchedules;
    }

    public int getTodaySchedules() {
        return todaySchedules;
    }

    public void setTodaySchedules(int todaySchedules) {
        this.todaySchedules = todaySchedules;
    }

    public UserFarmLocation getFarmLocation() {
        return farmLocation;
    }

    public void setFarmLocation(UserFarmLocation farmLocation) {
        this.farmLocation = farmLocation;
    }

    public List<IrrigationSchedule> getUpcomingSchedules() {
        return upcomingSchedules;
    }

    public void setUpcomingSchedules(List<IrrigationSchedule> upcomingSchedules) {
        this.upcomingSchedules = upcomingSchedules;
    }

    public List<ZoneStat> getZoneStatistics() {
        return zoneStatistics;
    }

    public void setZoneStatistics(List<ZoneStat> zoneStatistics) {
        this.zoneStatistics = zoneStatistics;
    }

    public List<ActivityItem> getRecentActivities() {
        return recentActivities;
    }

    public void setRecentActivities(List<ActivityItem> recentActivities) {
        this.recentActivities = recentActivities;
    }
}
