-- R2.7: Technician skill and expertise management.

CREATE TABLE technician_skills (
    id UUID PRIMARY KEY,
    technician_id UUID NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    expertise_level VARCHAR(20) NOT NULL,
    years_experience INTEGER,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT fk_technician_skill_technician
        FOREIGN KEY (technician_id)
        REFERENCES technicians(id),

    CONSTRAINT uk_technician_skill_name
        UNIQUE (technician_id, skill_name),

    CONSTRAINT chk_technician_skill_expertise
        CHECK (expertise_level IN (
            'BEGINNER',
            'INTERMEDIATE',
            'ADVANCED',
            'EXPERT'
        )),

    CONSTRAINT chk_technician_skill_years
        CHECK (years_experience IS NULL OR years_experience >= 0)
);

CREATE INDEX idx_technician_skills_technician_id
    ON technician_skills(technician_id);
