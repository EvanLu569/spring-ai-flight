package com.example.springtuipiao.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 预订详情响应DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingDetails {
    private String bookingNumber;
    private String customerName;  // 注意：这里应该是 customerName
    private LocalDate flightDate;
    private BookingStatus bookingStatus;
    private String departureCity;
    private String arrivalCity;
    private String seatClass;

    // 添加一个便捷的 getter 方法用于获取乘客姓名
    public String getPassengerName() {
        return this.customerName;
    }
}