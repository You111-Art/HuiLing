package com.feibaodian.backend.service.impl;

import com.feibaodian.backend.dto.VenueBookingRequest;
import com.feibaodian.backend.entity.VenueBooking;
import com.feibaodian.backend.repository.VenueBookingRepository;
import com.feibaodian.backend.service.VenueBookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VenueBookingServiceImpl implements VenueBookingService {

    private final VenueBookingRepository venueBookingRepository;

    @Override
    @Transactional
    public VenueBooking createBooking(VenueBookingRequest request, Long userId) {
        log.info("创建场馆预约: {}, userId={}", request, userId);

        if (!isTimeSlotAvailable(request.getVenueName(), request.getBookingDate(), request.getTimeSlot())) {
            throw new RuntimeException("该时间段已被预约，请选择其他时间");
        }

        VenueBooking booking = new VenueBooking();
        booking.setBookingNumber(generateBookingNumber());
        booking.setUserId(userId);
        booking.setVenueName(request.getVenueName());
        booking.setBookingDate(request.getBookingDate());
        booking.setTimeSlot(request.getTimeSlot());
        booking.setPhone(request.getPhone());
        booking.setPeopleCount(request.getPeopleCount());
        booking.setPurpose(request.getPurpose());
        booking.setStatus(VenueBooking.BookingStatus.PENDING);

        VenueBooking savedBooking = venueBookingRepository.save(booking);
        log.info("预约创建成功，预约编号: {}, userId={}", savedBooking.getBookingNumber(), userId);
        return savedBooking;
    }

    @Override
    @Transactional
    public VenueBooking createBooking(VenueBookingRequest request) {
        return createBooking(request, null);
    }

    @Override
    public VenueBooking getBookingByNumber(String bookingNumber) {
        return venueBookingRepository.findByBookingNumber(bookingNumber)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
    }

    @Override
    public Page<VenueBooking> getBookingsByPhone(String phone, Pageable pageable) {
        return venueBookingRepository.findByPhoneOrderByCreatedAtDesc(phone, pageable);
    }

    @Override
    public List<VenueBooking> getBookingsByVenueAndDate(String venueName, LocalDate bookingDate) {
        return venueBookingRepository.findByVenueNameAndBookingDateOrderByTimeSlot(venueName, bookingDate);
    }

    @Override
    public boolean isTimeSlotAvailable(String venueName, LocalDate bookingDate, String timeSlot) {
        long count = venueBookingRepository.countByVenueNameAndBookingDateAndTimeSlot(
                venueName, bookingDate, timeSlot);
        return count == 0;
    }

    @Override
    @Transactional
    public VenueBooking cancelBooking(String bookingNumber) {
        VenueBooking booking = getBookingByNumber(bookingNumber);
        
        if (booking.getStatus() == VenueBooking.BookingStatus.CANCELLED) {
            throw new RuntimeException("预约已取消");
        }
        
        if (booking.getStatus() == VenueBooking.BookingStatus.COMPLETED) {
            throw new RuntimeException("预约已完成，无法取消");
        }

        booking.setStatus(VenueBooking.BookingStatus.CANCELLED);
        return venueBookingRepository.save(booking);
    }

    @Override
    @Transactional
    public VenueBooking confirmBooking(String bookingNumber) {
        VenueBooking booking = getBookingByNumber(bookingNumber);
        
        if (booking.getStatus() == VenueBooking.BookingStatus.CONFIRMED) {
            throw new RuntimeException("预约已确认");
        }
        
        if (booking.getStatus() == VenueBooking.BookingStatus.CANCELLED) {
            throw new RuntimeException("预约已取消，无法确认");
        }

        booking.setStatus(VenueBooking.BookingStatus.CONFIRMED);
        return venueBookingRepository.save(booking);
    }

    @Override
    public Page<VenueBooking> getAllBookings(Pageable pageable) {
        return venueBookingRepository.findAll(pageable);
    }

    @Override
    public Page<VenueBooking> getBookingsByStatus(VenueBooking.BookingStatus status, Pageable pageable) {
        return venueBookingRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }

    @Override
    public Page<VenueBooking> getBookingsByUserId(Long userId, Pageable pageable) {
        return venueBookingRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 生成预约编号
     * 格式：BK + YYYYMMDD + HHMMSS + 随机数
     */
    private String generateBookingNumber() {
        LocalDateTime now = LocalDateTime.now();
        String dateTime = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%03d", (int) (Math.random() * 1000));
        return "BK" + dateTime + random;
    }
}
