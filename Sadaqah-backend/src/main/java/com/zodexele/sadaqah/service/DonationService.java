package com.zodexele.sadaqah.service;

import com.zodexele.sadaqah.model.Donation;
import com.zodexele.sadaqah.model.Project;
import com.zodexele.sadaqah.repository.DonationRepository;
import com.zodexele.sadaqah.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final ProjectRepository projectRepository;

    public DonationService(DonationRepository donationRepository, ProjectRepository projectRepository) {
        this.donationRepository = donationRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public Donation initiateDonation(Long projectId, String donorName, String donorEmail, String donorPhone,
                                     BigDecimal amount, String currency, String paymentGateway,
                                     String transactionId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (donorEmail == null || donorEmail.isBlank()) {
            throw new IllegalArgumentException("donorEmail is required");
        }
        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException("transactionId is required");
        }
        if (paymentGateway == null || paymentGateway.isBlank()) {
            throw new IllegalArgumentException("paymentGateway is required");
        }
        if (donationRepository.existsByTransactionId(transactionId)) {
            throw new IllegalStateException("Duplicate transactionId: " + transactionId);
        }

        Donation donation = new Donation();
        donation.setDonorName(donorName);
        donation.setDonorEmail(donorEmail.trim());
        donation.setDonorPhone(donorPhone);
        donation.setAmount(amount);
        donation.setCurrency(currency);
        donation.setPaymentGateway(paymentGateway);
        donation.setTransactionId(transactionId);
        donation.setStatus("pending");

        if (projectId != null) {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));
            donation.setProject(project);
        }
        return donationRepository.save(donation);
    }

    /**
     * Called after Flutterwave confirms a successful payment.
     * Checks the paid amount/currency, then marks the donation completed and updates project totals once.
     */
    @Transactional
    public Donation markCompleted(String transactionId, BigDecimal paidAmount, String paidCurrency) {
        Donation donation = donationRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Donation not found for transactionId: " + transactionId));

        // Webhooks can fire more than once - never count twice
        if ("completed".equalsIgnoreCase(donation.getStatus())) {
            return donation;
        }

        if (paidAmount == null || paidAmount.compareTo(donation.getAmount()) < 0
                || paidCurrency == null || !paidCurrency.equalsIgnoreCase(donation.getCurrency())) {
            donation.setStatus("failed");
            return donationRepository.save(donation);
        }

        donation.setStatus("completed");
        Donation saved = donationRepository.save(donation);

        Project project = saved.getProject();
        if (project != null) {
            BigDecimal raised = project.getRaisedAmount() == null ? BigDecimal.ZERO : project.getRaisedAmount();
            project.setRaisedAmount(raised.add(saved.getAmount()));

            BigDecimal unitCost = project.getUnitCost();
            if (unitCost != null && unitCost.compareTo(BigDecimal.ZERO) > 0) {
                int units = saved.getAmount().divide(unitCost, 0, RoundingMode.DOWN).intValue();
                int current = project.getImpactCount() == null ? 0 : project.getImpactCount();
                project.setImpactCount(current + units);
            }
            projectRepository.save(project);
        }
        return saved;
    }
}
