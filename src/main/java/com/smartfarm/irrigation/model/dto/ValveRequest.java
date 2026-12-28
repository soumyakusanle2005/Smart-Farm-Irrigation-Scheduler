package com.smartfarm.irrigation.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating a water valve.
 */
public class ValveRequest {

    @NotNull(message = "Zone ID is required")
    private Integer zoneId;

    @NotBlank(message = "Valve name is required")
    @Size(max = 100, message = "Valve name must not exceed 100 characters")
    private String valveName;

    @NotBlank(message = "Valve status is required")
    @Pattern(regexp = "^(ON|OFF)$", message = "Valve status must be ON or OFF")
    private String valveStatus;

    public Integer getZoneId() {
        return zoneId;
    }

    public void setZoneId(Integer zoneId) {
        this.zoneId = zoneId;
    }

    public String getValveName() {
        return valveName;
    }

    public void setValveName(String valveName) {
        this.valveName = valveName;
    }

    public String getValveStatus() {
        return valveStatus;
    }

    public void setValveStatus(String valveStatus) {
        this.valveStatus = valveStatus;
    }
}
