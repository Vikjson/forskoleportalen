-- =========================================================
-- Test data for the Schedule Service
-- Project: ForskolPortalen
--
-- This seed script uses the child IDs and user IDs from the
-- User Service test data supplied for this project.
--
-- User Service relationships represented here:
--   Teachers: 2 (Sara Gustavsson), 3 (Michael Lindberg)
--   Parents:
--     5, 6 -> children 1, 2
--     7    -> child 3
--     8, 9 -> children 4, 5
--     10,11 -> child 6
--     12   -> children 7, 8
--
-- Child IDs are external references. This database does not
-- create users, children, classes, or cross-service foreign keys.
--
-- Test schedule week: 2026-12-14 to 2026-12-18
-- Test attendance date: 2026-12-11
-- =========================================================

-- =========================================================
-- 1. WEEKLY SCHEDULES
-- One schedule per child for the week beginning Monday 2026-12-14.
-- updated_by contains the ID of the user who last updated the schedule.
-- =========================================================

INSERT INTO schedules (id, child_id, week_start_date, updated_by, updated_at) VALUES (1, 1, '2026-12-14', 2, '2026-12-11 15:30:00');
INSERT INTO schedules (id, child_id, week_start_date, updated_by, updated_at) VALUES (2, 2, '2026-12-14', 3, '2026-12-11 15:30:00');
INSERT INTO schedules (id, child_id, week_start_date, updated_by, updated_at) VALUES (3, 3, '2026-12-14', 2, '2026-12-11 15:30:00');
INSERT INTO schedules (id, child_id, week_start_date, updated_by, updated_at) VALUES (4, 4, '2026-12-14', 3, '2026-12-11 15:30:00');
INSERT INTO schedules (id, child_id, week_start_date, updated_by, updated_at) VALUES (5, 5, '2026-12-14', 2, '2026-12-11 15:30:00');
INSERT INTO schedules (id, child_id, week_start_date, updated_by, updated_at) VALUES (6, 6, '2026-12-14', 3, '2026-12-11 15:30:00');
INSERT INTO schedules (id, child_id, week_start_date, updated_by, updated_at) VALUES (7, 7, '2026-12-14', 2, '2026-12-11 15:30:00');
INSERT INTO schedules (id, child_id, week_start_date, updated_by, updated_at) VALUES (8, 8, '2026-12-14', 3, '2026-12-11 15:30:00');

-- =========================================================
-- 2. DAILY SCHEDULE ENTRIES
-- Five weekday entries for each child.
-- =========================================================
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (1, 1, '2026-12-14', '08:00:00', '16:00:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (2, 1, '2026-12-15', '08:00:00', '16:00:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (3, 1, '2026-12-16', '08:00:00', '16:00:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (4, 1, '2026-12-17', '08:00:00', '16:00:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (5, 1, '2026-12-18', '08:00:00', '16:00:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (6, 2, '2026-12-14', '07:30:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (7, 2, '2026-12-15', '07:30:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (8, 2, '2026-12-16', '07:30:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (9, 2, '2026-12-17', '07:30:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (10, 2, '2026-12-18', '07:30:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (11, 3, '2026-12-14', '08:15:00', '15:45:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (12, 3, '2026-12-15', '08:15:00', '15:45:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (13, 3, '2026-12-16', '08:15:00', '15:45:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (14, 3, '2026-12-17', '08:15:00', '15:45:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (15, 3, '2026-12-18', '08:15:00', '15:45:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (16, 4, '2026-12-14', '07:45:00', '16:15:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (17, 4, '2026-12-15', '07:45:00', '16:15:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (18, 4, '2026-12-16', '07:45:00', '16:15:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (19, 4, '2026-12-17', '07:45:00', '16:15:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (20, 4, '2026-12-18', '07:45:00', '16:15:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (21, 5, '2026-12-14', '08:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (22, 5, '2026-12-15', '08:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (23, 5, '2026-12-16', '08:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (24, 5, '2026-12-17', '08:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (25, 5, '2026-12-18', '08:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (26, 6, '2026-12-14', '08:00:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (27, 6, '2026-12-15', '08:00:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (28, 6, '2026-12-16', '08:00:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (29, 6, '2026-12-17', '08:00:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (30, 6, '2026-12-18', '08:00:00', '16:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (31, 7, '2026-12-14', '07:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (32, 7, '2026-12-15', '07:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (33, 7, '2026-12-16', '07:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (34, 7, '2026-12-17', '07:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (35, 7, '2026-12-18', '07:30:00', '15:30:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (36, 8, '2026-12-14', '08:15:00', '16:00:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (37, 8, '2026-12-15', '08:15:00', '16:00:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (38, 8, '2026-12-16', '08:15:00', '16:00:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (39, 8, '2026-12-17', '08:15:00', '16:00:00', 'Regular preschool day');
INSERT INTO schedule_entries (id, schedule_id, entry_date, drop_off_time, pick_up_time, note) VALUES (40, 8, '2026-12-18', '08:15:00', '16:00:00', 'Regular preschool day');

-- =========================================================
-- 3. ABSENCE REPORTS
-- These reports demonstrate both supported absence types.
-- reported_by uses the corresponding parent user ID.
-- =========================================================
INSERT INTO absences
    (id, child_id, from_date, to_date, type, note, created_at, reported_by, reported_by_name)
VALUES
    (1, 4, '2026-12-14', '2026-12-15', 'SICK',
     'Child has a cold.', '2026-12-13 18:20:00', 8, 'Ahmed Hassan'),
    (2, 7, '2026-12-18', '2026-12-18', 'DAY_OFF',
     'Family day off.', '2026-12-12 17:10:00', 12, 'Peter Öberg'),
    (3, 2, '2026-12-16', '2026-12-16', 'SICK',
     'Not feeling well.', '2026-12-15 19:05:00', 5, 'Nisse Hult');

-- =========================================================
-- 4. CHILD ATTENDANCE
-- Completed attendance records for Friday 2026-12-11.
-- Teachers 2 and 3 registered check-in and check-out.
-- =========================================================
INSERT INTO child_attendance
(id, child_id, attendance_date, checked_in_at, checked_in_by, checked_out_at, checked_out_by)
VALUES
    (1, 1, '2026-12-11', '2026-12-11 08:05:00', 2, '2026-12-11 16:33:00', 2),
    (2, 2, '2026-12-11', '2026-12-11 07:04:00', 3, '2026-12-11 15:30:00', 3),
    (3, 3, '2026-12-11', '2026-12-11 08:03:00', 2, '2026-12-11 16:33:00', 2),
    (4, 4, '2026-12-11', '2026-12-11 07:02:00', 3, '2026-12-11 15:30:00', 3),
    (5, 5, '2026-12-11', '2026-12-11 08:01:00', 2, '2026-12-11 16:33:00', 2),
    (6, 6, '2026-12-11', '2026-12-11 07:00:00', 3, '2026-12-11 15:30:00', 3),
    (7, 7, '2026-12-11', '2026-12-11 08:05:00', 2, '2026-12-11 16:33:00', 2),
    (8, 8, '2026-12-11', '2026-12-11 07:04:00', 3, '2026-12-11 15:30:00', 3);

-- End of Schedule Service test data.