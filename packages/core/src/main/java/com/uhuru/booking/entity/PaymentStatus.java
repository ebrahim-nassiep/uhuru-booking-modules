package com.uhuru.booking.entity;

/**
 * Payment Status Enumeration
 * 
 * Represents the payment states for bookings, supporting various
 * payment scenarios including partial payments, multiple payment
 * methods, and refund processing.
 * 
 * @author Uhuru Travel Platform
 * @version 1.0.0
 */
public enum PaymentStatus {
    
    /**
     * No payment has been received yet
     */
    PENDING("Pending", "Payment pending"),
    
    /**
     * Partial payment has been received
     */
    PARTIAL("Partial", "Partially paid"),
    
    /**
     * Full payment has been received
     */
    PAID("Paid", "Fully paid"),
    
    /**
     * Payment failed or was declined
     */
    FAILED("Failed", "Payment failed"),
    
    /**
     * Payment is being processed
     */
    PROCESSING("Processing", "Payment processing"),
    
    /**
     * Payment has been refunded (partial or full)
     */
    REFUNDED("Refunded", "Payment refunded"),
    
    /**
     * Payment was charged back
     */
    CHARGEBACK("Chargeback", "Payment charged back"),
    
    /**
     * Payment is overdue
     */
    OVERDUE("Overdue", "Payment overdue");

    private final String displayName;
    private final String description;

    PaymentStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Determines if payment is complete
     */
    public boolean isPaymentComplete() {
        return this == PAID;
    }

    /**
     * Determines if payment has started
     */
    public boolean hasPaymentStarted() {
        return this != PENDING;
    }

    /**
     * Determines if payment is in progress
     */
    public boolean isInProgress() {
        return this == PROCESSING;
    }

    /**
     * Determines if payment has failed
     */
    public boolean hasFailed() {
        return this == FAILED || this == CHARGEBACK;
    }

    /**
     * Determines if payment allows refunds
     */
    public boolean isRefundable() {
        return this == PAID || this == PARTIAL;
    }

    /**
     * Determines if additional payment can be collected
     */
    public boolean canCollectAdditionalPayment() {
        return this == PENDING || this == PARTIAL || this == FAILED;
    }

    /**
     * Get valid next states from current payment status
     */
    public PaymentStatus[] getValidNextStates() {
        switch (this) {
            case PENDING:
                return new PaymentStatus[]{PROCESSING, PARTIAL, PAID, FAILED, OVERDUE};
            case PROCESSING:
                return new PaymentStatus[]{PAID, FAILED, PARTIAL};
            case PARTIAL:
                return new PaymentStatus[]{PROCESSING, PAID, FAILED, REFUNDED, OVERDUE};
            case PAID:
                return new PaymentStatus[]{REFUNDED, CHARGEBACK};
            case FAILED:
                return new PaymentStatus[]{PENDING, PROCESSING, PARTIAL, PAID};
            case OVERDUE:
                return new PaymentStatus[]{PROCESSING, PARTIAL, PAID, FAILED};
            case REFUNDED:
            case CHARGEBACK:
                return new PaymentStatus[]{}; // Final states typically
            default:
                return new PaymentStatus[]{};
        }
    }

    /**
     * Check if transition to target payment status is valid
     */
    public boolean canTransitionTo(PaymentStatus targetStatus) {
        PaymentStatus[] validStates = getValidNextStates();
        for (PaymentStatus validState : validStates) {
            if (validState == targetStatus) {
                return true;
            }
        }
        return false;
    }
}