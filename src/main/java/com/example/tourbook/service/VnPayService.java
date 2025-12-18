package com.example.tourbook.service;

import com.example.tourbook.config.VnPayConfig;
import com.example.tourbook.dto.VnpayRefundResponse;
import com.example.tourbook.entity.Booking;
import com.example.tourbook.entity.PaymentInfo;
import com.example.tourbook.repository.BookingRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class VnPayService {

    private final VnPayConfig vnPayConfig;
    private final BookingRepository bookingRepository;

    public String createPaymentUrl(Booking booking, HttpServletRequest req) {
        Map<String, String> params = new HashMap<>();

        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", vnPayConfig.getTmnCode());
        params.put("vnp_Amount", String.valueOf((long) (booking.getPaymentInfo().getAmount() * 100)));
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", booking.getId().toString());
        params.put("vnp_OrderInfo", "Thanh toan booking " + booking.getId());
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", vnPayConfig.getReturnUrl());
        params.put("vnp_IpAddr", req.getRemoteAddr());
        params.put("vnp_CreateDate",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));

        List<String> fieldNames = new ArrayList<>(params.keySet());
        Collections.sort(fieldNames);

        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();

        for (String name : fieldNames) {
            String value = params.get(name);
            if (value != null && !value.isEmpty()) {
                hashData.append(name).append("=").append(URLEncoder.encode(value, StandardCharsets.US_ASCII));
                query.append(name).append("=").append(URLEncoder.encode(value, StandardCharsets.US_ASCII));
                if (!name.equals(fieldNames.getLast())) {
                    hashData.append("&");
                    query.append("&");
                }
            }
        }

        String secureHash = HmacSHA512(vnPayConfig.getHashSecret(), hashData.toString());
        query.append("&vnp_SecureHash=").append(secureHash);

        return vnPayConfig.getPayUrl() + "?" + query;
    }

    public VnpayRefundResponse refundVnpay(String bookingId, Long amount) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> {
                    log.error("[REFUND] Booking not found: {}", bookingId);
                    return new RuntimeException("Booking not found");
                });

        PaymentInfo payment = booking.getPaymentInfo();

        if (payment.getTransactionNo() == null) {
            throw new RuntimeException("Không thể refund: transactionNo null");
        }

        if (payment.getPayDate() == null) {
            throw new RuntimeException("Không có payDate để gửi vnp_TransactionDate");
        }

        String vnp_RequestId = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String vnp_Version = "2.1.0";
        String vnp_Command = "refund";
        String vnp_TmnCode = vnPayConfig.getTmnCode();
        String vnp_TransactionType = "02";
        String vnp_TxnRef = booking.getId();
        String vnp_Amount = String.valueOf(amount * 100);
        String vnp_OrderInfo = "Refund booking " + bookingId;
        String vnp_TransactionNo = payment.getTransactionNo();
        String vnp_TransactionDate = payment.getPayDate().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String vnp_CreateDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String vnp_CreateBy = "admin";
        String vnp_IpAddr = "127.0.0.1";

        String dataForHash = String.join("|",
                vnp_RequestId,
                vnp_Version,
                vnp_Command,
                vnp_TmnCode,
                vnp_TransactionType,
                vnp_TxnRef,
                vnp_Amount,
                vnp_TransactionNo,
                vnp_TransactionDate,
                vnp_CreateBy,
                vnp_CreateDate,
                vnp_IpAddr,
                vnp_OrderInfo
        );

        String vnp_SecureHash = HmacSHA512(vnPayConfig.getHashSecret(), dataForHash);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("vnp_RequestId", vnp_RequestId);
        body.put("vnp_Version", vnp_Version);
        body.put("vnp_Command", vnp_Command);
        body.put("vnp_TmnCode", vnp_TmnCode);
        body.put("vnp_TransactionType", vnp_TransactionType);
        body.put("vnp_TxnRef", vnp_TxnRef);
        body.put("vnp_Amount", vnp_Amount);
        body.put("vnp_OrderInfo", vnp_OrderInfo);
        body.put("vnp_TransactionNo", vnp_TransactionNo);
        body.put("vnp_TransactionDate", vnp_TransactionDate);
        body.put("vnp_CreateDate", vnp_CreateDate);
        body.put("vnp_CreateBy", vnp_CreateBy);
        body.put("vnp_IpAddr", vnp_IpAddr);
        body.put("vnp_SecureHash", vnp_SecureHash);

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        String apiUrl = "https://sandbox.vnpayment.vn/merchant_webapi/api/transaction";

        ResponseEntity<Map> response;
        try {
            response = restTemplate.postForEntity(apiUrl, request, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Không gọi được API VNPAY");
        }

        Map<String, Object> resp = response.getBody();

        String vnp_ResponseCode = (String) resp.get("vnp_ResponseCode");
        String vnp_Message = (String) resp.get("vnp_Message");
        String vnp_TransactionStatus = (String) resp.get("vnp_TransactionStatus");

        if ("00".equals(vnp_ResponseCode)) {
            booking.setPaymentStatus("REFUNDED");
            payment.setStatus("REFUNDED");
            payment.setRefundDate(LocalDateTime.now());
            bookingRepository.save(booking);
        }

        return new VnpayRefundResponse(
                vnp_ResponseCode,
                vnp_Message,
                vnp_TransactionStatus
        );
    }

    private String HmacSHA512(String key, String data) {
        try {
            Mac hmac512 = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), "HmacSHA512");
            hmac512.init(secretKeySpec);
            byte[] bytes = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Hex.encodeHexString(bytes);
        } catch (Exception e) {
            throw new RuntimeException("Cannot create signature", e);
        }
    }
}
