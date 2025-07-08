// Core booking types extracted from Uhuru Travel Platform
// Reusable across tourism, hospitality, and service industries

export type BookingStatus = 
  | 'PENDING'
  | 'CONFIRMED'
  | 'IN_PROGRESS'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'NO_SHOW'
  | 'REFUNDED';

export type BookingType = 
  | 'TOUR'
  | 'ACCOMMODATION'
  | 'TRANSPORTATION'
  | 'PACKAGE'
  | 'SERVICE'
  | 'EVENT'
  | 'RENTAL'
  | 'CUSTOM';

export type PaymentStatus = 
  | 'PENDING'
  | 'PARTIAL'
  | 'PAID'
  | 'REFUNDED'
  | 'FAILED'
  | 'PROCESSING'
  | 'OVERDUE';

export type ParticipantType = 
  | 'ADULT'
  | 'CHILD'
  | 'INFANT'
  | 'SENIOR'
  | 'STUDENT';

export type Currency = 
  | 'USD' | 'EUR' | 'GBP' | 'ZAR' | 'KES' | 'TZS' 
  | 'UGX' | 'RWF' | 'ETB' | 'GHS' | 'NGN' | 'EGP' 
  | 'MAD' | 'AUD' | 'CAD' | 'CHF' | 'JPY' | 'CNY' 
  | 'INR' | 'THB';

export interface Participant {
  id?: string;
  firstName: string;
  lastName: string;
  email?: string;
  phone?: string;
  dateOfBirth?: string;
  nationality?: string;
  documentNumber?: string;
  documentExpiry?: string;
  participantType: ParticipantType;
  specialRequirements?: string[];
  emergencyContact?: {
    name: string;
    phone: string;
    relationship: string;
  };
}

export interface BookingItem {
  id?: string;
  itemType: 'PRODUCT' | 'SERVICE' | 'RESOURCE' | 'ADDON';
  itemId: string;
  itemName: string;
  description?: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  currency: Currency;
  date: string;
  duration?: number;
  location?: string;
  notes?: string;
  metadata?: Record<string, any>;
}

export interface PaymentRecord {
  id?: string;
  amount: number;
  currency: Currency;
  paymentMethod: 'CASH' | 'CARD' | 'BANK_TRANSFER' | 'MOBILE_MONEY' | 'DIGITAL_WALLET' | 'OTHER';
  paymentDate: string;
  reference?: string;
  status: PaymentStatus;
  notes?: string;
  processedBy?: string;
  transactionId?: string;
}

export interface BookingComment {
  id?: string;
  comment: string;
  commentType: 'GENERAL' | 'INTERNAL' | 'CUSTOMER' | 'OPERATIONS' | 'BILLING';
  createdBy: string;
  createdAt: string;
  isInternal: boolean;
  attachments?: string[];
}

export interface Booking {
  id?: string;
  bookingReference: string;
  bookingType: BookingType;
  status: BookingStatus;
  
  // Customer Information
  customerFirstName: string;
  customerLastName: string;
  customerEmail: string;
  customerPhone: string;
  customerAddress?: string;
  customerNationality?: string;
  
  // Participants
  participants: Participant[];
  leadParticipant?: Participant;
  
  // Booking Details
  bookingDate: string;
  serviceDate: string; // Renamed from travelDate for broader applicability
  endDate?: string;     // Renamed from returnDate
  duration?: number;    // Duration in hours or days
  
  // Items and Pricing
  items: BookingItem[];
  subtotal: number;
  taxAmount: number;
  discountAmount: number;
  totalAmount: number;
  currency: Currency;
  
  // Payments
  payments: PaymentRecord[];
  paymentStatus: PaymentStatus;
  amountPaid: number;
  amountDue: number;
  
  // Comments and Communication
  comments: BookingComment[];
  
  // Special Requirements
  specialRequests?: string;
  dietaryRequirements?: string;
  accessibilityRequirements?: string;
  
  // Location Information
  pickupLocation?: string;
  dropoffLocation?: string;
  serviceLocations?: string[];
  
  // Metadata
  createdBy: string;
  createdAt: string;
  updatedAt: string;
  confirmedAt?: string;
  cancelledAt?: string;
  cancellationReason?: string;
  
  // External References
  partnerId?: string;
  agentId?: string;
  source?: string;
  notes?: string;
  internalNotes?: string;
}

// Request/Response Types
export interface CreateBookingRequest {
  bookingType: BookingType;
  customerFirstName: string;
  customerLastName: string;
  customerEmail: string;
  customerPhone: string;
  customerAddress?: string;
  participants: Omit<Participant, 'id'>[];
  serviceDate: string;
  endDate?: string;
  items: Omit<BookingItem, 'id'>[];
  specialRequests?: string;
  dietaryRequirements?: string;
  accessibilityRequirements?: string;
  pickupLocation?: string;
  dropoffLocation?: string;
  serviceLocations?: string[];
  notes?: string;
  partnerId?: string;
  agentId?: string;
  source?: string;
}

export interface UpdateBookingRequest {
  status?: BookingStatus;
  customerFirstName?: string;
  customerLastName?: string;
  customerEmail?: string;
  customerPhone?: string;
  customerAddress?: string;
  participants?: Participant[];
  serviceDate?: string;
  endDate?: string;
  items?: BookingItem[];
  specialRequests?: string;
  dietaryRequirements?: string;
  accessibilityRequirements?: string;
  pickupLocation?: string;
  dropoffLocation?: string;
  serviceLocations?: string[];
  notes?: string;
  internalNotes?: string;
}

export interface BookingFilters {
  status?: BookingStatus[];
  bookingType?: BookingType[];
  dateFrom?: string;
  dateTo?: string;
  customerName?: string;
  bookingReference?: string;
  partnerId?: string;
  agentId?: string;
  paymentStatus?: PaymentStatus[];
  search?: string;
  page?: number;
  limit?: number;
  sortBy?: string;
  sortOrder?: 'asc' | 'desc';
}

export interface BookingSearchResult {
  bookings: Booking[];
  total: number;
  page: number;
  limit: number;
  totalPages: number;
}

export interface BookingStats {
  totalBookings: number;
  confirmedBookings: number;
  pendingBookings: number;
  cancelledBookings: number;
  totalRevenue: number;
  averageBookingValue: number;
  currency: Currency;
  period: string;
}

// Configuration Types
export interface BookingFormConfig {
  // Form behavior
  enableMultiStep?: boolean;
  enableAutoSave?: boolean;
  showProgressIndicator?: boolean;
  
  // Field visibility
  showParticipantDetails?: boolean;
  showPaymentSection?: boolean;
  showSpecialRequirements?: boolean;
  showLocationFields?: boolean;
  
  // Validation
  requireParticipantDocuments?: boolean;
  requireEmergencyContacts?: boolean;
  minimumAdvanceBooking?: number; // days
  
  // Customization
  customFields?: Array<{
    name: string;
    label: string;
    type: 'text' | 'number' | 'date' | 'select' | 'textarea';
    required?: boolean;
    options?: string[];
  }>;
  
  // Business rules
  allowedBookingTypes?: BookingType[];
  supportedCurrencies?: Currency[];
  paymentMethods?: string[];
  
  // UI customization
  theme?: 'light' | 'dark' | 'auto';
  primaryColor?: string;
  borderRadius?: 'none' | 'sm' | 'md' | 'lg' | 'xl';
}

// Validation schemas and utilities
export interface ValidationError {
  field: string;
  message: string;
  code?: string;
}

export interface BookingValidationResult {
  isValid: boolean;
  errors: ValidationError[];
  warnings?: ValidationError[];
}

// Event types for booking workflow
export interface BookingEvent {
  type: 'created' | 'updated' | 'confirmed' | 'cancelled' | 'completed' | 'payment_received';
  booking: Booking;
  timestamp: string;
  userId?: string;
  metadata?: Record<string, any>;
}

export type BookingEventHandler = (event: BookingEvent) => void | Promise<void>;

// Status options for UI components
export const BOOKING_STATUS_OPTIONS = [
  { value: 'PENDING', label: 'Pending', color: 'yellow' },
  { value: 'CONFIRMED', label: 'Confirmed', color: 'green' },
  { value: 'IN_PROGRESS', label: 'In Progress', color: 'blue' },
  { value: 'COMPLETED', label: 'Completed', color: 'gray' },
  { value: 'CANCELLED', label: 'Cancelled', color: 'red' },
  { value: 'NO_SHOW', label: 'No Show', color: 'orange' },
  { value: 'REFUNDED', label: 'Refunded', color: 'purple' }
] as const;

export const PAYMENT_STATUS_OPTIONS = [
  { value: 'PENDING', label: 'Pending', color: 'yellow' },
  { value: 'PARTIAL', label: 'Partial', color: 'orange' },
  { value: 'PAID', label: 'Paid', color: 'green' },
  { value: 'REFUNDED', label: 'Refunded', color: 'purple' },
  { value: 'FAILED', label: 'Failed', color: 'red' },
  { value: 'PROCESSING', label: 'Processing', color: 'blue' },
  { value: 'OVERDUE', label: 'Overdue', color: 'red' }
] as const;

export const BOOKING_TYPE_OPTIONS = [
  { value: 'TOUR', label: 'Tour' },
  { value: 'ACCOMMODATION', label: 'Accommodation' },
  { value: 'TRANSPORTATION', label: 'Transportation' },
  { value: 'PACKAGE', label: 'Package' },
  { value: 'SERVICE', label: 'Service' },
  { value: 'EVENT', label: 'Event' },
  { value: 'RENTAL', label: 'Rental' },
  { value: 'CUSTOM', label: 'Custom' }
] as const;