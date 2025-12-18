package com.example.tourbook.controller;

import com.example.tourbook.dto.*;
import com.example.tourbook.entity.Booking;
import com.example.tourbook.repository.BookingRepository;
import com.example.tourbook.service.BookingService;
import com.example.tourbook.service.VnPayService;
import com.example.tourbook.util.ResponseUtils;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    //    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Booking> createBooking(@RequestBody BookingDto request) {
        Booking booking = bookingService.createBooking(request);
        return ResponseEntity.ok(booking);
    }

    @PostMapping("/{id}/refund/{paymentId}")
    public ResponseEntity<ApiResponse<VnpayRefundResponse>> refundBooking(
            @PathVariable String id,
            @PathVariable String paymentId
    ) {
        try {
            VnpayRefundResponse result = bookingService.refundBooking(id, paymentId);
            return ResponseUtils.buildVnpayRefundResponse(result, "Gửi yêu cầu Refund thành công");
        } catch (Exception e) {
            return ResponseUtils.buildVnpayRefundError(e, "Gửi yêu cầu Refund thất bại");
        }
    }

    @PostMapping("/vnpay/create")
    public ResponseEntity<?> createBookingAndPay(
            @RequestBody BookingDto dto,
            HttpServletRequest req) {

        var result = bookingService.createBookingAndPayment(dto, req);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteBooking(@PathVariable String id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.ok("Xóa booking thành công");
    }

    @PostMapping("/{id}/pay/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Booking> payBooking(
            @PathVariable String id,
            @PathVariable boolean status
    ) {
        Booking booking = bookingService.payBooking(id, status);
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/payment-info/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaymentInfoDto>> getPaymentInfoById(@PathVariable String id) {
        try {
            PaymentInfoDto dto = bookingService.getPaymentInfoById(id);
            return ResponseUtils.buildSuccessResponse(dto, "Lấy thông tin thanh toán thành công");
        } catch (EntityNotFoundException e) {
            return ResponseUtils.buildErrorResponse(e, "Không tìm thấy thông tin thanh toán");
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Lỗi khi lấy thông tin thanh toán");
        }
    }

    @PutMapping("/cancelation/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Booking>> cancelBooking(
            @PathVariable String id,
            @RequestBody Map<String, String> body
    ) {
        try {
            String reason = body.get("reason");
            Booking updated = bookingService.cancelBooking(id, reason);
            return ResponseUtils.buildSuccessResponse(updated, "Hủy đơn đặt thành công");

        } catch (IllegalStateException | EntityNotFoundException e) {
            return ResponseUtils.buildErrorResponse2(e);
        }
    }

    @GetMapping("/contact-info/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ContactInfoDto>> getContactInfoById(@PathVariable String id) {
        try {
            ContactInfoDto dto = bookingService.getContactInfoById(id);
            return ResponseUtils.buildSuccessResponse(dto, "Lấy thông tin liên hệ thành công");
        } catch (EntityNotFoundException e) {
            return ResponseUtils.buildErrorResponse(e, "Không tìm thấy thông tin liên hệ");
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Lỗi khi lấy thông tin liên hệ");
        }
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<ApiResponse.PagedData<BookingListDto>>> getMyBookings(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            Page<BookingListDto> bookingPage = bookingService.getBookingsByUser(userId, page - 1, size);
            return ResponseUtils.buildPagedResponse(bookingPage, page, size, "Lấy danh sách booking thành công");
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Đã xảy ra lỗi khi lấy danh sách booking");
        }
    }

    @GetMapping("/tour/{tourId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ApiResponse.PagedData<BookingListDto>>> getBookingsByTour(
            @PathVariable Long tourId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            Page<BookingListDto> bookingPage = bookingService.getBookingsByTour(tourId, page - 1, size);
            return ResponseUtils.buildPagedResponse(bookingPage, page, size, "Lấy danh sách booking theo tour thành công");
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Đã xảy ra lỗi khi lấy danh sách booking theo tour");
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ApiResponse.PagedData<BookingListDto>>> getAllBookings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        try {
            Page<BookingListDto> bookingPage = bookingService.getAllBookings(page - 1, size);
            return ResponseUtils.buildPagedResponse(bookingPage, page, size, "Lấy danh sách booking thành công");

        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Đã xảy ra lỗi khi lấy danh sách booking");
        }
    }

    @GetMapping("/vnpay/return")
    public RedirectView handleVnPayReturn(HttpServletRequest request) {
        String vnpTxnRef = request.getParameter("vnp_TxnRef");
        String vnpResponseCode = request.getParameter("vnp_ResponseCode");
        String vnpSecureHash = request.getParameter("vnp_SecureHash");

        Booking booking = bookingRepository.findById(String.valueOf(vnpTxnRef))
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if ("00".equals(vnpResponseCode)) {
            booking.setStatus("CONFIRMED");
            booking.setPaymentStatus("PAID");
            booking.getPaymentInfo().setStatus("PAID");
            booking.getPaymentInfo().setPayDate(LocalDateTime.now());
            booking.getPaymentInfo().setTransactionNo(request.getParameter("vnp_TransactionNo"));
            booking.getPaymentInfo().setPayDate(LocalDateTime.now());
        } else {
            booking.setPaymentStatus("FAILED");
            booking.getPaymentInfo().setStatus("FAILED");
        }

        bookingRepository.save(booking);

        String frontendBase = "http://localhost:8100";
        String redirectUrl;
        if ("00".equals(vnpResponseCode)) {
            redirectUrl = frontendBase + "/tour/checkout?step=2&status=success&bookingId=" + booking.getId();
        } else {
            redirectUrl = frontendBase + "/tour/checkout?step=2&status=failed";
        }
        return new RedirectView(redirectUrl);
    }
}
