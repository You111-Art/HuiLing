package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.VenueBooking;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class VenueBookingResponse {

    private Long id;
    private String bookingNumber;
    private Long userId;
    private String venueName;
    private LocalDate bookingDate;
    private String timeSlot;
    private String phone;
    private Integer peopleCount;
    private String purpose;
    private String status;
    private String statusText;
    private LocalDateTime createdAt;

    public static VenueBookingResponse fromEntity(VenueBooking booking) {
        VenueBookingResponse response = new VenueBookingResponse();
        response.setId(booking.getId());
        response.setBookingNumber(booking.getBookingNumber());
        response.setUserId(booking.getUserId());
        response.setVenueName(booking.getVenueName());
        response.setBookingDate(booking.getBookingDate());
        response.setTimeSlot(booking.getTimeSlot());
        response.setPhone(maskPhone(booking.getPhone()));
        response.setPeopleCount(booking.getPeopleCount());
        response.setPurpose(booking.getPurpose());
        response.setStatus(booking.getStatus().name());
        response.setStatusText(getStatusText(booking.getStatus()));
        response.setCreatedAt(booking.getCreatedAt());
        return response;
    }

    private static String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
    }

    private static String getStatusText(VenueBooking.BookingStatus status) {
        switch (status) {
            case PENDING:
                return "待确认";
            case CONFIRMED:
                return "已确认";
            case CANCELLED:
                return "已取消";
            case COMPLETED:
                return "已完成";
            default:
                return "未知状态";
        }
    }
}
