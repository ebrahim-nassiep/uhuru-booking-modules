# Express.js Hotel Booking Example

This example demonstrates how to integrate the Uhuru Booking Modules into an Express.js application for hotel room reservations.

## Overview

The hotel booking system adapts the core booking functionality for hotel-specific use cases:
- Room availability checking
- Multiple room types and rates
- Guest preferences and special requests
- Check-in/check-out workflow
- Property management system integration

## Quick Start

```bash
# Install dependencies
npm install

# Set up environment variables
cp .env.example .env

# Run database migrations
npm run migrate

# Start the development server
npm run dev
```

## Project Structure

```
express-hotel/
├── src/
│   ├── config/          # Database and app configuration
│   ├── controllers/     # Route handlers
│   ├── middleware/      # Express middleware
│   ├── models/          # Database models
│   ├── routes/          # API routes
│   ├── services/        # Business logic
│   └── utils/           # Helper functions
├── tests/               # Test files
├── migrations/          # Database migrations
└── public/              # Static assets
```

## Configuration

### Environment Variables

```env
# Database
DATABASE_URL=postgresql://user:password@localhost:5432/hotel_booking
REDIS_URL=redis://localhost:6379

# Booking Module Configuration
BOOKING_DEFAULT_CURRENCY=USD
BOOKING_ADVANCE_DAYS=365
BOOKING_CANCELLATION_HOURS=24

# Hotel Specific
HOTEL_PROPERTY_ID=hotel_001
HOTEL_DEFAULT_CHECKIN=15:00
HOTEL_DEFAULT_CHECKOUT=11:00
```

### Booking Adapter Configuration

```typescript
// src/config/booking.ts
import { BookingFormConfig } from '@uhuru/booking-react-components';

export const hotelBookingConfig: BookingFormConfig = {
  enableMultiStep: true,
  showParticipantDetails: true,
  showPaymentSection: true,
  showLocationFields: false, // Hotels have fixed locations
  
  allowedBookingTypes: ['ACCOMMODATION'],
  supportedCurrencies: ['USD', 'EUR', 'GBP'],
  
  customFields: [
    {
      name: 'roomType',
      label: 'Room Type',
      type: 'select',
      required: true,
      options: ['Standard', 'Deluxe', 'Suite', 'Executive']
    },
    {
      name: 'bedPreference',
      label: 'Bed Preference',
      type: 'select',
      options: ['King', 'Queen', 'Twin', 'No Preference']
    },
    {
      name: 'floorPreference',
      label: 'Floor Preference',
      type: 'select',
      options: ['Low Floor', 'High Floor', 'No Preference']
    }
  ],
  
  theme: 'light',
  primaryColor: '#1e40af'
};
```

## API Endpoints

### Booking Management

```http
GET    /api/bookings              # List all bookings
POST   /api/bookings              # Create new booking
GET    /api/bookings/:id          # Get booking details
PUT    /api/bookings/:id          # Update booking
DELETE /api/bookings/:id          # Cancel booking

# Hotel-specific endpoints
GET    /api/rooms/availability    # Check room availability
GET    /api/rooms/types           # Get room types and rates
POST   /api/bookings/:id/checkin  # Check-in guest
POST   /api/bookings/:id/checkout # Check-out guest
```

### Room Management

```http
GET    /api/rooms                 # List all rooms
GET    /api/rooms/:id             # Get room details
PUT    /api/rooms/:id/status      # Update room status
GET    /api/rates                 # Get current rates
```

## Implementation Example

### Hotel Booking Controller

```typescript
// src/controllers/bookingController.ts
import { Request, Response } from 'express';
import { BookingService } from '@uhuru/booking-engine-core';
import { HotelAdapter } from '../services/HotelAdapter';

export class HotelBookingController {
  constructor(
    private bookingService: BookingService,
    private hotelAdapter: HotelAdapter
  ) {}

  async createBooking(req: Request, res: Response) {
    try {
      const bookingRequest = req.body;
      
      // Check room availability
      const availability = await this.hotelAdapter.checkAvailability(
        bookingRequest.roomType,
        {
          checkIn: bookingRequest.serviceDate,
          checkOut: bookingRequest.endDate
        }
      );

      if (!availability.available) {
        return res.status(400).json({
          error: 'Room not available for selected dates'
        });
      }

      // Create booking with hotel-specific adaptations
      const booking = await this.hotelAdapter.createBooking({
        ...bookingRequest,
        items: [{
          itemType: 'ACCOMMODATION',
          itemId: availability.roomId,
          itemName: `${bookingRequest.roomType} Room`,
          quantity: 1,
          unitPrice: availability.rate,
          totalPrice: availability.totalCost,
          currency: bookingRequest.currency || 'USD',
          date: bookingRequest.serviceDate,
          metadata: {
            roomType: bookingRequest.roomType,
            checkInTime: process.env.HOTEL_DEFAULT_CHECKIN,
            checkOutTime: process.env.HOTEL_DEFAULT_CHECKOUT
          }
        }]
      });

      res.status(201).json({ booking });
    } catch (error) {
      res.status(500).json({ error: error.message });
    }
  }

  async checkIn(req: Request, res: Response) {
    try {
      const { id } = req.params;
      const { roomNumber, guestSignature } = req.body;

      const booking = await this.hotelAdapter.processCheckIn(id, {
        roomNumber,
        guestSignature,
        checkInTime: new Date().toISOString()
      });

      res.json({ booking });
    } catch (error) {
      res.status(500).json({ error: error.message });
    }
  }
}
```

### Hotel Adapter Service

```typescript
// src/services/HotelAdapter.ts
import { BookingAdapter, Booking, CreateBookingRequest } from '@uhuru/booking-engine-core';

interface RoomAvailability {
  available: boolean;
  roomId: string;
  roomType: string;
  rate: number;
  totalCost: number;
}

interface CheckInData {
  roomNumber: string;
  guestSignature?: string;
  checkInTime: string;
}

export class HotelAdapter implements BookingAdapter {
  constructor(private coreBookingService: BookingService) {}

  async checkAvailability(
    roomType: string,
    dates: { checkIn: string; checkOut: string }
  ): Promise<RoomAvailability> {
    // Implementation for checking room availability
    // This would integrate with your hotel's property management system
    
    const availableRooms = await this.queryAvailableRooms(roomType, dates);
    
    if (availableRooms.length === 0) {
      return { available: false, roomId: '', roomType, rate: 0, totalCost: 0 };
    }

    const room = availableRooms[0];
    const nights = this.calculateNights(dates.checkIn, dates.checkOut);
    const rate = await this.getRoomRate(roomType, dates.checkIn);
    
    return {
      available: true,
      roomId: room.id,
      roomType: room.type,
      rate: rate,
      totalCost: rate * nights
    };
  }

  async processCheckIn(bookingId: string, checkInData: CheckInData): Promise<Booking> {
    // Update booking status to IN_PROGRESS
    const booking = await this.coreBookingService.updateBookingStatus(
      bookingId,
      'IN_PROGRESS'
    );

    // Record check-in details
    await this.coreBookingService.addBookingComment(bookingId, {
      comment: `Guest checked in to room ${checkInData.roomNumber}`,
      commentType: 'OPERATIONS',
      createdBy: 'system',
      createdAt: checkInData.checkInTime,
      isInternal: false
    });

    return booking;
  }

  async processCheckOut(bookingId: string): Promise<Booking> {
    // Update booking status to COMPLETED
    const booking = await this.coreBookingService.updateBookingStatus(
      bookingId,
      'COMPLETED'
    );

    return booking;
  }

  private async queryAvailableRooms(roomType: string, dates: any) {
    // Query your hotel's room inventory
    // This is hotel-specific implementation
    return [];
  }

  private calculateNights(checkIn: string, checkOut: string): number {
    const start = new Date(checkIn);
    const end = new Date(checkOut);
    const diffTime = Math.abs(end.getTime() - start.getTime());
    return Math.ceil(diffTime / (1000 * 60 * 60 * 24));
  }

  private async getRoomRate(roomType: string, date: string): Promise<number> {
    // Get current room rates
    // This would typically integrate with a revenue management system
    const baseRates = {
      'Standard': 120,
      'Deluxe': 180,
      'Suite': 350,
      'Executive': 280
    };
    
    return baseRates[roomType] || 120;
  }
}
```

## Frontend Integration

### React Booking Form

```typescript
// src/components/HotelBookingForm.tsx
import React from 'react';
import { BookingWizard } from '@uhuru/booking-react-components';
import { hotelBookingConfig } from '../config/booking';

export const HotelBookingForm: React.FC = () => {
  const handleBookingComplete = (booking) => {
    console.log('Hotel booking created:', booking);
    // Redirect to confirmation page or show success message
  };

  return (
    <div className=\"max-w-4xl mx-auto p-6\">
      <h1 className=\"text-3xl font-bold mb-6\">Book Your Stay</h1>
      
      <BookingWizard
        config={hotelBookingConfig}
        onComplete={handleBookingComplete}
        onCancel={() => window.history.back()}
      />
    </div>
  );
};
```

## Testing

```bash
# Run all tests
npm test

# Run integration tests
npm run test:integration

# Run specific test suite
npm test -- --grep \"Hotel Booking\"
```

### Example Test

```typescript
// tests/booking.test.ts
import request from 'supertest';
import { app } from '../src/app';

describe('Hotel Booking API', () => {
  it('should create a hotel booking', async () => {
    const bookingData = {
      customerFirstName: 'John',
      customerLastName: 'Doe',
      customerEmail: 'john@example.com',
      customerPhone: '+1234567890',
      serviceDate: '2024-08-15',
      endDate: '2024-08-17',
      roomType: 'Deluxe',
      participants: [
        {
          firstName: 'John',
          lastName: 'Doe',
          participantType: 'ADULT'
        }
      ]
    };

    const response = await request(app)
      .post('/api/bookings')
      .send(bookingData)
      .expect(201);

    expect(response.body.booking).toMatchObject({
      bookingType: 'ACCOMMODATION',
      status: 'PENDING',
      customerFirstName: 'John'
    });
  });
});
```

## Deployment

### Docker

```dockerfile
# Dockerfile
FROM node:18-alpine

WORKDIR /app

COPY package*.json ./
RUN npm ci --only=production

COPY . .
RUN npm run build

EXPOSE 3000

CMD [\"npm\", \"start\"]
```

### Environment Configuration

```yaml
# docker-compose.yml
version: '3.8'
services:
  hotel-booking:
    build: .
    ports:
      - \"3000:3000\"
    environment:
      - DATABASE_URL=postgresql://postgres:password@db:5432/hotel_booking
      - REDIS_URL=redis://redis:6379
    depends_on:
      - db
      - redis

  db:
    image: postgres:15
    environment:
      - POSTGRES_DB=hotel_booking
      - POSTGRES_PASSWORD=password
    volumes:
      - postgres_data:/var/lib/postgresql/data

  redis:
    image: redis:7-alpine

volumes:
  postgres_data:
```

## Integration with Hotel Systems

### Property Management System (PMS)

```typescript
// src/integrations/PMSIntegration.ts
export class PMSIntegration {
  async syncBooking(booking: Booking) {
    // Send booking data to PMS
    await this.pmsClient.createReservation({
      reservationId: booking.bookingReference,
      guestName: booking.customerFirstName + ' ' + booking.customerLastName,
      checkIn: booking.serviceDate,
      checkOut: booking.endDate,
      roomType: booking.items[0]?.metadata?.roomType,
      rate: booking.totalAmount
    });
  }

  async updateRoomStatus(roomNumber: string, status: string) {
    await this.pmsClient.updateRoom(roomNumber, { status });
  }
}
```

This example demonstrates a complete hotel booking integration using the Uhuru Booking Modules, showing how the core booking functionality can be adapted for hotel-specific requirements while maintaining the robust foundation of the original system.