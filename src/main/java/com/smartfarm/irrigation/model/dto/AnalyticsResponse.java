package com.smartfarm.irrigation.model.dto;

import java.util.List;

/**
 * Aggregated analytics data computed strictly from MySQL records.
 */
public class AnalyticsResponse {

    private int totalZones;
    private int totalValves;
    private int activeValves;
    private int inactiveValves;
    private int totalSchedules;
    private int totalScheduledMinutes;
    private List<LabelCountItem> soilTypeDistribution;
    private List<ZoneScheduleStat> zoneScheduleStats;
    private List<DailySummary> dailyScheduleSummaries;
    private List<MonthlySummary> monthlyScheduleSummaries;

    public static class LabelCountItem {
        private String label;
        private int count;

        public LabelCountItem() {
        }

        public LabelCountItem(String label, int count) {
            this.label = label;
            this.count = count;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    public static class ZoneScheduleStat {
        private Integer zoneId;
        private String zoneName;
        private String cropName;
        private int valveCount;
        private int scheduleCount;
        private int totalDurationMinutes;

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

        public int getScheduleCount() {
            return scheduleCount;
        }

        public void setScheduleCount(int scheduleCount) {
            this.scheduleCount = scheduleCount;
        }

        public int getTotalDurationMinutes() {
            return totalDurationMinutes;
        }

        public void setTotalDurationMinutes(int totalDurationMinutes) {
            this.totalDurationMinutes = totalDurationMinutes;
        }
    }

    public static class DailySummary {
        private String scheduleDate;
        private int scheduleCount;
        private int totalDurationMinutes;

        public String getScheduleDate() {
            return scheduleDate;
        }

        public void setScheduleDate(String scheduleDate) {
            this.scheduleDate = scheduleDate;
        }

        public int getScheduleCount() {
            return scheduleCount;
        }

        public void setScheduleCount(int scheduleCount) {
            this.scheduleCount = scheduleCount;
        }

        public int getTotalDurationMinutes() {
            return totalDurationMinutes;
        }

        public void setTotalDurationMinutes(int totalDurationMinutes) {
            this.totalDurationMinutes = totalDurationMinutes;
        }
    }

    public static class MonthlySummary {
        private String scheduleMonth;
        private int scheduleCount;
        private int totalDurationMinutes;

        public String getScheduleMonth() {
            return scheduleMonth;
        }

        public void setScheduleMonth(String scheduleMonth) {
            this.scheduleMonth = scheduleMonth;
        }

        public int getScheduleCount() {
            return scheduleCount;
        }

        public void setScheduleCount(int scheduleCount) {
            this.scheduleCount = scheduleCount;
        }

        public int getTotalDurationMinutes() {
            return totalDurationMinutes;
        }

        public void setTotalDurationMinutes(int totalDurationMinutes) {
            this.totalDurationMinutes = totalDurationMinutes;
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

    public int getTotalScheduledMinutes() {
        return totalScheduledMinutes;
    }

    public void setTotalScheduledMinutes(int totalScheduledMinutes) {
        this.totalScheduledMinutes = totalScheduledMinutes;
    }

    public List<LabelCountItem> getSoilTypeDistribution() {
        return soilTypeDistribution;
    }

    public void setSoilTypeDistribution(List<LabelCountItem> soilTypeDistribution) {
        this.soilTypeDistribution = soilTypeDistribution;
    }

    public List<ZoneScheduleStat> getZoneScheduleStats() {
        return zoneScheduleStats;
    }

    public void setZoneScheduleStats(List<ZoneScheduleStat> zoneScheduleStats) {
        this.zoneScheduleStats = zoneScheduleStats;
    }

    public List<DailySummary> getDailyScheduleSummaries() {
        return dailyScheduleSummaries;
    }

    public void setDailyScheduleSummaries(List<DailySummary> dailyScheduleSummaries) {
        this.dailyScheduleSummaries = dailyScheduleSummaries;
    }

    public List<MonthlySummary> getMonthlyScheduleSummaries() {
        return monthlyScheduleSummaries;
    }

    public void setMonthlyScheduleSummaries(List<MonthlySummary> monthlyScheduleSummaries) {
        this.monthlyScheduleSummaries = monthlyScheduleSummaries;
    }
}
