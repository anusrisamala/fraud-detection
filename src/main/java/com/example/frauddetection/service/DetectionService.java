package com.example.frauddetection.service;

import com.example.frauddetection.model.Transaction;
import com.example.frauddetection.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DetectionService {

    private final TransactionRepository repository;
    private final AlertService alertService;   // NEW

    public DetectionService(TransactionRepository repository,
                            AlertService alertService) {   // UPDATED constructor
        this.repository = repository;
        this.alertService = alertService;
    }

    public int calculateRiskScore(Transaction transaction) {

        int score = 0;
        StringBuilder reason = new StringBuilder();   // NEW

        // RULE 1: High value
        if (transaction.getAmount() > 50000) {
            score += 50;
            reason.append("High value transaction; ");
            System.out.println("RULE TRIGGERED: High value transaction");
        }

        // RULE 2: Suspicious merchant
        if ("Unknown".equalsIgnoreCase(transaction.getMerchantName())) {
            score += 30;
            reason.append("Suspicious merchant; ");
            System.out.println("RULE TRIGGERED: Suspicious merchant");
        }

        // RULE 3: Odd hours (00:00 - 05:00)
        try {

            LocalDateTime time = LocalDateTime.parse(transaction.getTimestamp());
            int hour = time.getHour();

            if (hour >= 0 && hour <= 5) {
                score += 20;
                reason.append("Odd hour transaction; ");
                System.out.println("RULE TRIGGERED: Odd hour transaction");
            }

        } catch (Exception e) {
            System.out.println("Timestamp format issue");
        }

        // RULE 4: Rapid multiple transactions
        List<Transaction> userTransactions =
                repository.findBySenderId(transaction.getSenderId());

        if (userTransactions.size() >= 3) {
            score += 20;
            reason.append("Rapid multiple transactions; ");
            System.out.println("RULE TRIGGERED: Rapid multiple transactions");
        }

        // RULE 5: Location mismatch
        if (!userTransactions.isEmpty()) {

            String lastLocation =
                    userTransactions.get(userTransactions.size() - 1).getLocation();

            if (!lastLocation.equals(transaction.getLocation())) {
                score += 25;
                reason.append("Location mismatch; ");
                System.out.println("RULE TRIGGERED: Location mismatch");
            }
        }

        // SET risk score
        transaction.setRiskScore(score);

        // CHECK FRAUD
        if (score >= 70) {

            transaction.setFraudFlag(true);

            // CREATE ALERT
            alertService.createAlert(transaction, reason.toString());

            System.out.println("ALERT CREATED for transaction: "
                    + transaction.getTransactionId());

        } else {
            transaction.setFraudFlag(false);
        }

        return score;
    }

    public boolean isFraud(int riskScore) {

        return riskScore >= 70;

    }
}
