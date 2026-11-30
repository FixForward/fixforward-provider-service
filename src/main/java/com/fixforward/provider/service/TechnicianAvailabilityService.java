package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Technician;
import com.fixforward.provider.domain.entity.TechnicianAvailabilitySettings;
import com.fixforward.provider.domain.entity.TechnicianWeeklyAvailability;
import com.fixforward.provider.domain.entity.TechnicianAvailabilityException;
import com.fixforward.provider.domain.entity.TechnicianAvailabilityExceptionInterval;
import com.fixforward.provider.domain.enums.AvailabilityExceptionType;
import com.fixforward.provider.dto.TechnicianAvailabilitySettingsRequest;
import com.fixforward.provider.dto.TechnicianAvailabilitySettingsResponse;
import com.fixforward.provider.dto.TechnicianWeeklyAvailabilityRequest;
import com.fixforward.provider.dto.TechnicianWeeklyAvailabilityIntervalRequest;
import com.fixforward.provider.dto.TechnicianWeeklyAvailabilityIntervalResponse;
import com.fixforward.provider.dto.TechnicianWeeklyAvailabilityResponse;
import com.fixforward.provider.dto.TechnicianAvailabilityExceptionIntervalRequest;
import com.fixforward.provider.dto.TechnicianAvailabilityExceptionRequest;
import com.fixforward.provider.dto.TechnicianAvailabilityExceptionResponse;
import com.fixforward.provider.repository.TechnicianRepository;
import com.fixforward.provider.repository.TechnicianAvailabilitySettingsRepository;
import com.fixforward.provider.repository.TechnicianWeeklyAvailabilityRepository;
import com.fixforward.provider.repository.TechnicianAvailabilityExceptionRepository;
import com.fixforward.provider.repository.TechnicianAvailabilityExceptionIntervalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class TechnicianAvailabilityService {

    private final TechnicianRepository technicianRepository;
    private final TechnicianAvailabilitySettingsRepository settingsRepository;
    private final TechnicianWeeklyAvailabilityRepository weeklyRepository;
    private final TechnicianAvailabilityExceptionRepository exceptionRepository;
    private final TechnicianAvailabilityExceptionIntervalRepository intervalRepository;

    public TechnicianAvailabilityService(
            TechnicianRepository technicianRepository,
            TechnicianAvailabilitySettingsRepository settingsRepository,
            TechnicianWeeklyAvailabilityRepository weeklyRepository,
            TechnicianAvailabilityExceptionRepository exceptionRepository,
            TechnicianAvailabilityExceptionIntervalRepository intervalRepository) {
        this.technicianRepository = technicianRepository;
        this.settingsRepository = settingsRepository;
        this.weeklyRepository = weeklyRepository;
        this.exceptionRepository = exceptionRepository;
        this.intervalRepository = intervalRepository;
    }

    // --------------------------------------------------------
    // SETTINGS / TIMEZONE
    // --------------------------------------------------------

    @Transactional
    public TechnicianAvailabilitySettingsResponse updateSettings(
            UUID providerId,
            UUID technicianId,
            TechnicianAvailabilitySettingsRequest request) {

        Technician technician = requireTechnician(providerId, technicianId);
        validateTimezone(request.getTimezone());

        TechnicianAvailabilitySettings settings =
                settingsRepository.findById(technicianId)
                        .orElseGet(() -> new TechnicianAvailabilitySettings(
                                technician, request.getTimezone()));

        settings.setTimezone(request.getTimezone());
        settingsRepository.save(settings);

        return new TechnicianAvailabilitySettingsResponse(settings.getTimezone());
    }

    @Transactional(readOnly = true)
    public TechnicianAvailabilitySettingsResponse getSettings(
            UUID providerId,
            UUID technicianId) {

        requireTechnician(providerId, technicianId);

        TechnicianAvailabilitySettings settings =
                settingsRepository.findById(technicianId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Availability settings have not been configured."));

        return new TechnicianAvailabilitySettingsResponse(settings.getTimezone());
    }

    private void validateTimezone(String timezone) {
        try {
            ZoneId.of(timezone);
        } catch (DateTimeException | NullPointerException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid timezone. Use a valid IANA timezone, such as Asia/Kolkata.");
        }
    }

    // --------------------------------------------------------
    // WEEKLY SCHEDULE
    // --------------------------------------------------------

    @Transactional(readOnly = true)
    public TechnicianWeeklyAvailabilityResponse getWeeklyAvailability(
            UUID providerId,
            UUID technicianId) {

        requireTechnician(providerId, technicianId);

        List<TechnicianWeeklyAvailabilityIntervalResponse> response =
                weeklyRepository.findAllByTechnician_Id(technicianId)
                        .stream()
                        .sorted(Comparator.comparing(
                                TechnicianWeeklyAvailability::getDayOfWeek)
                                .thenComparing(
                                        TechnicianWeeklyAvailability::getStartTime))
                        .map(item -> new TechnicianWeeklyAvailabilityIntervalResponse(
                                item.getDayOfWeek(),
                                item.getStartTime(),
                                item.getEndTime()))
                        .toList();

        return new TechnicianWeeklyAvailabilityResponse(response);
    }

    @Transactional
    public TechnicianWeeklyAvailabilityResponse replaceWeeklyAvailability(
            UUID providerId,
            UUID technicianId,
            TechnicianWeeklyAvailabilityRequest request) {

        Technician technician = requireTechnician(providerId, technicianId);

        validateWeeklyIntervals(request.getIntervals());

        weeklyRepository.deleteAllByTechnician_Id(technicianId);
        weeklyRepository.flush();

        List<TechnicianWeeklyAvailability> entities =
                request.getIntervals().stream()
                        .map(interval -> new TechnicianWeeklyAvailability(
                                technician,
                                interval.getDayOfWeek(),
                                interval.getStartTime(),
                                interval.getEndTime()))
                        .toList();

        weeklyRepository.saveAll(entities);

        List<TechnicianWeeklyAvailabilityIntervalResponse> response =
                entities.stream()
                        .sorted(Comparator.comparing(
                                TechnicianWeeklyAvailability::getDayOfWeek)
                                .thenComparing(
                                        TechnicianWeeklyAvailability::getStartTime))
                        .map(item -> new TechnicianWeeklyAvailabilityIntervalResponse(
                                item.getDayOfWeek(),
                                item.getStartTime(),
                                item.getEndTime()))
                        .toList();

        return new TechnicianWeeklyAvailabilityResponse(response);
    }

    private void validateWeeklyIntervals(
            List<TechnicianWeeklyAvailabilityIntervalRequest> intervals) {

        if (intervals == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Weekly intervals are required.");
        }

        for (TechnicianWeeklyAvailabilityIntervalRequest interval : intervals) {
            validateTimeRange(interval.getStartTime(), interval.getEndTime());
        }

        for (int day = 1; day <= 7; day++) {
            final int currentDay = day;

            List<TechnicianWeeklyAvailabilityIntervalRequest> dayIntervals =
                    intervals.stream()
                            .filter(item -> item.getDayOfWeek() != null
                                    && item.getDayOfWeek() == currentDay)
                            .sorted(Comparator.comparing(
                                    TechnicianWeeklyAvailabilityIntervalRequest::getStartTime))
                            .toList();

            validateNoOverlap(
                    dayIntervals.stream()
                            .map(item -> new TimeRange(
                                    item.getStartTime(), item.getEndTime()))
                            .toList(),
                    "weekly schedule for day " + day);
        }
    }

    // --------------------------------------------------------
    // DATE EXCEPTIONS
    // --------------------------------------------------------

    @Transactional(readOnly = true)
    public List<TechnicianAvailabilityExceptionResponse> getExceptions(
            UUID providerId,
            UUID technicianId) {

        requireTechnician(providerId, technicianId);

        return exceptionRepository.findAllByTechnician_Id(technicianId)
                .stream()
                .sorted(Comparator.comparing(
                        TechnicianAvailabilityException::getExceptionDate))
                .map(this::toExceptionResponse)
                .toList();
    }

    @Transactional
    public TechnicianAvailabilityExceptionResponse replaceException(
            UUID providerId,
            UUID technicianId,
            TechnicianAvailabilityExceptionRequest request) {

        Technician technician = requireTechnician(providerId, technicianId);

        if (request.getExceptionDate() == null
                || request.getExceptionType() == null
                || request.getIntervals() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Exception date, type, and intervals are required.");
        }

        validateExceptionIntervals(
                request.getExceptionType(),
                request.getIntervals());

        TechnicianAvailabilityException exception =
                exceptionRepository
                        .findByTechnician_IdAndExceptionDate(
                                technicianId,
                                request.getExceptionDate())
                        .orElse(null);

        if (exception != null) {
            intervalRepository.deleteAllByAvailabilityException_Id(
                    exception.getId());
            exceptionRepository.delete(exception);
        }

        TechnicianAvailabilityException newException =
                new TechnicianAvailabilityException(
                        technician,
                        request.getExceptionDate(),
                        request.getExceptionType());

        TechnicianAvailabilityException savedException =
                exceptionRepository.save(newException);

        List<TechnicianAvailabilityExceptionInterval> intervalEntities =
                request.getIntervals().stream()
                        .map(interval ->
                                new TechnicianAvailabilityExceptionInterval(
                                        savedException,
                                        interval.getStartTime(),
                                        interval.getEndTime()))
                        .toList();

        intervalRepository.saveAll(intervalEntities);

        return toExceptionResponse(newException);
    }

    @Transactional
    public void deleteException(
            UUID providerId,
            UUID technicianId,
            UUID exceptionId) {

        requireTechnician(providerId, technicianId);

        TechnicianAvailabilityException exception =
                exceptionRepository.findById(exceptionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Availability exception not found."));

        if (!exception.getTechnician().getId().equals(technicianId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Availability exception not found.");
        }

        intervalRepository.deleteAllByAvailabilityException_Id(exceptionId);
        exceptionRepository.delete(exception);
    }

    private TechnicianAvailabilityExceptionResponse toExceptionResponse(
            TechnicianAvailabilityException exception) {

        List<TechnicianAvailabilityExceptionResponse.Interval> intervals =
                intervalRepository
                        .findAllByAvailabilityException_Id(exception.getId())
                        .stream()
                        .sorted(Comparator.comparing(
                                TechnicianAvailabilityExceptionInterval::getStartTime))
                        .map(item ->
                                new TechnicianAvailabilityExceptionResponse.Interval(
                                        item.getStartTime(),
                                        item.getEndTime()))
                        .toList();

        return new TechnicianAvailabilityExceptionResponse(
                exception.getId(),
                exception.getExceptionDate(),
                exception.getExceptionType(),
                intervals);
    }

    private void validateExceptionIntervals(
            AvailabilityExceptionType type,
            List<TechnicianAvailabilityExceptionIntervalRequest> intervals) {

        if (type == AvailabilityExceptionType.UNAVAILABLE
                && !intervals.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "UNAVAILABLE exceptions must not contain intervals.");
        }

        if (type == AvailabilityExceptionType.CUSTOM_HOURS
                && intervals.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "CUSTOM_HOURS exceptions must contain at least one interval.");
        }

        List<TimeRange> ranges = new ArrayList<>();

        for (TechnicianAvailabilityExceptionIntervalRequest interval : intervals) {
            validateTimeRange(interval.getStartTime(), interval.getEndTime());
            ranges.add(new TimeRange(
                    interval.getStartTime(),
                    interval.getEndTime()));
        }

        validateNoOverlap(ranges, "date exception");
    }

    // --------------------------------------------------------
    // SHARED VALIDATION
    // --------------------------------------------------------

    private void validateTimeRange(LocalTime start, LocalTime end) {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Every availability interval must have startTime before endTime.");
        }
    }

    private void validateNoOverlap(
            List<TimeRange> ranges,
            String description) {

        List<TimeRange> sorted = ranges.stream()
                .sorted(Comparator.comparing(TimeRange::start))
                .toList();

        for (int i = 1; i < sorted.size(); i++) {
            TimeRange previous = sorted.get(i - 1);
            TimeRange current = sorted.get(i);

            if (current.start().isBefore(previous.end())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Overlapping intervals detected in " + description + ".");
            }
        }
    }

    private Technician requireTechnician(
            UUID providerId,
            UUID technicianId) {

        return technicianRepository
                .findByIdAndProvider_Id(technicianId, providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Technician not found for this provider."));
    }

    private record TimeRange(LocalTime start, LocalTime end) {
    }
}