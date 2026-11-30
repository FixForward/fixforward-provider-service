-- ============================================================
-- V6: Align weekly availability weekday column with Java Integer
-- ============================================================

-- V5 created day_of_week as SMALLINT.
-- TechnicianWeeklyAvailability maps this field to Java Integer,
-- which Hibernate expects to be PostgreSQL INTEGER.
--
-- This forward migration widens the existing column type.
-- Existing values are preserved.

ALTER TABLE technician_weekly_availability
    ALTER COLUMN day_of_week TYPE INTEGER;