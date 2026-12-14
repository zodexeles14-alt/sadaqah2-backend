package com.zodexele.sadaqah.controller;

import com.zodexele.sadaqah.model.Donation;
import com.zodexele.sadaqah.service.DonationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;
    private final String webhookHash;

    public DonationController(DonationService donationService,
                              @Value("${flutterwave.webhook-hash:}") String webhookHash) {
        this.donationService = donationService;
        this.webhookHash = webhookHash;
    }

    @PostMapping
    public ResponseEntity<?> createDonation(@RequestBody CreateDonationRequest req) {
        try {
            Donation created = donationService.initiateDonation(
                    req.projectId(), req.donorName(), req.donorEmail(), req.donorPhone(),
                    req.amount(), req.currency(), req.paymentGateway(), req.transactionId());

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "id", created.getId(),
                    "referenceCode", created.getReferenceCode(),
                    "status", created.getStatus(),
                    "amount", created.getAmount(),
                    "currency", created.getCurrency()));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    /**
     * Flutterwave webhook. Flutterwave sends your secret hash in the "verif-hash" header;
     * requests without the right hash are rejected so nobody can fake a payment.
     */
    @PostMapping("/webhook/complete")
    public ResponseEntity<?> flutterwaveWebhook(
            @RequestHeader(value = "verif-hash", required = false) String providedHash,
            @RequestBody Map<String, Object> body) {

        if (!isValidHash(providedHash)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid signature"));
        }

        Object dataObj = body.get("data");
        if (!(dataObj instanceof Map<?, ?> data)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing data"));
        }

        Object txRef = data.get("tx_ref");
        Object status = data.get("status");
        Object amount = data.get("amount");
        Object currency = data.get("currency");

        // Ignore events that are not successful payments (200 so Flutterwave does not keep retrying)
        if (txRef == null || !"successful".equalsIgnoreCase(String.valueOf(status))) {
            return ResponseEntity.ok(Map.of("status", "ignored"));
        }

        try {
            Donation donation = donationService.markCompleted(
                    txRef.toString(),
                    amount == null ? null : new BigDecimal(amount.toString()),
                    currency == null ? null : currency.toString());
            return ResponseEntity.ok(Map.of(
                    "referenceCode", donation.getReferenceCode(),
                    "status", donation.getStatus()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        }
    }

    private boolean isValidHash(String provided) {
        if (webhookHash == null || webhookHash.isBlank() || provided == null) {
            return false;
        }
        return MessageDigest.isEqual(
                webhookHash.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8));
    }

    public record CreateDonationRequest(
            Long projectId,
            String donorName,
            String donorEmail,
            String donorPhone,
            BigDecimal amount,
            String currency,
            String paymentGateway,
            String transactionId) {
    }
}
