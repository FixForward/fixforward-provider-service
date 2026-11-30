package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.entity.Technician;
import com.fixforward.provider.domain.entity.TechnicianAvailabilitySettings;
import com.fixforward.provider.domain.entity.TechnicianWeeklyAvailability;
import com.fixforward.provider.domain.entity.TechnicianAvailabilityException;
import com.fixforward.provider.domain.entity.TechnicianAvailabilityExceptionInterval;
import com.fixforward.provider.domain.enums.AvailabilityExceptionType;
import com.fixforward.provider.dto.*;
import com.fixforward.provider.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TechnicianAvailabilityServiceTest {

    @Mock
    private TechnicianRepository technicianRepository;

    @Mock
    private TechnicianAvailabilitySettingsRepository settingsRepository;

    @Mock
    private TechnicianWeeklyAvailabilityRepository weeklyRepository;

    @Mock
    private TechnicianAvailabilityExceptionRepository exceptionRepository;

    @Mock
    private TechnicianAvailabilityExceptionIntervalRepository intervalRepository;

    @InjectMocks
    private TechnicianAvailabilityService service;

    private UUID providerId;
    private UUID technicianId;
    private Technician technician;
    private Provider provider;

    @BeforeEach
    void setUp() throws Exception {
        providerId = UUID.randomUUID();
        technicianId = UUID.randomUUID();

        provider = new Provider(
                "Test Business",
                "Test Owner",
                "owner@example.com",
                "+12345678901",
                "Description",
                "123 Main Street",
                "Hyderabad",
                "Telangana",
                "500001");

        technician = new Technician(
                provider,
                "John",
                "Smith",
                "john@example.com",
                "+12345678901");

        setField(provider, "id", providerId);
        setField(technician, "id", technicianId);
    }

    // --------------------------------------------------------
    // SETTINGS
    // --------------------------------------------------------

    @Test
    void updateSettingsCreatesSettingsWhenAbsent() {
        TechnicianAvailabilitySettingsRequest request =
                request(TechnicianAvailabilitySettingsRequest.class,
                        "timezone", "Asia/Kolkata");

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(settingsRepository.findById(technicianId))
                .thenReturn(Optional.empty());

        when(settingsRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TechnicianAvailabilitySettingsResponse response =
                service.updateSettings(providerId, technicianId, request);

        assertEquals("Asia/Kolkata", response.getTimezone());
        verify(settingsRepository).save(any(TechnicianAvailabilitySettings.class));
    }

    @Test
    void updateSettingsUpdatesExistingSettings() throws Exception {
        TechnicianAvailabilitySettings existing =
                new TechnicianAvailabilitySettings(technician, "UTC");

        TechnicianAvailabilitySettingsRequest request =
                request(TechnicianAvailabilitySettingsRequest.class,
                        "timezone", "Asia/Kolkata");

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(settingsRepository.findById(technicianId))
                .thenReturn(Optional.of(existing));

        when(settingsRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TechnicianAvailabilitySettingsResponse response =
                service.updateSettings(providerId, technicianId, request);

        assertEquals("Asia/Kolkata", response.getTimezone());
        assertEquals("Asia/Kolkata", existing.getTimezone());
    }

    @Test
    void updateSettingsRejectsInvalidTimezone() {
        TechnicianAvailabilitySettingsRequest request =
                request(TechnicianAvailabilitySettingsRequest.class,
                        "timezone", "Invalid/Timezone");

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        assertThrows(ResponseStatusException.class,
                () -> service.updateSettings(providerId, technicianId, request));

        verify(settingsRepository, never()).save(any());
    }

    @Test
    void updateSettingsRejectsNullTimezone() {
        TechnicianAvailabilitySettingsRequest request =
                request(TechnicianAvailabilitySettingsRequest.class,
                        "timezone", null);

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        assertThrows(ResponseStatusException.class,
                () -> service.updateSettings(providerId, technicianId, request));

        verify(settingsRepository, never()).save(any());
    }

    @Test
    void updateSettingsRejectsMissingTechnician() {
        TechnicianAvailabilitySettingsRequest request =
                request(TechnicianAvailabilitySettingsRequest.class,
                        "timezone", "UTC");

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> service.updateSettings(providerId, technicianId, request));

        verify(settingsRepository, never()).save(any());
    }

    @Test
    void getSettingsReturnsConfiguredTimezone() {
        TechnicianAvailabilitySettings settings =
                new TechnicianAvailabilitySettings(technician, "Asia/Kolkata");

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(settingsRepository.findById(technicianId))
                .thenReturn(Optional.of(settings));

        TechnicianAvailabilitySettingsResponse response =
                service.getSettings(providerId, technicianId);

        assertEquals("Asia/Kolkata", response.getTimezone());
    }

    @Test
    void getSettingsRejectsUnconfiguredSettings() {
        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(settingsRepository.findById(technicianId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getSettings(providerId, technicianId));

        assertEquals(404, exception.getStatusCode().value());
    }

    // --------------------------------------------------------
    // WEEKLY AVAILABILITY
    // --------------------------------------------------------

    @Test
    void getWeeklyAvailabilityReturnsSortedIntervals() {
        TechnicianWeeklyAvailability mondayLate =
                new TechnicianWeeklyAvailability(
                        technician, 1,
                        LocalTime.of(13, 0), LocalTime.of(17, 0));

        TechnicianWeeklyAvailability mondayEarly =
                new TechnicianWeeklyAvailability(
                        technician, 1,
                        LocalTime.of(9, 0), LocalTime.of(12, 0));

        TechnicianWeeklyAvailability tuesday =
                new TechnicianWeeklyAvailability(
                        technician, 2,
                        LocalTime.of(10, 0), LocalTime.of(14, 0));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(weeklyRepository.findAllByTechnician_Id(technicianId))
                .thenReturn(List.of(mondayLate, tuesday, mondayEarly));

        TechnicianWeeklyAvailabilityResponse response =
                service.getWeeklyAvailability(providerId, technicianId);

        assertEquals(3, response.getIntervals().size());
        assertEquals(1, response.getIntervals().get(0).getDayOfWeek());
        assertEquals(LocalTime.of(9, 0),
                response.getIntervals().get(0).getStartTime());
        assertEquals(LocalTime.of(13, 0),
                response.getIntervals().get(1).getStartTime());
        assertEquals(2, response.getIntervals().get(2).getDayOfWeek());
    }

    @Test
    void getWeeklyAvailabilityReturnsEmptyList() {
        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(weeklyRepository.findAllByTechnician_Id(technicianId))
                .thenReturn(List.of());

        TechnicianWeeklyAvailabilityResponse response =
                service.getWeeklyAvailability(providerId, technicianId);

        assertNotNull(response);
        assertTrue(response.getIntervals().isEmpty());
    }

    @Test
    void replaceWeeklyAvailabilityDeletesAndSavesReplacement() {
        TechnicianWeeklyAvailabilityIntervalRequest interval =
                request(TechnicianWeeklyAvailabilityIntervalRequest.class,
                        "dayOfWeek", 1,
                        "startTime", LocalTime.of(9, 0),
                        "endTime", LocalTime.of(17, 0));

        TechnicianWeeklyAvailabilityRequest weeklyRequest =
                request(TechnicianWeeklyAvailabilityRequest.class,
                        "intervals", List.of(interval));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(weeklyRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TechnicianWeeklyAvailabilityResponse response =
                service.replaceWeeklyAvailability(
                        providerId, technicianId, weeklyRequest);

        verify(weeklyRepository).deleteAllByTechnician_Id(technicianId);
        verify(weeklyRepository).flush();
        verify(weeklyRepository).saveAll(anyList());

        assertEquals(1, response.getIntervals().size());
        assertEquals(1, response.getIntervals().get(0).getDayOfWeek());
        assertEquals(LocalTime.of(9, 0),
                response.getIntervals().get(0).getStartTime());
    }

    @Test
    void replaceWeeklyAvailabilityRejectsNullIntervals() {
        TechnicianWeeklyAvailabilityRequest weeklyRequest =
                request(TechnicianWeeklyAvailabilityRequest.class,
                        "intervals", null);

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        assertThrows(ResponseStatusException.class,
                () -> service.replaceWeeklyAvailability(
                        providerId, technicianId, weeklyRequest));

        verify(weeklyRepository, never()).deleteAllByTechnician_Id(any());
        verify(weeklyRepository, never()).saveAll(anyList());
    }

    @Test
    void replaceWeeklyAvailabilityRejectsInvalidTimeRange() {
        TechnicianWeeklyAvailabilityIntervalRequest interval =
                request(TechnicianWeeklyAvailabilityIntervalRequest.class,
                        "dayOfWeek", 1,
                        "startTime", LocalTime.of(17, 0),
                        "endTime", LocalTime.of(9, 0));

        TechnicianWeeklyAvailabilityRequest weeklyRequest =
                request(TechnicianWeeklyAvailabilityRequest.class,
                        "intervals", List.of(interval));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        assertThrows(ResponseStatusException.class,
                () -> service.replaceWeeklyAvailability(
                        providerId, technicianId, weeklyRequest));

        verify(weeklyRepository, never()).deleteAllByTechnician_Id(any());
    }

    @Test
    void replaceWeeklyAvailabilityRejectsOverlappingIntervals() {
        TechnicianWeeklyAvailabilityIntervalRequest first =
                request(TechnicianWeeklyAvailabilityIntervalRequest.class,
                        "dayOfWeek", 1,
                        "startTime", LocalTime.of(9, 0),
                        "endTime", LocalTime.of(12, 0));

        TechnicianWeeklyAvailabilityIntervalRequest second =
                request(TechnicianWeeklyAvailabilityIntervalRequest.class,
                        "dayOfWeek", 1,
                        "startTime", LocalTime.of(11, 0),
                        "endTime", LocalTime.of(14, 0));

        TechnicianWeeklyAvailabilityRequest weeklyRequest =
                request(TechnicianWeeklyAvailabilityRequest.class,
                        "intervals", List.of(first, second));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        assertThrows(ResponseStatusException.class,
                () -> service.replaceWeeklyAvailability(
                        providerId, technicianId, weeklyRequest));

        verify(weeklyRepository, never()).deleteAllByTechnician_Id(any());
    }

    @Test
    void replaceWeeklyAvailabilityAllowsAdjacentIntervals() {
        TechnicianWeeklyAvailabilityIntervalRequest first =
                request(TechnicianWeeklyAvailabilityIntervalRequest.class,
                        "dayOfWeek", 1,
                        "startTime", LocalTime.of(9, 0),
                        "endTime", LocalTime.of(12, 0));

        TechnicianWeeklyAvailabilityIntervalRequest second =
                request(TechnicianWeeklyAvailabilityIntervalRequest.class,
                        "dayOfWeek", 1,
                        "startTime", LocalTime.of(12, 0),
                        "endTime", LocalTime.of(15, 0));

        TechnicianWeeklyAvailabilityRequest weeklyRequest =
                request(TechnicianWeeklyAvailabilityRequest.class,
                        "intervals", List.of(first, second));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(weeklyRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TechnicianWeeklyAvailabilityResponse response =
                service.replaceWeeklyAvailability(
                        providerId, technicianId, weeklyRequest);

        assertEquals(2, response.getIntervals().size());
        verify(weeklyRepository).deleteAllByTechnician_Id(technicianId);
    }

    // --------------------------------------------------------
    // DATE EXCEPTIONS
    // --------------------------------------------------------

    @Test
    void getExceptionsReturnsSortedDatesAndSortedIntervals() throws Exception {
        UUID firstExceptionId = UUID.randomUUID();
        UUID secondExceptionId = UUID.randomUUID();

        TechnicianAvailabilityException later =
                new TechnicianAvailabilityException(
                        technician, LocalDate.of(2026, 12, 20),
                        AvailabilityExceptionType.CUSTOM_HOURS);

        TechnicianAvailabilityException earlier =
                new TechnicianAvailabilityException(
                        technician, LocalDate.of(2026, 12, 10),
                        AvailabilityExceptionType.CUSTOM_HOURS);

        setField(later, "id", firstExceptionId);
        setField(earlier, "id", secondExceptionId);

        TechnicianAvailabilityExceptionInterval lateInterval =
                new TechnicianAvailabilityExceptionInterval(
                        later, LocalTime.of(13, 0), LocalTime.of(17, 0));

        TechnicianAvailabilityExceptionInterval earlyInterval =
                new TechnicianAvailabilityExceptionInterval(
                        earlier, LocalTime.of(9, 0), LocalTime.of(12, 0));

        TechnicianAvailabilityExceptionInterval laterEarlyInterval =
                new TechnicianAvailabilityExceptionInterval(
                        earlier, LocalTime.of(8, 0), LocalTime.of(9, 0));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(exceptionRepository.findAllByTechnician_Id(technicianId))
                .thenReturn(List.of(later, earlier));

        when(intervalRepository.findAllByAvailabilityException_Id(
                secondExceptionId))
                .thenReturn(List.of(earlyInterval, laterEarlyInterval));

        when(intervalRepository.findAllByAvailabilityException_Id(
                firstExceptionId))
                .thenReturn(List.of(lateInterval));

        List<TechnicianAvailabilityExceptionResponse> response =
                service.getExceptions(providerId, technicianId);

        assertEquals(2, response.size());
        assertEquals(LocalDate.of(2026, 12, 10),
                response.get(0).getExceptionDate());
        assertEquals(LocalTime.of(8, 0),
                response.get(0).getIntervals().get(0).getStartTime());
        assertEquals(LocalDate.of(2026, 12, 20),
                response.get(1).getExceptionDate());
    }

    @Test
    void replaceExceptionCreatesUnavailableExceptionWithoutIntervals()
            throws Exception {
        TechnicianAvailabilityExceptionRequest exceptionRequest =
                request(TechnicianAvailabilityExceptionRequest.class,
                        "exceptionDate", LocalDate.of(2026, 12, 25),
                        "exceptionType", AvailabilityExceptionType.UNAVAILABLE,
                        "intervals", List.of());

        UUID exceptionId = UUID.randomUUID();

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(exceptionRepository.findByTechnician_IdAndExceptionDate(
                technicianId, LocalDate.of(2026, 12, 25)))
                .thenReturn(Optional.empty());

        when(exceptionRepository.save(any()))
                .thenAnswer(invocation -> {
                    TechnicianAvailabilityException saved =
                            invocation.getArgument(0);
                    setField(saved, "id", exceptionId);
                    return saved;
                });

        when(intervalRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TechnicianAvailabilityExceptionResponse response =
                service.replaceException(
                        providerId, technicianId, exceptionRequest);

        assertEquals(LocalDate.of(2026, 12, 25), response.getExceptionDate());
        assertEquals(AvailabilityExceptionType.UNAVAILABLE,
                response.getExceptionType());
        assertTrue(response.getIntervals().isEmpty());

        verify(intervalRepository).saveAll(anyList());
    }

    @Test
    void replaceExceptionCreatesCustomHours() throws Exception {
        TechnicianAvailabilityExceptionIntervalRequest interval =
                request(TechnicianAvailabilityExceptionIntervalRequest.class,
                        "startTime", LocalTime.of(10, 0),
                        "endTime", LocalTime.of(14, 0));

        TechnicianAvailabilityExceptionRequest exceptionRequest =
                request(TechnicianAvailabilityExceptionRequest.class,
                        "exceptionDate", LocalDate.of(2026, 12, 25),
                        "exceptionType", AvailabilityExceptionType.CUSTOM_HOURS,
                        "intervals", List.of(interval));

        UUID exceptionId = UUID.randomUUID();

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(exceptionRepository.findByTechnician_IdAndExceptionDate(
                technicianId, LocalDate.of(2026, 12, 25)))
                .thenReturn(Optional.empty());

        when(exceptionRepository.save(any()))
                .thenAnswer(invocation -> {
                    TechnicianAvailabilityException saved =
                            invocation.getArgument(0);
                    setField(saved, "id", exceptionId);
                    return saved;
                });

        when(intervalRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(intervalRepository.findAllByAvailabilityException_Id(exceptionId))
                .thenReturn(List.of(
                        new TechnicianAvailabilityExceptionInterval(
                                new TechnicianAvailabilityException(
                                        technician, LocalDate.of(2026, 12, 25),
                                        AvailabilityExceptionType.CUSTOM_HOURS),
                                LocalTime.of(10, 0),
                                LocalTime.of(14, 0))));

        TechnicianAvailabilityExceptionResponse response =
                service.replaceException(
                        providerId, technicianId, exceptionRequest);

        assertEquals(AvailabilityExceptionType.CUSTOM_HOURS,
                response.getExceptionType());
        assertEquals(1, response.getIntervals().size());
        assertEquals(LocalTime.of(10, 0),
                response.getIntervals().get(0).getStartTime());
    }

    @Test
    void replaceExceptionRejectsUnavailableWithIntervals() {
        TechnicianAvailabilityExceptionIntervalRequest interval =
                request(TechnicianAvailabilityExceptionIntervalRequest.class,
                        "startTime", LocalTime.of(10, 0),
                        "endTime", LocalTime.of(14, 0));

        TechnicianAvailabilityExceptionRequest exceptionRequest =
                request(TechnicianAvailabilityExceptionRequest.class,
                        "exceptionDate", LocalDate.of(2026, 12, 25),
                        "exceptionType", AvailabilityExceptionType.UNAVAILABLE,
                        "intervals", List.of(interval));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        assertThrows(ResponseStatusException.class,
                () -> service.replaceException(
                        providerId, technicianId, exceptionRequest));

        verify(exceptionRepository, never()).save(any());
    }

    @Test
    void replaceExceptionRejectsCustomHoursWithoutIntervals() {
        TechnicianAvailabilityExceptionRequest exceptionRequest =
                request(TechnicianAvailabilityExceptionRequest.class,
                        "exceptionDate", LocalDate.of(2026, 12, 25),
                        "exceptionType", AvailabilityExceptionType.CUSTOM_HOURS,
                        "intervals", List.of());

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        assertThrows(ResponseStatusException.class,
                () -> service.replaceException(
                        providerId, technicianId, exceptionRequest));

        verify(exceptionRepository, never()).save(any());
    }

    @Test
    void replaceExceptionRejectsOverlappingIntervals() {
        TechnicianAvailabilityExceptionIntervalRequest first =
                request(TechnicianAvailabilityExceptionIntervalRequest.class,
                        "startTime", LocalTime.of(9, 0),
                        "endTime", LocalTime.of(12, 0));

        TechnicianAvailabilityExceptionIntervalRequest second =
                request(TechnicianAvailabilityExceptionIntervalRequest.class,
                        "startTime", LocalTime.of(11, 0),
                        "endTime", LocalTime.of(14, 0));

        TechnicianAvailabilityExceptionRequest exceptionRequest =
                request(TechnicianAvailabilityExceptionRequest.class,
                        "exceptionDate", LocalDate.of(2026, 12, 25),
                        "exceptionType", AvailabilityExceptionType.CUSTOM_HOURS,
                        "intervals", List.of(first, second));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        assertThrows(ResponseStatusException.class,
                () -> service.replaceException(
                        providerId, technicianId, exceptionRequest));

        verify(exceptionRepository, never()).save(any());
    }

    @Test
    void replaceExceptionRejectsInvalidInterval() {
        TechnicianAvailabilityExceptionIntervalRequest interval =
                request(TechnicianAvailabilityExceptionIntervalRequest.class,
                        "startTime", LocalTime.of(14, 0),
                        "endTime", LocalTime.of(10, 0));

        TechnicianAvailabilityExceptionRequest exceptionRequest =
                request(TechnicianAvailabilityExceptionRequest.class,
                        "exceptionDate", LocalDate.of(2026, 12, 25),
                        "exceptionType", AvailabilityExceptionType.CUSTOM_HOURS,
                        "intervals", List.of(interval));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        assertThrows(ResponseStatusException.class,
                () -> service.replaceException(
                        providerId, technicianId, exceptionRequest));

        verify(exceptionRepository, never()).save(any());
    }

    @Test
    void replaceExceptionReplacesExistingExceptionAndIntervals()
            throws Exception {
        UUID oldId = UUID.randomUUID();
        UUID newId = UUID.randomUUID();

        TechnicianAvailabilityException existing =
                new TechnicianAvailabilityException(
                        technician, LocalDate.of(2026, 12, 25),
                        AvailabilityExceptionType.CUSTOM_HOURS);

        setField(existing, "id", oldId);

        TechnicianAvailabilityExceptionIntervalRequest interval =
                request(TechnicianAvailabilityExceptionIntervalRequest.class,
                        "startTime", LocalTime.of(10, 0),
                        "endTime", LocalTime.of(14, 0));

        TechnicianAvailabilityExceptionRequest exceptionRequest =
                request(TechnicianAvailabilityExceptionRequest.class,
                        "exceptionDate", LocalDate.of(2026, 12, 25),
                        "exceptionType", AvailabilityExceptionType.CUSTOM_HOURS,
                        "intervals", List.of(interval));

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(exceptionRepository.findByTechnician_IdAndExceptionDate(
                technicianId, LocalDate.of(2026, 12, 25)))
                .thenReturn(Optional.of(existing));

        when(exceptionRepository.save(any()))
                .thenAnswer(invocation -> {
                    TechnicianAvailabilityException saved =
                            invocation.getArgument(0);
                    setField(saved, "id", newId);
                    return saved;
                });

        when(intervalRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TechnicianAvailabilityExceptionResponse response =
                service.replaceException(
                        providerId, technicianId, exceptionRequest);

        verify(intervalRepository)
                .deleteAllByAvailabilityException_Id(oldId);

        verify(exceptionRepository).delete(existing);
        verify(exceptionRepository).save(any());

        assertEquals(newId, response.getId());
    }

    @Test
    void deleteExceptionDeletesIntervalsAndException() throws Exception {
        UUID exceptionId = UUID.randomUUID();

        TechnicianAvailabilityException exception =
                new TechnicianAvailabilityException(
                        technician, LocalDate.of(2026, 12, 25),
                        AvailabilityExceptionType.UNAVAILABLE);

        setField(exception, "id", exceptionId);

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(exceptionRepository.findById(exceptionId))
                .thenReturn(Optional.of(exception));

        service.deleteException(providerId, technicianId, exceptionId);

        verify(intervalRepository)
                .deleteAllByAvailabilityException_Id(exceptionId);

        verify(exceptionRepository).delete(exception);
    }

    @Test
    void deleteExceptionRejectsMissingException() {
        UUID exceptionId = UUID.randomUUID();

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(exceptionRepository.findById(exceptionId))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> service.deleteException(
                        providerId, technicianId, exceptionId));

        verify(exceptionRepository, never()).delete(any());
    }

    @Test
    void deleteExceptionRejectsExceptionOwnedByAnotherTechnician()
            throws Exception {
        UUID exceptionId = UUID.randomUUID();
        UUID otherTechnicianId = UUID.randomUUID();

        Technician otherTechnician = new Technician(
                provider, "Other", "Technician",
                "other@example.com", "+12345678902");

        setField(otherTechnician, "id", otherTechnicianId);

        TechnicianAvailabilityException exception =
                new TechnicianAvailabilityException(
                        otherTechnician, LocalDate.of(2026, 12, 25),
                        AvailabilityExceptionType.UNAVAILABLE);

        setField(exception, "id", exceptionId);

        when(technicianRepository.findByIdAndProvider_Id(
                technicianId, providerId))
                .thenReturn(Optional.of(technician));

        when(exceptionRepository.findById(exceptionId))
                .thenReturn(Optional.of(exception));

        assertThrows(ResponseStatusException.class,
                () -> service.deleteException(
                        providerId, technicianId, exceptionId));

        verify(intervalRepository, never())
                .deleteAllByAvailabilityException_Id(any());

        verify(exceptionRepository, never()).delete(any());
    }

    // --------------------------------------------------------
    // FIXTURE HELPERS
    // --------------------------------------------------------

    private static <T> T request(
            Class<T> requestClass,
            Object... fieldValuePairs) {

        try {
            Constructor<T> constructor =
                    requestClass.getDeclaredConstructor();

            constructor.setAccessible(true);
            T instance = constructor.newInstance();

            for (int i = 0; i < fieldValuePairs.length; i += 2) {
                setField(instance,
                        (String) fieldValuePairs[i],
                        fieldValuePairs[i + 1]);
            }

            return instance;
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to construct test request: "
                            + requestClass.getSimpleName(), e);
        }
    }

    private static void setField(
            Object target,
            String fieldName,
            Object value) throws Exception {

        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}