package com.example.tourbook.service;

import com.example.tourbook.dto.*;
import com.example.tourbook.entity.*;
import com.example.tourbook.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final TourRepository tourRepository;
    private final PaymentInfoRepository paymentInfoRepository;
    private final ContactInfoRepository contactInfoRepository;
    private final VnPayService vnPayService;

    @Transactional
    public Booking createBooking(BookingDto request) {
        Tour tour = tourRepository.findById(request.getTourId())
                .orElseThrow(() -> new IllegalArgumentException("Tour không tồn tại"));

        if (tour.getSlots() < request.getQuantity()) {
            throw new IllegalArgumentException("Không đủ chỗ trong tour");
        }

        Booking booking = new Booking();

        if (request.getUserId() != null) {
            userRepository.findById(request.getUserId())
                    .ifPresent(booking::setUser);
        }

        booking.setTour(tour);
        booking.setQuantity(request.getQuantity());
        booking.setStatus("NEW");
        booking.setPaymentStatus("PENDING");
        booking.setBookingDate(LocalDateTime.now());

        ContactInfo contact = new ContactInfo();
        contact.setFullName(request.getContact().getFullName());
        contact.setPhone(request.getContact().getPhone());
        contact.setEmail(request.getContact().getEmail());
        contact.setNote(request.getContact().getNote());
        contact.setBooking(booking);
        booking.setContactInfo(contact);

        PaymentInfo payment = new PaymentInfo();
        payment.setAmount(request.getPayment().getAmount());
        payment.setMethod(request.getPayment().getMethod());
        payment.setStatus("PENDING");
        payment.setPayDate(request.getPayment().getPayDate());
        payment.setTransactionNo(request.getPayment().getTransactionNo());
        payment.setBooking(booking);

        booking.setPaymentInfo(payment);

        bookingRepository.save(booking);

        tour.setSlots(tour.getSlots() - request.getQuantity());
        tourRepository.save(tour);

        return booking;
    }

    @Transactional
    public VnpayResponse createBookingAndPayment(BookingDto dto, HttpServletRequest req) {
        Booking booking = createBooking(dto);

        booking.getPaymentInfo().setMethod(PaymentMethod.VNPAY);
        booking.getPaymentInfo().setStatus("PENDING");

        bookingRepository.save(booking);

        String url = vnPayService.createPaymentUrl(booking, req);

        return new VnpayResponse(url);
    }

    @Transactional
    public void deleteBooking(String id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking không tồn tại với ID: " + id));

        if (booking.getContactInfo() != null) {
            contactInfoRepository.delete(booking.getContactInfo());
        }

        if (booking.getPaymentInfo() != null) {
            paymentInfoRepository.delete(booking.getPaymentInfo());
        }

        bookingRepository.delete(booking);
    }

    @Transactional
    public Booking payBooking(String bookingId, boolean success) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking không tồn tại"));

        if (success) {
            booking.setPaymentStatus("PAID");
            booking.setStatus("CONFIRMED");
        } else {
            booking.setPaymentStatus("FAILED");
            booking.setStatus("NEW");

            Tour tour = booking.getTour();
            tour.setSlots(tour.getSlots() + booking.getQuantity());
            tourRepository.save(tour);
        }

        return bookingRepository.save(booking);
    }

    @Transactional
    public VnpayRefundResponse refundBooking(String bookingId, String paymentId) {
        PaymentInfo paymentInfo = paymentInfoRepository.findById(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy PaymentInfo với id: " + paymentId));

        if (paymentInfo.getMethod().equals(PaymentMethod.VNPAY)) {
            return vnPayService.refundVnpay(bookingId, paymentInfo.getAmount().longValue());
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking không tồn tại"));

        booking.setPaymentStatus("REFUNDED");
        booking.getPaymentInfo().setStatus("REFUNDED");
        booking.getPaymentInfo().setRefundDate(LocalDateTime.now());
        bookingRepository.save(booking);

        return new VnpayRefundResponse(
                "00",
                "Refund local thành công",
                "00"
        );
    }

    @Transactional
    public Booking cancelBooking(String bookingId, String cancelReason) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy đơn đặt"));

        Tour tour = booking.getTour();

        if ("REFUNDED".equalsIgnoreCase(booking.getPaymentStatus())) {
            throw new IllegalStateException("Đơn đặt đã hoàn tiền rồi");
        }

        LocalDate tourDate = tour.getDate();
        if (tourDate == null) {
            throw new IllegalStateException("Ngày khởi hành của tour chưa được thiết lập");
        }

        LocalDate deadline = tourDate.minusDays(1);

        if (!LocalDate.now().isBefore(deadline)) {
            throw new IllegalStateException("Đơn đặt đã quá hạn 1 ngày trước lịch khởi hành, không thể hủy đơn");
        }

        booking.setStatus("CANCEL");
        booking.setCancelReason(cancelReason);

        return bookingRepository.save(booking);
    }

    public PaymentInfoDto getPaymentInfoById(String id) {
        PaymentInfo paymentInfo = paymentInfoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy PaymentInfo với id: " + id));

        PaymentInfoDto dto = new PaymentInfoDto();
        dto.setMethod(paymentInfo.getMethod());
        dto.setAmount(paymentInfo.getAmount());
        dto.setStatus(paymentInfo.getStatus());
        dto.setTransactionNo(paymentInfo.getTransactionNo());
        dto.setOrderInfo(paymentInfo.getOrderInfo());
        dto.setPayDate(paymentInfo.getPayDate());
        dto.setRefundDate(paymentInfo.getRefundDate());

        return dto;
    }

    public ContactInfoDto getContactInfoById(String id) {
        ContactInfo contactInfo = contactInfoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy ContactInfo với id: " + id));

        ContactInfoDto dto = new ContactInfoDto();
        dto.setFullName(contactInfo.getFullName());
        dto.setPhone(contactInfo.getPhone());
        dto.setEmail(contactInfo.getEmail());
        dto.setNote(contactInfo.getNote());
        return dto;
    }

    public Page<BookingListDto> getBookingsByUser(Long userId, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại"));

        Pageable pageable = PageRequest.of(page, size);

        Page<Booking> bookingPage = bookingRepository.findByUser(user, pageable);

        return getBookingListDtos(bookingPage);
    }

    public Page<BookingListDto> getBookingsByTour(Long tourId, int page, int size) {
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> new IllegalArgumentException("Tour không tồn tại"));
        Pageable pageable = PageRequest.of(page, size);
        Page<Booking> bookingPage = bookingRepository.findByTour(tour, pageable);

        return getBookingListDtos(bookingPage);
    }

    public Page<BookingListDto> getAllBookings(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Booking> bookingPage = bookingRepository.findAll(pageable);

        return getBookingListDtos(bookingPage);
    }

    public BookingStatisticResponse getBookingStatistic() {

        BookingStatisticResponse.StatusCount statusCount =
                new BookingStatisticResponse.StatusCount(
                        bookingRepository.countByStatus("NEW"),
                        bookingRepository.countByStatus("CONFIRMED"),
                        bookingRepository.countByStatus("CANCEL")
                );

        BookingStatisticResponse.PaymentStatusCount paymentStatusCount =
                new BookingStatisticResponse.PaymentStatusCount(
                        bookingRepository.countByPaymentStatus("PAID"),
                        bookingRepository.countByPaymentStatus("PENDING"),
                        bookingRepository.countByPaymentStatus("REFUNDED")
                );

        return new BookingStatisticResponse(statusCount, paymentStatusCount);
    }

    /// ////////////////////////////////////////////////////////////////////////////////
    public Page<BookingListDto> getBookingListDtos(Page<Booking> bookingPage) {
        return bookingPage.map(b -> new BookingListDto(
                b.getId(),
                b.getUser() != null ? b.getUser().getId() : null,
                b.getTour() != null ? b.getTour().getId() : null,
                b.getQuantity(),
                b.getStatus(),
                b.getPaymentStatus(),
                b.getBookingDate(),
                b.getContactInfo() != null ? b.getContactInfo().getId() : null,
                b.getPaymentInfo() != null ? b.getPaymentInfo().getId() : null,
                b.getCancelReason()
        ));
    }
}
