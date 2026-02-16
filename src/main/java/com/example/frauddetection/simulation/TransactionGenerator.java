package com.example.frauddetection.simulation;

import com.example.frauddetection.model.Transaction;
import com.example.frauddetection.repository.TransactionRepository;
import com.example.frauddetection.service.DetectionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.UUID;

@Component
public class TransactionGenerator implements CommandLineRunner {

    private final DetectionService detectionService;
    private final TransactionRepository repository;

    public TransactionGenerator(DetectionService detectionService,
                                TransactionRepository repository) {
        this.detectionService = detectionService;
        this.repository = repository;
    }

    @Override
    public void run(String... args) throws Exception {

        Random random = new Random();

        String[] users = {"USER001", "USER002", "USER003"};
        String[] locations = {"Hyderabad", "Delhi", "Mumbai"};
        String[] merchants = {"Amazon", "Flipkart", "Unknown"};
        String[] types = {"ONLINE", "UPI", "CARD"};

        while (true) {

            Transaction txn = new Transaction();

            txn.setTransactionId(UUID.randomUUID().toString());

            txn.setSenderId(users[random.nextInt(users.length)]);
            txn.setReceiverId(users[random.nextInt(users.length)]);

            double amount;

            if (random.nextInt(10) > 7)
                amount = 80000 + random.nextInt(50000);
            else
                amount = 1000 + random.nextInt(10000);

            txn.setAmount(amount);

            txn.setTimestamp(java.time.LocalDateTime.now().toString());

            txn.setLocation(locations[random.nextInt(locations.length)]);

            txn.setDeviceId("DEV" + random.nextInt(1000));

            txn.setMerchantName(merchants[random.nextInt(merchants.length)]);

            txn.setTransactionType(types[random.nextInt(types.length)]);

            txn.setStatus("SUCCESS");

            // IMPORTANT: run fraud detection
            detectionService.calculateRiskScore(txn);

            // save transaction
            repository.save(txn);

            System.out.println("Generated Transaction: "
                    + txn.getTransactionId()
                    + " RiskScore=" + txn.getRiskScore()
                    + " Fraud=" + txn.isFraudFlag());

            Thread.sleep(3000);
        }
    }
}
