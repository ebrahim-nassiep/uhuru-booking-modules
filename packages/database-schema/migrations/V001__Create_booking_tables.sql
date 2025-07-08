-- =================================================================
-- Uhuru Booking System - Database Schema V1.0.0
-- =================================================================
-- Complete booking management schema extracted from Uhuru Travel Platform
-- Designed for reuse across tourism, hospitality, event management,
-- and service-based applications.
--
-- Features:
-- - Multi-currency support
-- - Status workflow management  
-- - Audit trail tracking
-- - Participant management
-- - Payment integration
-- - Performance optimized indexing
-- =================================================================

-- Drop tables if they exist (for clean re-deployment)
DROP TABLE IF EXISTS booking_status_history CASCADE;
DROP TABLE IF EXISTS booking_payments CASCADE;
DROP TABLE IF EXISTS booking_participants CASCADE;
DROP TABLE IF EXISTS bookings CASCADE;

-- =================================================================
-- Main Bookings Table
-- =================================================================
CREATE TABLE bookings (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Booking Identification
    booking_reference VARCHAR(50) UNIQUE NOT NULL,
    
    -- External References (customize based on your domain)
    partner_id BIGINT,
    agent_id BIGINT, 
    product_id BIGINT NOT NULL,
    
    -- Booking Dates
    booking_date DATE NOT NULL DEFAULT CURRENT_DATE,
    travel_date DATE NOT NULL, -- Renamed to service_date for broader applicability
    check_in_date DATE,
    check_out_date DATE,
    
    -- Participant Counts
    adults_count INTEGER NOT NULL DEFAULT 1 CHECK (adults_count >= 1),
    children_count INTEGER NOT NULL DEFAULT 0 CHECK (children_count >= 0),
    infants_count INTEGER NOT NULL DEFAULT 0 CHECK (infants_count >= 0),
    
    -- Pricing (15,2 precision for international currencies)
    unit_price DECIMAL(15,2) NOT NULL CHECK (unit_price >= 0),
    quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity >= 1),
    subtotal DECIMAL(15,2) NOT NULL CHECK (subtotal >= 0),
    tax_amount DECIMAL(15,2) NOT NULL DEFAULT 0 CHECK (tax_amount >= 0),
    discount_amount DECIMAL(15,2) NOT NULL DEFAULT 0 CHECK (discount_amount >= 0),
    commission_amount DECIMAL(15,2) NOT NULL DEFAULT 0 CHECK (commission_amount >= 0),
    total_amount DECIMAL(15,2) NOT NULL CHECK (total_amount >= 0),
    currency_code VARCHAR(3) NOT NULL DEFAULT 'USD',
    
    -- Status Management
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' 
        CHECK (status IN ('PENDING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'NO_SHOW', 'REFUNDED')),
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (payment_status IN ('PENDING', 'PARTIAL', 'PAID', 'REFUNDED', 'FAILED', 'PROCESSING', 'OVERDUE')),
    confirmation_status VARCHAR(20) DEFAULT 'PENDING',
    
    -- Customer Information
    customer_first_name VARCHAR(100) NOT NULL,
    customer_last_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    customer_phone VARCHAR(50),
    customer_nationality VARCHAR(50),
    
    -- Special Requirements
    special_requests TEXT,
    dietary_requirements TEXT,
    accessibility_requirements TEXT,
    
    -- Status Timestamps
    confirmed_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    
    -- Cancellation Information
    cancellation_reason TEXT,
    cancelled_by BIGINT,
    refund_amount DECIMAL(15,2) DEFAULT 0 CHECK (refund_amount >= 0),
    
    -- Metadata
    source VARCHAR(50) DEFAULT 'DIRECT',
    notes TEXT,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100)
);

-- =================================================================
-- Booking Participants Table
-- =================================================================
CREATE TABLE booking_participants (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Foreign Key
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    
    -- Participant Information
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(50),
    date_of_birth DATE,
    nationality VARCHAR(50),
    
    -- Travel Documents
    passport_number VARCHAR(50),
    passport_expiry DATE,
    document_type VARCHAR(20) DEFAULT 'PASSPORT',
    
    -- Participant Classification
    participant_type VARCHAR(20) NOT NULL DEFAULT 'ADULT'
        CHECK (participant_type IN ('ADULT', 'CHILD', 'INFANT', 'SENIOR', 'STUDENT')),
    
    -- Special Requirements
    special_requirements TEXT,
    medical_conditions TEXT,
    
    -- Emergency Contact
    emergency_contact_name VARCHAR(100),
    emergency_contact_phone VARCHAR(50),
    emergency_contact_relationship VARCHAR(50),
    
    -- Metadata
    participant_order INTEGER DEFAULT 1,
    is_lead_participant BOOLEAN DEFAULT FALSE,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);

-- =================================================================
-- Booking Payments Table
-- =================================================================
CREATE TABLE booking_payments (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Foreign Key
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    
    -- Payment Information
    amount DECIMAL(15,2) NOT NULL CHECK (amount > 0),
    currency_code VARCHAR(3) NOT NULL DEFAULT 'USD',
    payment_method VARCHAR(20) NOT NULL DEFAULT 'CARD'
        CHECK (payment_method IN ('CASH', 'CARD', 'BANK_TRANSFER', 'MOBILE_MONEY', 'DIGITAL_WALLET', 'OTHER')),
    
    -- Payment Status
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'REFUNDED', 'CANCELLED')),
    
    -- Transaction Details
    transaction_reference VARCHAR(100),
    payment_reference VARCHAR(100),
    external_transaction_id VARCHAR(255),
    payment_gateway VARCHAR(50),
    
    -- Timestamps
    payment_date TIMESTAMP,
    processed_at TIMESTAMP,
    
    -- Processing Information
    processed_by VARCHAR(100),
    processor_response TEXT,
    failure_reason TEXT,
    
    -- Metadata
    notes TEXT,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);

-- =================================================================
-- Booking Status History Table (Audit Trail)
-- =================================================================
CREATE TABLE booking_status_history (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Foreign Key
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    
    -- Status Change Information
    previous_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    
    -- Change Details
    changed_by BIGINT,
    change_reason TEXT,
    change_notes TEXT,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100)
);

-- =================================================================
-- Performance Indexes
-- =================================================================

-- Bookings table indexes
CREATE INDEX idx_booking_reference ON bookings(booking_reference);
CREATE INDEX idx_booking_partner ON bookings(partner_id) WHERE partner_id IS NOT NULL;
CREATE INDEX idx_booking_product ON bookings(product_id);
CREATE INDEX idx_booking_agent ON bookings(agent_id) WHERE agent_id IS NOT NULL;
CREATE INDEX idx_booking_status ON bookings(status);
CREATE INDEX idx_booking_payment_status ON bookings(payment_status);
CREATE INDEX idx_booking_travel_date ON bookings(travel_date);
CREATE INDEX idx_booking_created ON bookings(created_at);
CREATE INDEX idx_booking_customer_email ON bookings(customer_email);
CREATE INDEX idx_booking_currency ON bookings(currency_code);
CREATE INDEX idx_booking_deleted ON bookings(deleted) WHERE deleted = FALSE;

-- Composite indexes for common queries
CREATE INDEX idx_booking_status_date ON bookings(status, travel_date);
CREATE INDEX idx_booking_partner_date ON bookings(partner_id, travel_date) WHERE partner_id IS NOT NULL;
CREATE INDEX idx_booking_customer_date ON bookings(customer_email, travel_date);

-- Participants table indexes
CREATE INDEX idx_participant_booking ON booking_participants(booking_id);
CREATE INDEX idx_participant_type ON booking_participants(participant_type);
CREATE INDEX idx_participant_lead ON booking_participants(is_lead_participant) WHERE is_lead_participant = TRUE;

-- Payments table indexes
CREATE INDEX idx_payment_booking ON booking_payments(booking_id);
CREATE INDEX idx_payment_status ON booking_payments(status);
CREATE INDEX idx_payment_method ON booking_payments(payment_method);
CREATE INDEX idx_payment_date ON booking_payments(payment_date);
CREATE INDEX idx_payment_reference ON booking_payments(payment_reference) WHERE payment_reference IS NOT NULL;

-- Status history indexes
CREATE INDEX idx_status_history_booking ON booking_status_history(booking_id);
CREATE INDEX idx_status_history_created ON booking_status_history(created_at);
CREATE INDEX idx_status_history_status ON booking_status_history(new_status);

-- =================================================================
-- Functions and Triggers
-- =================================================================

-- Function to update the updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Triggers for automatic timestamp updates
CREATE TRIGGER update_bookings_updated_at 
    BEFORE UPDATE ON bookings 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_participants_updated_at 
    BEFORE UPDATE ON booking_participants 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_payments_updated_at 
    BEFORE UPDATE ON booking_payments 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Function to calculate booking totals
CREATE OR REPLACE FUNCTION calculate_booking_totals()
RETURNS TRIGGER AS $$
BEGIN
    -- Calculate subtotal
    NEW.subtotal = NEW.unit_price * NEW.quantity;
    
    -- Calculate total amount
    NEW.total_amount = NEW.subtotal + 
                      COALESCE(NEW.tax_amount, 0) - 
                      COALESCE(NEW.discount_amount, 0);
    
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Trigger for automatic total calculation
CREATE TRIGGER calculate_booking_totals_trigger
    BEFORE INSERT OR UPDATE OF unit_price, quantity, tax_amount, discount_amount ON bookings
    FOR EACH ROW EXECUTE FUNCTION calculate_booking_totals();

-- =================================================================
-- Views for Common Queries
-- =================================================================

-- Active bookings view (non-deleted, active statuses)
CREATE VIEW active_bookings AS
SELECT b.*,
       (SELECT COUNT(*) FROM booking_participants bp WHERE bp.booking_id = b.id) as participant_count,
       (SELECT COALESCE(SUM(amount), 0) FROM booking_payments bp WHERE bp.booking_id = b.id AND bp.status = 'COMPLETED') as amount_paid
FROM bookings b
WHERE b.deleted = FALSE 
  AND b.status NOT IN ('CANCELLED', 'REFUNDED');

-- Booking summary view with financial totals
CREATE VIEW booking_summary AS
SELECT 
    DATE_TRUNC('month', travel_date) as month,
    status,
    currency_code,
    COUNT(*) as booking_count,
    SUM(total_amount) as total_revenue,
    AVG(total_amount) as average_booking_value,
    SUM(CASE WHEN payment_status = 'PAID' THEN total_amount ELSE 0 END) as paid_revenue
FROM bookings
WHERE deleted = FALSE
GROUP BY DATE_TRUNC('month', travel_date), status, currency_code
ORDER BY month DESC;

-- =================================================================
-- Comments for Documentation
-- =================================================================

COMMENT ON TABLE bookings IS 'Main booking records with customer information, pricing, and status management';
COMMENT ON TABLE booking_participants IS 'Individual participants/travelers for each booking';
COMMENT ON TABLE booking_payments IS 'Payment transactions and processing records';
COMMENT ON TABLE booking_status_history IS 'Audit trail for all booking status changes';

COMMENT ON COLUMN bookings.booking_reference IS 'Unique human-readable booking identifier';
COMMENT ON COLUMN bookings.travel_date IS 'Date when service is scheduled (renamed from travel_date for broader applicability)';
COMMENT ON COLUMN bookings.total_amount IS 'Final amount including taxes and discounts';
COMMENT ON COLUMN bookings.currency_code IS 'ISO 4217 currency code (e.g., USD, EUR, ZAR)';

-- =================================================================
-- Migration Complete
-- =================================================================

-- Insert initial data if needed (see separate sample-data files)
-- This schema is now ready for use across different industries:
-- - Tourism & Travel (tours, transfers, activities)
-- - Hospitality (hotels, restaurants, resorts)  
-- - Event Management (conferences, concerts, workshops)
-- - Professional Services (consultations, appointments)
-- - Equipment Rental (vehicles, tools, equipment)