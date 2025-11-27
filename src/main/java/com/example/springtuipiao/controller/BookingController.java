package com.example.springtuipiao.controller;

import com.example.springtuipiao.pojo.*;
import com.example.springtuipiao.service.FlightBookingService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/")
public class BookingController {

	private static final Logger logger = LoggerFactory.getLogger(BookingController.class);

	private final FlightBookingService flightBookingService;

	public BookingController(FlightBookingService flightBookingService) {
		this.flightBookingService = flightBookingService;
	}

	@RequestMapping("/")
	public String index() {
		return "index";
	}

	/**
	 * 获取所有预订列表
	 */
	@RequestMapping("/api/bookings")
	@ResponseBody
	public List<BookingDetails> getBookings() {
		return flightBookingService.getBookings();
	}

	/**
	 * 创建新的航班预订
	 */
	@PostMapping("/api/bookings/create")
	@ResponseBody
	public ResponseEntity<ApiResponse<BookingDetails>> createBooking(@Valid @RequestBody CreateBookingRequest request) {
		logger.info("创建预订请求 - 乘客: {}, 航线: {}→{}, 日期: {}",
				request.getPassengerName(), request.getDepartureCity(),
				request.getArrivalCity(), request.getDepartureDate());

		try {
			BookingDetails bookingDetails = flightBookingService.createBooking(request);
			logger.info("预订创建成功 - 预订号: {}", bookingDetails.getBookingNumber());
			return ResponseEntity.ok(ApiResponse.success("预订创建成功", bookingDetails));
		} catch (Exception e) {
			logger.error("创建预订失败", e);
			return ResponseEntity.badRequest()
					.body(ApiResponse.error("CREATE_BOOKING_FAILED", e.getMessage()));
		}
	}

	/**
	 * 根据乘客姓名搜索预订
	 */
	@GetMapping("/api/bookings/search")
	@ResponseBody
	public ResponseEntity<ApiResponse<List<BookingDetails>>> searchBookings(
			@RequestParam String passengerName) {
		logger.info("搜索预订请求 - 乘客姓名: {}", passengerName);

		try {
			List<BookingDetails> bookings = flightBookingService.searchBookingsByPassengerName(passengerName);
			logger.info("搜索到 {} 条预订记录 - 乘客: {}", bookings.size(), passengerName);
			return ResponseEntity.ok(ApiResponse.success(bookings));
		} catch (Exception e) {
			logger.error("搜索预订失败", e);
			return ResponseEntity.badRequest()
					.body(ApiResponse.error("SEARCH_BOOKINGS_FAILED", e.getMessage()));
		}
	}

	/**
	 * 获取预订详情
	 */
	@GetMapping("/api/bookings/details")
	@ResponseBody
	public ResponseEntity<ApiResponse<BookingDetails>> getBookingDetails(
			@RequestParam String bookingNumber,
			@RequestParam String passengerName) {
		logger.info("获取预订详情 - 预订号: {}, 乘客: {}", bookingNumber, passengerName);

		try {
			BookingDetails bookingDetails = flightBookingService.getBookingDetails(bookingNumber, passengerName);
			return ResponseEntity.ok(ApiResponse.success(bookingDetails));
		} catch (Exception e) {
			logger.error("获取预订详情失败", e);
			return ResponseEntity.badRequest()
					.body(ApiResponse.error("GET_BOOKING_DETAILS_FAILED", e.getMessage()));
		}
	}

	/**
	 * 取消预订
	 */
	@PostMapping("/api/bookings/cancel")
	@ResponseBody
	public ResponseEntity<ApiResponse<String>> cancelBooking(@Valid @RequestBody CancelBookingRequest request) {
		logger.info("取消预订请求 - 预订号: {}, 乘客: {}", request.getBookingNumber(), request.getName());

		try {
			String result = flightBookingService.cancelBooking(request.getBookingNumber(), request.getName());
			return ResponseEntity.ok(ApiResponse.success(result));
		} catch (Exception e) {
			logger.error("取消预订失败", e);
			return ResponseEntity.badRequest()
					.body(ApiResponse.error("CANCEL_BOOKING_FAILED", e.getMessage()));
		}
	}

	/**
	 * 修改预订日期
	 */
	@PostMapping("/api/bookings/change")
	@ResponseBody
	public ResponseEntity<ApiResponse<String>> changeBooking(@Valid @RequestBody ChangeBookingDatesRequest request) {
		logger.info("修改预订请求 - 预订号: {}, 新日期: {}, 新航线: {}→{}",
				request.getBookingNumber(), request.getDate(),
				request.getFrom(), request.getTo());

		try {
			String result = flightBookingService.changeBooking(
					request.getBookingNumber(),
					request.getName(),
					request.getDate(),
					request.getFrom(),
					request.getTo()
			);
			return ResponseEntity.ok(ApiResponse.success(result));
		} catch (Exception e) {
			logger.error("修改预订失败", e);
			return ResponseEntity.badRequest()
					.body(ApiResponse.error("CHANGE_BOOKING_FAILED", e.getMessage()));
		}
	}
}