package com.demo.application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShipOrderCmd {
    @NotBlank(message = "orderId cannot be blank")
    private String orderId;
}
