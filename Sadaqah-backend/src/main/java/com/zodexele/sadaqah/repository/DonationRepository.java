package com.zodexele.sadaqah.repository;

import com.zodexele.sadaqah.model.Donation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    boolean existsByTransactionId(String transactionId);

    Optional<Donation> findByTransactionId(String transactionId);
}
