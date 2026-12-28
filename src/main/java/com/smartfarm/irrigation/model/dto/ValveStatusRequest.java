package com.smartfarm.irrigation.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload for toggling valve status (ON/OFF) in MySQL.
 */
public class ValveStatusRequest {

    @NotBlank(message = "Valve status is required")
    @Pattern(regexp = "^(ON|OFF)$", message = "Valve status must be ON or OFF")
    private String valveStatus;

    public String getValveStatus() {
        return valveStatus;
    }

    public void setValveStatus(String valveStatus) {
        this.valveStatus = valveStatus;
    }
}
