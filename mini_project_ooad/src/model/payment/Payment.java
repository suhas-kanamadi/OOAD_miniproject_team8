package model.payment;

import model.catalog.PaymentStatus;

public class Payment {
    private final String id;
    private final double amount;
    private final PaymentStatus status;
    private final String transactionId;

    public Payment(String id, double amount, PaymentStatus status, String transactionId) {
        this.id = id;
        this.amount = amount;
        this.status = status;
        this.transactionId = transactionId;
    }

    public String getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getTransactionId() {
        return transactionId;
    }
}
