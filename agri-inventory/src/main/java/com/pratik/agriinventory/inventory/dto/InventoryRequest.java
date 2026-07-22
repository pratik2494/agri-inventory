package com.pratik.agriinventory.inventory.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long productId;

    @NotNull
    @Min(1)
    private BigDecimal quantity;

    @NotNull
    private String unit;

    private String city;

    private String village;

    private Double latitude;

    private Double longitude;

}	