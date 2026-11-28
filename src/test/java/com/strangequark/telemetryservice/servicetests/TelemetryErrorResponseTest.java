package com.strangequark.telemetryservice.servicetests;

import com.strangequark.telemetryservice.event.TelemetryEvent;
import com.strangequark.telemetryservice.event.TelemetryEventRepository;
import com.strangequark.telemetryservice.telemetry.TelemetryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TelemetryErrorResponseTest {
    private TelemetryService telemetryService;
    private TelemetryEventRepository telemetryEventRepository;

    @BeforeEach
    void setup() {
        telemetryEventRepository = mock(TelemetryEventRepository.class);
        telemetryService = new TelemetryService();

        ReflectionTestUtils.setField(telemetryService, "telemetryEventRepository", telemetryEventRepository);
        ReflectionTestUtils.setField(telemetryService, "authserviceIntegration", false);
    }

    @Test
    void missingServiceNameReturnsBadRequestTest() {
        TelemetryEvent telemetryEvent = new TelemetryEvent(null, "test-event", LocalDateTime.now());

        ResponseEntity<?> response = telemetryService.createEvent(telemetryEvent);

        assertEquals(400, response.getStatusCode().value());
        assertEquals("Failed to create telemetry event: Service name must not be null", response.getBody());
        verifyNoInteractions(telemetryEventRepository);
    }

    @Test
    void missingEventTypeReturnsBadRequestTest() {
        TelemetryEvent telemetryEvent = new TelemetryEvent("test-service", null, LocalDateTime.now());

        ResponseEntity<?> response = telemetryService.createEvent(telemetryEvent);

        assertEquals(400, response.getStatusCode().value());
        assertEquals("Failed to create telemetry event: Event type must not be null", response.getBody());
        verifyNoInteractions(telemetryEventRepository);
    }

    @Test
    void databaseFailureReturnsInternalServerErrorTest() {
        TelemetryEvent telemetryEvent = new TelemetryEvent("test-service", "test-event", LocalDateTime.now());
        when(telemetryEventRepository.save(telemetryEvent))
                .thenThrow(new DataAccessResourceFailureException("Internal database connection details"));

        ResponseEntity<?> response = telemetryService.createEvent(telemetryEvent);

        assertEquals(500, response.getStatusCode().value());
        assertEquals("Failed to create telemetry event", response.getBody());
        verify(telemetryEventRepository).save(telemetryEvent);
    }
}
