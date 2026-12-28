package com.smartfarm.irrigation.model;

/**
 * Domain model representing a farm irrigation zone in the zones table.
 */
public class Zone {

    private Integer zoneId;
    private String zoneName;
    private String soilType;
    private String cropName;
    private Integer valveCount;
    private Integer scheduleCount;

    public Zone() {
    }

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

    public Integer getValveCount() {
        return valveCount;
    }

    public void setValveCount(Integer valveCount) {
        this.valveCount = valveCount;
    }

    public Integer getScheduleCount() {
        return scheduleCount;
    }

    public void setScheduleCount(Integer scheduleCount) {
        this.scheduleCount = scheduleCount;
    }
}
