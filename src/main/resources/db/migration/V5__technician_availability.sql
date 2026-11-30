-- ============================================================
-- V5: Technician Availability
-- ============================================================

-- One availability configuration per technician.
-- Timezone uses an IANA identifier (e.g. Asia/Kolkata).
CREATE TABLE technician_availability_settings (
    technician_id UUID PRIMARY KEY,
    timezone VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_availability_settings_technician
        FOREIGN KEY (technician_id)
        REFERENCES technicians(id)
        ON DELETE CASCADE
);

-- Recurring weekly availability.
-- ISO weekday: Monday = 1, Sunday = 7.
-- Multiple intervals per day are allowed.
CREATE TABLE technician_weekly_availability (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    technician_id UUID NOT NULL,
    day_of_week SMALLINT NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_weekly_availability_technician
        FOREIGN KEY (technician_id)
        REFERENCES technicians(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_weekly_availability_day
        CHECK (day_of_week BETWEEN 1 AND 7),

    CONSTRAINT chk_weekly_availability_time
        CHECK (start_time < end_time),

    CONSTRAINT uq_weekly_availability_interval
        UNIQUE (technician_id, day_of_week, start_time, end_time)
);

CREATE INDEX idx_weekly_availability_technician_day
    ON technician_weekly_availability
    (technician_id, day_of_week);

-- Date-specific override of the recurring weekly schedule.
CREATE TABLE technician_availability_exceptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    technician_id UUID NOT NULL,
    exception_date DATE NOT NULL,
    exception_type VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_availability_exception_technician
        FOREIGN KEY (technician_id)
        REFERENCES technicians(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_availability_exception_type
        CHECK (exception_type IN ('UNAVAILABLE', 'CUSTOM_HOURS')),

    CONSTRAINT uq_technician_availability_exception_date
        UNIQUE (technician_id, exception_date)
);

CREATE INDEX idx_availability_exception_technician_date
    ON technician_availability_exceptions
    (technician_id, exception_date);

-- Time intervals for CUSTOM_HOURS exceptions.
-- UNAVAILABLE exceptions must have no interval records.
-- CUSTOM_HOURS must have one or more intervals (service validation).
CREATE TABLE technician_availability_exception_intervals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    exception_id UUID NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_availability_exception_interval
        FOREIGN KEY (exception_id)
        REFERENCES technician_availability_exceptions(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_availability_exception_interval_time
        CHECK (start_time < end_time)
);

CREATE INDEX idx_availability_exception_intervals_exception
    ON technician_availability_exception_intervals
    (exception_id);