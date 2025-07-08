package com.uhuru.booking.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Core Booking Entity - Reusable booking management system
 * 
 * This entity represents a complete booking with customer information,
 * pricing, status management, and audit trails. Designed for reuse
 * across tourism, hospitality, event management, and service industries.
 * 
 * Key Features:
 * - Multi-currency support
 * - Status workflow management
 * - Audit trail tracking
 * - Participant management
 * - Payment integration
 * - Special requirements handling
 * 
 * @author Uhuru Travel Platform
 * @version 1.0.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Entity
@Table(name = "bookings", indexes = {
    @Index(name = "idx_booking_reference", columnList = "booking_reference", unique = true),
    @Index(name = "idx_booking_partner", columnList = "partner_id"),
    @Index(name = "idx_booking_product", columnList = "product_id"),
    @Index(name = "idx_booking_agent", columnList = "agent_id"),
    @Index(name = "idx_booking_status", columnList = "status"),
    @Index(name = "idx_booking_payment_status", columnList = "payment_status"),
    @Index(name = "idx_booking_travel_date", columnList = "travel_date"),
    @Index(name = "idx_booking_created", columnList = "created_at"),
    @Index(name = "idx_booking_customer_email", columnList = "customer_email")
})
public class Booking extends BaseEntity {

    @NotBlank(message = "Booking reference is required")
    @Column(name = "booking_reference", unique = true, nullable = false, length = 50)
    private String bookingReference;

    // External entity references - customize based on your domain
    @Column(name = "partner_id")
    private Long partnerId;

    @Column(name = "agent_id")
    private Long agentId;

    @NotNull(message = "Product/Service ID is required")
    @Column(name = "product_id", nullable = false)
    private Long productId;

    // Booking dates
    @NotNull(message = "Booking date is required")
    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @NotNull(message = "Service date is required")
    @Column(name = "travel_date", nullable = false)
    private LocalDate travelDate;

    @Column(name = "check_in_date")
    private LocalDate checkInDate;

    @Column(name = "check_out_date")
    private LocalDate checkOutDate;

    // Participant counts
    @NotNull(message = "Number of adults is required")
    @Min(value = 1, message = "At least one adult is required")
    @Column(name = "adults_count", nullable = false)
    private Integer adultsCount;

    @Min(value = 0, message = "Number of children cannot be negative")
    @Builder.Default
    @Column(name = "children_count", nullable = false)
    private Integer childrenCount = 0;

    @Min(value = 0, message = "Number of infants cannot be negative")
    @Builder.Default
    @Column(name = "infants_count", nullable = false)
    private Integer infantsCount = 0;

    @Formula("adults_count + children_count + infants_count")
    private Integer totalParticipants;

    // Pricing information
    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", message = "Unit price must be positive")
    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Builder.Default
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    @NotNull(message = "Subtotal is required")
    @DecimalMin(value = "0.00", message = "Subtotal must be positive")
    @Column(name = "subtotal", nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;

    @DecimalMin(value = "0.00", message = "Tax amount cannot be negative")
    @Builder.Default
    @Column(name = "tax_amount", precision = 15, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "Discount amount cannot be negative")
    @Builder.Default
    @Column(name = "discount_amount", precision = 15, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "Commission amount cannot be negative")
    @Builder.Default
    @Column(name = "commission_amount", precision = 15, scale = 2)
    private BigDecimal commissionAmount = BigDecimal.ZERO;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.00", message = "Total amount must be positive")
    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @NotNull(message = "Currency is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "currency_code", nullable = false, length = 3)
    private Currency currencyCode;

    // Status and workflow
    @NotNull(message = "Booking status is required")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "status", nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    @NotNull(message = "Payment status is required")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Builder.Default
    @Column(name = "confirmation_status", length = 20)
    private String confirmationStatus = "PENDING";

    // Customer information
    @NotBlank(message = "Customer first name is required")
    @Size(max = 100, message = "Customer first name must be less than 100 characters")
    @Column(name = "customer_first_name", nullable = false, length = 100)
    private String customerFirstName;

    @NotBlank(message = "Customer last name is required")
    @Size(max = 100, message = "Customer last name must be less than 100 characters")
    @Column(name = "customer_last_name", nullable = false, length = 100)
    private String customerLastName;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Customer email must be valid")
    @Size(max = 255, message = "Customer email must be less than 255 characters")
    @Column(name = "customer_email", nullable = false, length = 255)
    private String customerEmail;

    @Size(max = 50, message = "Customer phone must be less than 50 characters")
    @Column(name = "customer_phone", length = 50)
    private String customerPhone;

    @Size(max = 50, message = "Customer nationality must be less than 50 characters")
    @Column(name = "customer_nationality", length = 50)
    private String customerNationality;

    // Special requirements
    @Column(name = "special_requests", columnDefinition = "TEXT")
    private String specialRequests;

    @Column(name = "dietary_requirements", columnDefinition = "TEXT")
    private String dietaryRequirements;

    @Column(name = "accessibility_requirements", columnDefinition = "TEXT")
    private String accessibilityRequirements;

    // Timestamps
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    // Cancellation information
    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Column(name = "cancelled_by")
    private Long cancelledBy;

    @DecimalMin(value = "0.00", message = "Refund amount cannot be negative")
    @Builder.Default
    @Column(name = "refund_amount", precision = 15, scale = 2)
    private BigDecimal refundAmount = BigDecimal.ZERO;

    // Metadata
    @Builder.Default
    @Column(name = "source", length = 50)
    private String source = "DIRECT";

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Related entities - managed as separate entities
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<BookingParticipant> participants = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<BookingPayment> payments = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<BookingStatusHistory> statusHistory = new ArrayList<>();

    @PrePersist
    protected void prePersist() {
        if (bookingReference == null) {
            bookingReference = generateBookingReference();
        }
        if (bookingDate == null) {
            bookingDate = LocalDate.now();
        }
        calculateTotals();
    }

    @PreUpdate
    protected void preUpdate() {
        calculateTotals();
    }

    /**
     * Generates a unique booking reference code
     * Format: BK{timestamp}{random}
     */
    private String generateBookingReference() {
        return "BK" + System.currentTimeMillis() % 1000000 + 
               UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    /**
     * Calculates total amounts based on unit price and quantity
     * Includes tax calculations and discount applications
     */
    private void calculateTotals() {
        if (unitPrice != null && quantity != null) {
            subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
            
            totalAmount = subtotal
                .add(taxAmount != null ? taxAmount : BigDecimal.ZERO)
                .subtract(discountAmount != null ? discountAmount : BigDecimal.ZERO);
        }
    }

    // Business logic helper methods
    public String getCustomerFullName() {
        return customerFirstName + " " + customerLastName;
    }

    public boolean isPending() {
        return status == BookingStatus.PENDING;
    }

    public boolean isConfirmed() {
        return status == BookingStatus.CONFIRMED;
    }

    public boolean isCancelled() {
        return status == BookingStatus.CANCELLED;
    }

    public boolean isCompleted() {
        return status == BookingStatus.COMPLETED;
    }

    public boolean isPaid() {
        return paymentStatus == PaymentStatus.PAID;
    }

    // Entity relationship helpers
    public void addParticipant(BookingParticipant participant) {
        participants.add(participant);
        participant.setBooking(this);
    }

    public void removeParticipant(BookingParticipant participant) {
        participants.remove(participant);
        participant.setBooking(null);
    }

    public void addPayment(BookingPayment payment) {
        payments.add(payment);
        payment.setBooking(this);
    }

    public void addStatusHistory(BookingStatusHistory history) {
        statusHistory.add(history);
        history.setBooking(this);
    }
}