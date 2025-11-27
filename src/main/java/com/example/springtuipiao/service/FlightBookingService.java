package com.example.springtuipiao.service;

import com.example.springtuipiao.entity.BookingEntity;
import com.example.springtuipiao.pojo.*;
import com.example.springtuipiao.repository.BookingRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 航班预订服务 - 完全基于数据库
 */
@Service
public class FlightBookingService {

	private static final Logger logger = LoggerFactory.getLogger(FlightBookingService.class);

	private final BookingRepository bookingRepository;
	private final Random random;

	public FlightBookingService(BookingRepository bookingRepository) {
		this.bookingRepository = bookingRepository;
		this.random = new Random();
		initDemoData();
	}

	/**
	 * 初始化演示数据 - 直接保存到数据库
	 */
	private void initDemoData() {
		try {
			// 检查是否已有数据 - 如果需要强制重新初始化，可以注释掉这个检查
			long existingCount = bookingRepository.count();
			if (existingCount > 0) {
				logger.info("数据库中已有 {} 条记录，跳过初始化", existingCount);

				// 可选：如果需要查看现有数据，可以打印出来
				List<BookingEntity> existingBookings = bookingRepository.findAll();
				logger.info("现有预订数据：");
				for (BookingEntity booking : existingBookings) {
					logger.info("预订号: {}, 乘客: {}, 航线: {}→{}, 日期: {}",
							booking.getBookingNumber(), booking.getPassengerName(),
							booking.getDepartureCity(), booking.getArrivalCity(),
							booking.getDepartureDate());
				}
				return;
			}

			List<String> names = List.of("云小宝", "李千问", "张百炼", "王通义", "刘魔搭");
			List<String> airportCodes = List.of("北京", "上海", "广州", "深圳", "杭州", "南京", "青岛", "成都", "武汉", "西安", "重庆", "大连", "天津");

			List<BookingEntity> demoBookings = new ArrayList<>();

			for (int i = 0; i < 5; i++) {
				String name = names.get(i);
				String from = airportCodes.get(random.nextInt(airportCodes.size()));
				String to = getRandomAirport(airportCodes, from);
				BookingClass bookingClass = BookingClass.values()[random.nextInt(BookingClass.values().length)];

				LocalDate date = LocalDate.now().plusDays(2 * (i + 1));
				String bookingNumber = "10" + (i + 1);

				BookingEntity bookingEntity = BookingEntity.builder()
						.bookingNumber(bookingNumber)
						.passengerName(name)
						.departureDate(date)
						.departureCity(from)
						.arrivalCity(to)
						.bookingClass(bookingClass.name())
						.status("CONFIRMED")
						.build();

				demoBookings.add(bookingEntity);
				logger.info("创建演示数据 - 预订号: {}, 乘客: {}, 航线: {}→{}", bookingNumber, name, from, to);
			}

			// 批量保存到数据库
			bookingRepository.saveAll(demoBookings);
			logger.info("成功初始化 {} 条演示数据到数据库", demoBookings.size());

		} catch (Exception e) {
			logger.error("初始化演示数据失败: {}", e.getMessage());
		}
	}
	/**
	 * 获取所有预订 - 直接从数据库获取
	 */
	public List<BookingDetails> getBookings() {
		try {
			List<BookingEntity> entities = bookingRepository.findAll();
			logger.info("从数据库获取到 {} 条预订记录", entities.size());

			return entities.stream()
					.map(this::convertToBookingDetails)
					.collect(Collectors.toList());

		} catch (Exception e) {
			logger.error("获取预订列表失败: {}", e.getMessage());
			throw new RuntimeException("获取预订信息失败");
		}
	}

	/**
	 * 根据预订号和姓名查找预订
	 */
	private BookingEntity findBooking(String bookingNumber, String name) {
		return bookingRepository.findByBookingNumber(bookingNumber)
				.filter(booking -> booking.getPassengerName().equalsIgnoreCase(name))
				.orElseThrow(() -> {
					logger.warn("预订不存在 - 预订号: {}, 姓名: {}", bookingNumber, name);
					return new IllegalArgumentException("未找到对应的预订信息，请检查预订号和姓名是否正确");
				});
	}

	/**
	 * 获取预订详情
	 */
	public BookingDetails getBookingDetails(String bookingNumber, String name) {
		logger.info("查询预订详情 - 预订号: {}, 姓名: {}", bookingNumber, name);

		BookingEntity booking = findBooking(bookingNumber, name);
		BookingDetails details = convertToBookingDetails(booking);

		logger.info("成功查询预订详情 - 预订号: {}, 状态: {}", bookingNumber, details.getBookingStatus());
		return details;
	}

	/**
	 * 修改预订
	 */
	@Transactional
	public String changeBooking(String bookingNumber, String name, String newDate, String from, String to) {
		logger.info("修改预订 - 预订号: {}, 新日期: {}, 新航线: {}→{}", bookingNumber, newDate, from, to);

		BookingEntity booking = findBooking(bookingNumber, name);

		// 业务规则验证
		if (booking.getDepartureDate().isBefore(LocalDate.now().plusDays(1))) {
			throw new IllegalArgumentException("出发前24小时内无法修改预订");
		}

		LocalDate parsedDate = LocalDate.parse(newDate);
		if (parsedDate.isBefore(LocalDate.now())) {
			throw new IllegalArgumentException("新的出发日期不能是过去日期");
		}

		// 更新数据
		booking.setDepartureDate(parsedDate);
		booking.setDepartureCity(from);
		booking.setArrivalCity(to);

		// 自动保存到数据库（@Transactional 保证）

		String successMsg = String.format("成功修改预订，新的行程：%s 从 %s 飞往 %s", newDate, from, to);
		logger.info("修改预订成功 - 预订号: {}", bookingNumber);
		return successMsg;
	}

	/**
	 * 取消预订
	 */
	@Transactional
	public String cancelBooking(String bookingNumber, String name) {
		logger.info("取消预订 - 预订号: {}, 姓名: {}", bookingNumber, name);

		BookingEntity booking = findBooking(bookingNumber, name);

		// 业务规则验证
		if (booking.getDepartureDate().isBefore(LocalDate.now().plusDays(2))) {
			throw new IllegalArgumentException("出发前48小时内无法取消预订");
		}

		// 更新状态
		booking.setStatus("CANCELLED");

		// 自动保存到数据库（@Transactional 保证）

		String successMsg = "成功取消预订";
		logger.info("取消预订成功 - 预订号: {}", bookingNumber);
		return successMsg;
	}

	/**
	 * 创建新的航班预订
	 */
	@Transactional
	public BookingDetails createBooking(CreateBookingRequest request) {
		logger.info("创建新预订 - 乘客: {}, 航线: {}→{}, 日期: {}",
				request.getPassengerName(), request.getDepartureCity(),
				request.getArrivalCity(), request.getDepartureDate());

		// 验证数据
		validateCreateBookingRequest(request);

		// 创建实体
		BookingEntity bookingEntity = BookingEntity.builder()
				.passengerName(request.getPassengerName())
				.departureDate(request.getDepartureDate())
				.departureCity(request.getDepartureCity())
				.arrivalCity(request.getArrivalCity())
				.status(request.getStatus() != null ? request.getStatus() : "CONFIRMED")
				.bookingClass(request.getBookingClass().name())
				.build();

		// 保存到数据库
		BookingEntity savedBooking = bookingRepository.save(bookingEntity);
		logger.info("预订创建成功 - 预订号: {}", savedBooking.getBookingNumber());

		return convertToBookingDetails(savedBooking);
	}

	/**
	 * 验证创建预订请求
	 */
	private void validateCreateBookingRequest(CreateBookingRequest request) {
		if (request.getDepartureDate().isBefore(LocalDate.now())) {
			throw new IllegalArgumentException("出发日期不能是过去日期");
		}

		if (request.getDepartureCity().equals(request.getArrivalCity())) {
			throw new IllegalArgumentException("出发城市和到达城市不能相同");
		}

		// 可以添加更多业务规则验证
		if (request.getDepartureDate().isAfter(LocalDate.now().plusYears(1))) {
			throw new IllegalArgumentException("预订日期不能超过一年后");
		}
	}

	/**
	 * 搜索预订
	 */
	public List<BookingDetails> searchBookingsByPassengerName(String passengerName) {
		logger.info("搜索预订 - 乘客姓名: {}", passengerName);

		try {
			List<BookingEntity> entities = bookingRepository.findByPassengerNameContaining(passengerName);
			logger.info("从数据库搜索到 {} 条记录", entities.size());

			return entities.stream()
					.map(this::convertToBookingDetails)
					.collect(Collectors.toList());

		} catch (Exception e) {
			logger.error("搜索预订失败: {}", e.getMessage());
			throw new RuntimeException("搜索预订失败");
		}
	}

	/**
	 * 转换实体为详情对象
	 */
	private BookingDetails convertToBookingDetails(BookingEntity bookingEntity) {
		return new BookingDetails(
				bookingEntity.getBookingNumber(),
				bookingEntity.getPassengerName(),
				bookingEntity.getDepartureDate(),
				BookingStatus.valueOf(bookingEntity.getStatus()),
				bookingEntity.getDepartureCity(),
				bookingEntity.getArrivalCity(),
				bookingEntity.getBookingClass()
		);
	}

	/**
	 * 辅助方法：获取随机机场（排除指定机场）
	 */
	private String getRandomAirport(List<String> airports, String exclude) {
		String result;
		do {
			result = airports.get(random.nextInt(airports.size()));
		} while (result.equals(exclude));
		return result;
	}

	/**
	 * 数据库状态检查
	 */
	@PostConstruct
	public void checkDatabaseStatus() {
		try {
			long count = bookingRepository.count();
			logger.info("=== 数据库状态检查 ===");
			logger.info("数据库连接正常");
			logger.info("当前数据库中有 {} 条预订记录", count);

		} catch (Exception e) {
			logger.error("数据库连接检查失败: {}", e.getMessage());
		}
	}
}