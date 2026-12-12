-- =========================================
-- 1. SCHEDULES
-- =========================================

CREATE TABLE schedules (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           child_id BIGINT NOT NULL,
                           week_start_date DATE NOT NULL,
                           updated_by BIGINT,
                           updated_at DATETIME,

                           CONSTRAINT uk_schedule_child_week
                               UNIQUE (child_id, week_start_date),

                           INDEX idx_schedule_child (child_id)
);


-- =========================================
-- 2. SCHEDULE ENTRIES
-- =========================================

CREATE TABLE schedule_entries (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  schedule_id BIGINT NOT NULL,
                                  entry_date DATE NOT NULL,
                                  drop_off_time TIME NOT NULL,
                                  pick_up_time TIME NOT NULL,
                                  note VARCHAR(255),

                                  CONSTRAINT fk_entry_schedule
                                      FOREIGN KEY (schedule_id)
                                          REFERENCES schedules(id)
                                          ON DELETE CASCADE,

                                  CONSTRAINT uk_schedule_entry_date
                                      UNIQUE (schedule_id, entry_date),

                                  INDEX idx_entry_date (entry_date)
);


-- =========================================
-- 3. ABSENCES
-- =========================================

CREATE TABLE absences (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          child_id BIGINT NOT NULL,
                          from_date DATE NOT NULL,
                          to_date DATE NOT NULL,
                          type VARCHAR(20) NOT NULL,
                          note VARCHAR(255),
                          created_at DATETIME NOT NULL,
                          reported_by BIGINT,
                          reported_by_name VARCHAR(255),

                          CONSTRAINT chk_absence_dates
                              CHECK (from_date <= to_date),

                          CONSTRAINT chk_absence_type
                              CHECK (type IN ('SICK', 'DAY_OFF')),

                          INDEX idx_absence_child_dates
                              (child_id, from_date, to_date)
);


-- =========================================
-- 4. CHILD ATTENDANCE
-- =========================================

CREATE TABLE child_attendance (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  child_id BIGINT NOT NULL,
                                  attendance_date DATE NOT NULL,
                                  checked_in_at DATETIME,
                                  checked_in_by BIGINT,
                                  checked_out_at DATETIME,
                                  checked_out_by BIGINT,

                                  CONSTRAINT uk_attendance_child_date
                                      UNIQUE (child_id, attendance_date),

                                  INDEX idx_attendance_date (attendance_date),
                                  INDEX idx_attendance_child (child_id)
);