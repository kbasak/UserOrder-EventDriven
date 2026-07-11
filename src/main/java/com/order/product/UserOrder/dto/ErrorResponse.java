package com.order.product.UserOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@Schema(description = "Error response returned when a request fails")
public class ErrorResponse {

    @Schema(description = "Error message", example = "Invalid request")
    private String message;

    @Schema(description = "Time when the error occurred", example = "2026-07-10T10:30:00")
    private LocalDateTime timestamp;
}
