package com.example.springtuipiao.service;

import com.example.springtuipiao.pojo.BookingDetails;
import com.example.springtuipiao.pojo.BookingDetailsRequest;
import com.example.springtuipiao.pojo.CancelBookingRequest;
import com.example.springtuipiao.pojo.ChangeBookingDatesRequest;
import com.example.springtuipiao.pojo.CreateBookingRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
public class BookingTools {

	private static final Logger logger = LoggerFactory.getLogger(BookingTools.class);

	@Autowired
	private FlightBookingService flightBookingService;

	/**
	 * 获取机票预订详细信息
	 */
	@Tool(description = "获取机票预定详细信息")
	public BookingDetails getBookingDetails(BookingDetailsRequest bookingDetailsRequest) {
		logger.info("AI调用获取预订详情 - 预订号: {}, 姓名: {}",
				bookingDetailsRequest.getBookingNumber(),
				bookingDetailsRequest.getName());

		try {
			BookingDetails bookingDetails = flightBookingService.getBookingDetails(
					bookingDetailsRequest.getBookingNumber(),
					bookingDetailsRequest.getName()
			);

			logger.info("成功获取预订详情 - 预订号: {}", bookingDetailsRequest.getBookingNumber());
			return bookingDetails;

		} catch (Exception e) {
			logger.error("获取预订详情失败 - 预订号: {}, 错误: {}",
					bookingDetailsRequest.getBookingNumber(), e.getMessage());
			throw new RuntimeException("获取预订信息失败: " + e.getMessage());
		}
	}

	/**
	 * 修改机票预订日期
	 */
	@Tool(description = "修改机票预定日期")
	public String changeBooking(ChangeBookingDatesRequest request) {
		logger.info("AI调用修改预订 - 预订号: {}, 新日期: {}, 新航线: {}→{}",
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

			logger.info("成功修改预订 - 预订号: {}", request.getBookingNumber());
			return result;

		} catch (Exception e) {
			logger.error("修改预订失败 - 预订号: {}, 错误: {}",
					request.getBookingNumber(), e.getMessage());
			return "修改失败: " + e.getMessage();
		}
	}

	/**
	 * 取消机票预订
	 */
	@Tool(description = "取消机票预定")
	public String cancelBooking(CancelBookingRequest request) {
		logger.info("AI调用取消预订 - 预订号: {}, 姓名: {}",
				request.getBookingNumber(), request.getName());

		try {
			String result = flightBookingService.cancelBooking(
					request.getBookingNumber(),
					request.getName()
			);

			logger.info("成功取消预订 - 预订号: {}", request.getBookingNumber());
			return result;

		} catch (Exception e) {
			logger.error("取消预订失败 - 预订号: {}, 错误: {}",
					request.getBookingNumber(), e.getMessage());
			return "取消失败: " + e.getMessage();
		}
	}

	/**
	 * 创建新的航班预订
	 */
	@Tool(description = "创建新的航班预订")
	public BookingDetails createBooking(CreateBookingRequest request) {
		logger.info("AI调用创建预订 - 乘客: {}, 航线: {}→{}, 舱位: {}",
				request.getPassengerName(), request.getDepartureCity(),
				request.getArrivalCity(), request.getBookingClass());

		try {
			BookingDetails bookingDetails = flightBookingService.createBooking(request);

			logger.info("AI成功创建预订 - 预订号: {}, 乘客: {}",
					bookingDetails.getBookingNumber(), bookingDetails.getPassengerName());
			return bookingDetails;

		} catch (Exception e) {
			logger.error("AI创建预订失败 - 乘客: {}, 错误: {}",
					request.getPassengerName(), e.getMessage());
			throw new RuntimeException("创建预订失败: " + e.getMessage());
		}
	}

	/**
	 * 搜索乘客的预订记录
	 */
	@Tool(description = "根据乘客姓名搜索预订记录")
	public List<BookingDetails> searchBookingsByPassenger(String passengerName) {
		logger.info("AI调用搜索预订 - 乘客姓名: {}", passengerName);

		try {
			List<BookingDetails> bookings = flightBookingService.searchBookingsByPassengerName(passengerName);
			logger.info("AI搜索到 {} 条预订记录 - 乘客: {}", bookings.size(), passengerName);
			return bookings;
		} catch (Exception e) {
			logger.error("AI搜索预订失败 - 乘客: {}, 错误: {}", passengerName, e.getMessage());
			throw new RuntimeException("搜索预订失败: " + e.getMessage());
		}
	}
}