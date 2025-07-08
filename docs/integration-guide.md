# Uhuru Booking Modules - Integration Guide

## Table of Contents

1. [Quick Start](#quick-start)
2. [Architecture Overview](#architecture-overview)
3. [Backend Integration](#backend-integration)
4. [Frontend Integration](#frontend-integration)
5. [Database Setup](#database-setup)
6. [Configuration](#configuration)
7. [Customization](#customization)
8. [Industry-Specific Adaptations](#industry-specific-adaptations)
9. [Production Deployment](#production-deployment)
10. [Troubleshooting](#troubleshooting)

## Quick Start

### Prerequisites

- **Backend**: Java 17+, Spring Boot 3.x, PostgreSQL 12+, Redis 6+
- **Frontend**: Node.js 18+, React 18+, TypeScript 4.5+
- **Database**: PostgreSQL or MySQL (with minor adaptations)

### 5-Minute Setup

1. **Install the core module**:
   ```xml
   <dependency>
       <groupId>com.uhuru.booking</groupId>
       <artifactId>booking-engine-core</artifactId>
       <version>1.0.0</version>
   </dependency>
   ```

2. **Install React components**:
   ```bash
   npm install @uhuru/booking-react-components
   ```

3. **Run database migrations**:
   ```sql
   -- Apply the schema from packages/database-schema/migrations/
   \\i V001__Create_booking_tables.sql
   ```

4. **Basic configuration**:
   ```yaml
   # application.yml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/bookings
     data:
       redis:
         host: localhost
         port: 6379
   
   uhuru:
     booking:
       default-currency: USD
       cache-ttl: 3600
   ```

5. **Start using**:
   ```typescript
   import { BookingWizard } from '@uhuru/booking-react-components';
   
   function App() {
     return <BookingWizard onComplete={handleBooking} />;
   }
   ```

## Architecture Overview

### Module Structure

```
@uhuru/booking-modules
├── core/                    # Spring Boot backend engine
├── react-components/        # React UI components
├── database-schema/         # SQL migrations and schema
├── workflow/               # Business logic engine
└── types/                  # Shared TypeScript definitions
```

### Integration Patterns

#### 1. **Full Stack Integration** (Recommended)
Complete booking system with backend API and React frontend.

#### 2. **Backend Only**
Use only the Spring Boot module with your existing frontend.

#### 3. **Frontend Only**
Use React components with your existing backend API.

#### 4. **Custom Adapter**
Adapt the modules to work with your existing systems.

## Backend Integration

### Spring Boot Auto-Configuration

The booking engine provides auto-configuration for seamless Spring Boot integration:

```java
// Application.java
@SpringBootApplication
@EnableBookingEngine  // Enables auto-configuration
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### Manual Configuration

For custom setups, configure the booking service manually:

```java
// BookingConfig.java
@Configuration
@EnableJpaRepositories(basePackages = \"com.uhuru.booking.repository\")
@EntityScan(basePackages = \"com.uhuru.booking.entity\")
public class BookingConfig {

    @Bean
    public BookingService bookingService(
        BookingRepository repository,
        RedisTemplate<String, Object> redisTemplate
    ) {
        return new BookingService(repository, redisTemplate);
    }

    @Bean
    public BookingController bookingController(BookingService service) {
        return new BookingController(service);
    }
}
```

### Custom Business Logic

Extend the booking service for industry-specific requirements:

```java
// HotelBookingService.java
@Service
public class HotelBookingService extends BookingService {
    
    @Override
    public Booking createBooking(Booking booking) {
        // Add hotel-specific validation
        validateRoomAvailability(booking);
        
        // Call parent implementation
        Booking savedBooking = super.createBooking(booking);
        
        // Send to Property Management System
        pmsIntegration.syncBooking(savedBooking);
        
        return savedBooking;
    }
    
    private void validateRoomAvailability(Booking booking) {
        // Hotel-specific availability checking
        boolean available = roomService.isAvailable(
            booking.getProductId(),
            booking.getTravelDate(),
            booking.getCheckOutDate()
        );
        
        if (!available) {
            throw new BookingException(\"Room not available\");
        }
    }
}
```

### API Customization

Add custom endpoints while maintaining core functionality:

```java
// CustomBookingController.java
@RestController
@RequestMapping(\"/api/v1/bookings\")
public class CustomBookingController extends BookingController {
    
    @PostMapping(\"/{id}/check-in\")
    public ResponseEntity<Booking> checkIn(
        @PathVariable Long id,
        @RequestBody CheckInRequest request
    ) {
        Booking booking = bookingService.checkIn(id, request);
        return ResponseEntity.ok(booking);
    }
    
    @GetMapping(\"/revenue/summary\")
    public ResponseEntity<RevenueSummary> getRevenueSummary(
        @RequestParam String period
    ) {
        RevenueSummary summary = bookingService.getRevenueSummary(period);
        return ResponseEntity.ok(summary);
    }
}
```

## Frontend Integration

### Basic React Integration

```typescript
// BookingPage.tsx
import React from 'react';
import { 
  BookingWizard, 
  BookingFormConfig 
} from '@uhuru/booking-react-components';

const config: BookingFormConfig = {
  enableMultiStep: true,
  showParticipantDetails: true,
  allowedBookingTypes: ['TOUR', 'ACCOMMODATION'],
  supportedCurrencies: ['USD', 'EUR', 'ZAR']
};

export const BookingPage: React.FC = () => {
  const handleBookingComplete = (booking) => {
    console.log('Booking created:', booking);
    // Handle success (redirect, show confirmation, etc.)
  };

  const handleBookingError = (error) => {
    console.error('Booking failed:', error);
    // Handle error (show message, retry options, etc.)
  };

  return (
    <div className=\"container mx-auto p-6\">
      <h1 className=\"text-3xl font-bold mb-6\">Create Booking</h1>
      
      <BookingWizard
        config={config}
        onComplete={handleBookingComplete}
        onError={handleBookingError}
      />
    </div>
  );
};
```

### Next.js Integration

```typescript
// pages/booking/new.tsx
import dynamic from 'next/dynamic';

// Dynamic import to avoid SSR issues
const BookingWizard = dynamic(
  () => import('@uhuru/booking-react-components').then(mod => mod.BookingWizard),
  { ssr: false }
);

export default function NewBookingPage() {
  return (
    <div>
      <BookingWizard
        config={{
          theme: 'light',
          enableAutoSave: true
        }}
        onComplete={(booking) => {
          // Redirect to confirmation page
          router.push(`/booking/${booking.id}/confirmation`);
        }}
      />
    </div>
  );
}
```

### Vue.js Integration

```vue
<!-- BookingForm.vue -->
<template>
  <div class=\"booking-form\">
    <div id=\"booking-wizard\"></div>
  </div>
</template>

<script setup lang=\"ts\">
import { onMounted, ref } from 'vue';
import { createBookingWizard } from '@uhuru/booking-react-components/vue-adapter';

const wizardContainer = ref<HTMLElement>();

onMounted(() => {
  createBookingWizard(wizardContainer.value, {
    config: {
      enableMultiStep: true,
      showPaymentSection: true
    },
    onComplete: (booking) => {
      console.log('Booking completed:', booking);
    }
  });
});
</script>
```

### Angular Integration

```typescript
// booking-wizard.component.ts
import { Component, OnInit, ViewChild, ElementRef } from '@angular/core';
import { createBookingWizard } from '@uhuru/booking-react-components/angular-adapter';

@Component({
  selector: 'app-booking-wizard',
  template: '<div #wizardContainer></div>'
})
export class BookingWizardComponent implements OnInit {
  @ViewChild('wizardContainer', { static: true }) 
  wizardContainer!: ElementRef;

  ngOnInit() {
    createBookingWizard(this.wizardContainer.nativeElement, {
      config: {
        enableMultiStep: true,
        theme: 'light'
      },
      onComplete: (booking) => {
        console.log('Booking completed:', booking);
      }
    });
  }
}
```

## Database Setup

### PostgreSQL Setup (Recommended)

```sql
-- 1. Create database
CREATE DATABASE booking_system;

-- 2. Create user
CREATE USER booking_user WITH PASSWORD 'secure_password';

-- 3. Grant permissions
GRANT ALL PRIVILEGES ON DATABASE booking_system TO booking_user;

-- 4. Apply migrations
\\i packages/database-schema/migrations/V001__Create_booking_tables.sql
```

### MySQL Adaptation

```sql
-- MySQL-specific modifications
-- Change BIGSERIAL to BIGINT AUTO_INCREMENT
-- Change TEXT to LONGTEXT
-- Adjust timestamp handling

CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_reference VARCHAR(50) UNIQUE NOT NULL,
    -- ... rest of fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### Database Performance Tuning

```sql
-- Additional indexes for high-volume systems
CREATE INDEX CONCURRENTLY idx_booking_complex_search 
ON bookings (status, travel_date, partner_id) 
WHERE deleted = FALSE;

-- Partitioning for large datasets (PostgreSQL)
CREATE TABLE bookings_y2024 PARTITION OF bookings
FOR VALUES FROM ('2024-01-01') TO ('2025-01-01');

-- Archive old bookings
CREATE TABLE bookings_archive (LIKE bookings INCLUDING ALL);
```

## Configuration

### Application Properties

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/booking_system
    username: booking_user
    password: ${DB_PASSWORD}
    
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:}
      
  cache:
    type: redis
    redis:
      time-to-live: 3600000 # 1 hour

uhuru:
  booking:
    # Default settings
    default-currency: USD
    advance-booking-days: 365
    cancellation-hours: 24
    
    # Cache configuration
    cache:
      bookings-ttl: 3600
      search-results-ttl: 300
      
    # Payment settings
    payment:
      methods: [CARD, BANK_TRANSFER, MOBILE_MONEY]
      default-method: CARD
      
    # Notification settings
    notifications:
      email:
        enabled: true
        template-path: classpath:templates/email/
      sms:
        enabled: false
        provider: twilio
        
    # Business rules
    validation:
      require-participant-documents: false
      minimum-advance-hours: 2
      maximum-participants: 50
```

### Environment Variables

```bash
# Database
DB_PASSWORD=secure_password
DB_MAX_CONNECTIONS=20

# Redis
REDIS_HOST=redis.example.com
REDIS_PASSWORD=redis_password

# Booking Configuration
BOOKING_DEFAULT_CURRENCY=USD
BOOKING_MAX_ADVANCE_DAYS=365

# External Integrations
PAYMENT_GATEWAY_KEY=pk_live_...
SMS_PROVIDER_TOKEN=...
EMAIL_SMTP_HOST=smtp.example.com
```

## Customization

### Custom Fields

Add industry-specific fields to bookings:

```java
// CustomBooking.java
@Entity
@Table(name = \"bookings\")
public class CustomBooking extends Booking {
    
    @Column(name = \"room_type\")
    private String roomType;
    
    @Column(name = \"bed_preference\")
    private String bedPreference;
    
    @Column(name = \"loyalty_member_id\")
    private String loyaltyMemberId;
    
    // Custom getters and setters
}
```

### Custom Validation

```java
// CustomBookingValidator.java
@Component
public class CustomBookingValidator implements BookingValidator {
    
    @Override
    public ValidationResult validate(Booking booking) {
        ValidationResult result = new ValidationResult();
        
        // Industry-specific validation
        if (isHotelBooking(booking)) {
            validateHotelSpecificRules(booking, result);
        }
        
        return result;
    }
    
    private void validateHotelSpecificRules(Booking booking, ValidationResult result) {
        // Check minimum stay requirements
        if (getStayDuration(booking) < getMinimumStay()) {
            result.addError(\"Minimum stay requirement not met\");
        }
        
        // Validate room availability
        if (!isRoomAvailable(booking)) {
            result.addError(\"Selected room type not available\");
        }
    }
}
```

### Custom UI Components

```typescript
// CustomBookingForm.tsx
import { BookingWizard, BookingFormConfig } from '@uhuru/booking-react-components';
import { HotelRoomSelector } from './HotelRoomSelector';

const hotelConfig: BookingFormConfig = {
  customFields: [
    {
      name: 'roomType',
      label: 'Room Type',
      type: 'custom',
      component: HotelRoomSelector
    }
  ]
};

export const HotelBookingForm = () => {
  return (
    <BookingWizard
      config={hotelConfig}
      customComponents={{
        roomSelector: HotelRoomSelector
      }}
    />
  );
};
```

### Workflow Customization

```java
// CustomBookingWorkflow.java
@Component
public class CustomBookingWorkflow extends BookingWorkflow {
    
    @Override
    protected void onBookingConfirmed(Booking booking) {
        super.onBookingConfirmed(booking);
        
        // Custom actions on confirmation
        sendWelcomeEmail(booking);
        updateInventory(booking);
        notifyPartners(booking);
    }
    
    @Override
    protected boolean canCancel(Booking booking) {
        // Custom cancellation rules
        long hoursUntilService = Duration.between(
            LocalDateTime.now(),
            booking.getTravelDate().atStartOfDay()
        ).toHours();
        
        return hoursUntilService >= getCancellationHours(booking);
    }
}
```

## Industry-Specific Adaptations

### Tourism & Travel

```java
// TourBookingAdapter.java
@Service
public class TourBookingAdapter extends BookingService {
    
    @Override
    public Booking createBooking(Booking booking) {
        // Add tour-specific validation
        validateTourCapacity(booking);
        validateWeatherConditions(booking);
        
        Booking savedBooking = super.createBooking(booking);
        
        // Tour-specific actions
        assignTourGuide(savedBooking);
        bookTransportation(savedBooking);
        
        return savedBooking;
    }
}
```

### Event Management

```typescript
// EventBookingConfig.ts
const eventConfig: BookingFormConfig = {
  allowedBookingTypes: ['EVENT'],
  customFields: [
    {
      name: 'ticketType',
      label: 'Ticket Type',
      type: 'select',
      options: ['General Admission', 'VIP', 'Student', 'Senior']
    },
    {
      name: 'seatingPreference',
      label: 'Seating Preference',
      type: 'select',
      options: ['Front', 'Middle', 'Back', 'Accessible']
    }
  ]
};
```

### Healthcare

```java
// AppointmentBookingService.java
@Service
public class AppointmentBookingService extends BookingService {
    
    @Override
    public Booking createBooking(Booking booking) {
        // Healthcare-specific validation
        validateProviderAvailability(booking);
        validateInsuranceEligibility(booking);
        
        Booking appointment = super.createBooking(booking);
        
        // Send appointment reminders
        scheduleReminders(appointment);
        
        return appointment;
    }
}
```

## Production Deployment

### Docker Configuration

```dockerfile
# Dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/booking-service.jar app.jar

EXPOSE 8080

ENTRYPOINT [\"java\", \"-jar\", \"app.jar\"]
```

```yaml
# docker-compose.yml
version: '3.8'

services:
  booking-service:
    build: .
    ports:
      - \"8080:8080\"
    environment:
      - SPRING_PROFILES_ACTIVE=production
      - DB_HOST=postgres
      - REDIS_HOST=redis
    depends_on:
      - postgres
      - redis
    restart: unless-stopped

  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: booking_system
      POSTGRES_USER: booking_user
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    restart: unless-stopped

  redis:
    image: redis:7-alpine
    command: redis-server --requirepass ${REDIS_PASSWORD}
    volumes:
      - redis_data:/data
    restart: unless-stopped

volumes:
  postgres_data:
  redis_data:
```

### Kubernetes Deployment

```yaml
# k8s-deployment.yml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: booking-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: booking-service
  template:
    metadata:
      labels:
        app: booking-service
    spec:
      containers:
      - name: booking-service
        image: uhuru/booking-service:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: DB_HOST
          value: postgres-service
        - name: REDIS_HOST
          value: redis-service
        resources:
          requests:
            memory: \"512Mi\"
            cpu: \"250m\"
          limits:
            memory: \"1Gi\"
            cpu: \"500m\"
```

### Monitoring and Observability

```yaml
# application.yml (production)
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus
  endpoint:
    health:
      show-details: always
  metrics:
    export:
      prometheus:
        enabled: true

logging:
  level:
    com.uhuru.booking: INFO
    org.springframework.cache: DEBUG
  pattern:
    console: \"%d{yyyy-MM-dd HH:mm:ss} - %msg%n\"
    file: \"%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n\"
```

### Performance Optimization

```java
// CacheConfiguration.java
@Configuration
@EnableCaching
public class CacheConfiguration {
    
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(1))
            .serializeKeysWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new GenericJackson2JsonRedisSerializer()));
                
        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(config)
            .build();
    }
}
```

## Troubleshooting

### Common Issues

#### 1. Database Connection Issues

```bash
# Check database connectivity
pg_isready -h localhost -p 5432 -U booking_user

# Verify database exists
psql -h localhost -p 5432 -U booking_user -d booking_system -c \"\\dt\"
```

#### 2. Redis Connection Issues

```bash
# Test Redis connection
redis-cli -h localhost -p 6379 ping

# Check Redis memory usage
redis-cli info memory
```

#### 3. Booking Creation Failures

```java
// Add debug logging
@Slf4j
@Service
public class BookingService {
    
    public Booking createBooking(Booking booking) {
        log.debug(\"Creating booking: {}\", booking);
        
        try {
            validateBooking(booking);
            return repository.save(booking);
        } catch (Exception e) {
            log.error(\"Failed to create booking: {}\", e.getMessage(), e);
            throw new BookingException(\"Unable to create booking\", e);
        }
    }
}
```

#### 4. Performance Issues

```sql
-- Check slow queries
SELECT query, mean_time, calls, total_time
FROM pg_stat_statements
ORDER BY mean_time DESC
LIMIT 10;

-- Analyze table statistics
ANALYZE bookings;
VACUUM ANALYZE bookings;
```

### Debug Configuration

```yaml
# application-debug.yml
logging:
  level:
    com.uhuru.booking: DEBUG
    org.springframework.data.jpa: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE

spring:
  jpa:
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        use_sql_comments: true
```

### Health Checks

```java
// CustomHealthIndicator.java
@Component
public class BookingHealthIndicator implements HealthIndicator {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Override
    public Health health() {
        try {
            long count = bookingRepository.count();
            return Health.up()
                .withDetail(\"total_bookings\", count)
                .withDetail(\"status\", \"operational\")
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail(\"error\", e.getMessage())
                .build();
        }
    }
}
```

This comprehensive integration guide provides everything needed to successfully integrate the Uhuru Booking Modules into your application, from basic setup to advanced customization and production deployment.