package com.uhuru.booking.entity;

/**
 * Booking Status Enumeration
 * 
 * Represents the lifecycle states of a booking from creation to completion.
 * This enum provides a standardized status workflow that can be used across
 * different industries while maintaining flexibility for custom extensions.
 * 
 * @author Uhuru Travel Platform
 * @version 1.0.0
 */
public enum BookingStatus {
    
    /**
     * Initial state when booking is created but not yet confirmed
     */
    PENDING("Pending", "Booking awaiting confirmation"),
    
    /**
     * Booking has been confirmed and is active
     */
    CONFIRMED("Confirmed", "Booking confirmed and active"),
    
    /**
     * Service has started (e.g., guest checked in, tour started)
     */
    IN_PROGRESS("In Progress", "Service in progress"),
    
    /**
     * Service has been completed successfully
     */
    COMPLETED("Completed", "Service completed successfully"),
    
    /**
     * Booking was cancelled before service delivery
     */
    CANCELLED("Cancelled", "Booking cancelled"),
    
    /**
     * Customer did not show up for confirmed booking
     */
    NO_SHOW("No Show", "Customer did not show up"),
    
    /**
     * Booking was refunded (partial or full)
     */
    REFUNDED("Refunded", "Booking refunded");

    private final String displayName;
    private final String description;

    BookingStatus(String displayName, String description) {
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
     * Determines if the booking can be cancelled from current status
     */
    public boolean isCancellable() {
        return this == PENDING || this == CONFIRMED;
    }

    /**
     * Determines if the booking can be modified from current status
     */
    public boolean isModifiable() {
        return this == PENDING;
    }

    /**
     * Determines if the booking is in a final state
     */
    public boolean isFinalState() {
        return this == COMPLETED || this == CANCELLED || 
               this == NO_SHOW || this == REFUNDED;
    }

    /**
     * Determines if the booking represents active business
     */
    public boolean isActive() {
        return this == CONFIRMED || this == IN_PROGRESS;
    }

    /**
     * Get valid next states from current status
     */
    public BookingStatus[] getValidNextStates() {
        switch (this) {
            case PENDING:
                return new BookingStatus[]{CONFIRMED, CANCELLED};
            case CONFIRMED:
                return new BookingStatus[]{IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW};
            case IN_PROGRESS:
                return new BookingStatus[]{COMPLETED, CANCELLED};
            case COMPLETED:
                return new BookingStatus[]{REFUNDED};
            case CANCELLED:
            case NO_SHOW:
            case REFUNDED:
                return new BookingStatus[]{}; // Final states
            default:
                return new BookingStatus[]{};
        }
    }

    /**
     * Check if transition to target status is valid
     */
    public boolean canTransitionTo(BookingStatus targetStatus) {
        BookingStatus[] validStates = getValidNextStates();
        for (BookingStatus validState : validStates) {
            if (validState == targetStatus) {
                return true;
            }
        }
        return false;
    }
}