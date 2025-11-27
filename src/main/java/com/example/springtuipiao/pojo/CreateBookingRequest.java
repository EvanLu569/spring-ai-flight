package com.example.springtuipiao.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateBookingRequest {

    @NotBlank(message = "乘客姓名不能为空")
    private String passengerName;

    @NotNull(message = "出发日期不能为空")
    private LocalDate departureDate;

    @NotBlank(message = "出发城市不能为空")
    private String departureCity;

    @NotBlank(message = "到达城市不能为空")
    private String arrivalCity;

    @NotNull(message = "舱位等级不能为空")
    private BookingClass bookingClass;

    private String status;
}