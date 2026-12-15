-- Test passwords:
--   id 1 (ADMIN):   plaintext = "admin123"
--   id 2-3 (TEACHER): plaintext = "teacher123"
--   id 4-12 (PARENT): plaintext = "parent123"


INSERT INTO `user` (`id`, `email`, `password_hash`, `first_name`, `last_name`, `phone`, `role`)
VALUES (1,  'admin@school.com',            '$argon2id$v=19$m=16384,t=2,p=1$3AgkhSvYXYTKpIZS7skRAA$Xhp5GYoKSV90f+bbbCJEH5PBEZ+DtRko4nmt1p0byXo',   'Admin',  'Adminsson',      '555-0100', 'ADMIN'),
       (2,  'teacher.gustavsson@school.com', '$argon2id$v=19$m=16384,t=2,p=1$442tLL3B5iRDdGnoizyH6w$5PHNhEhC/Tc5XqxE0IgUkNYr4GpPVLuTDPRuYznHV4o', 'Sara',    'Gustavsson', '555-0101', 'TEACHER'),
       (3,  'teacher.lindberg@school.com', '$argon2id$v=19$m=16384,t=2,p=1$442tLL3B5iRDdGnoizyH6w$5PHNhEhC/Tc5XqxE0IgUkNYr4GpPVLuTDPRuYznHV4o', 'Michael', 'Lindberg',   '555-0102', 'TEACHER'),
       (4,  'lena.lamm@email.com',         '$argon2id$v=19$m=16384,t=2,p=1$bXtfI+gRhonijXrDMsvfJw$4YPTeq1xRLqhdeXcQ7w/x+RmUzLYeV0emlK3eFtO/04',  'Lena',    'Lamm',       '555-0201', 'PARENT'),
       (5,  'nisse.hult@email.com',        '$argon2id$v=19$m=16384,t=2,p=1$bXtfI+gRhonijXrDMsvfJw$4YPTeq1xRLqhdeXcQ7w/x+RmUzLYeV0emlK3eFtO/04',  'Nisse',   'Hult',       '555-0202', 'PARENT'),
       (6,  'erik.andersson@example.com',  '$argon2id$v=19$m=16384,t=2,p=1$bXtfI+gRhonijXrDMsvfJw$4YPTeq1xRLqhdeXcQ7w/x+RmUzLYeV0emlK3eFtO/04',  'Erik',    'Andersson',  '070-1740609', 'PARENT'),
       (7,  'maria.johansson@example.com', '$argon2id$v=19$m=16384,t=2,p=1$bXtfI+gRhonijXrDMsvfJw$4YPTeq1xRLqhdeXcQ7w/x+RmUzLYeV0emlK3eFtO/04',  'Maria',   'Johansson',  '070-1740610', 'PARENT'),
       (8,  'ahmed.hassan@example.com',    '$argon2id$v=19$m=16384,t=2,p=1$bXtfI+gRhonijXrDMsvfJw$4YPTeq1xRLqhdeXcQ7w/x+RmUzLYeV0emlK3eFtO/04',  'Ahmed',   'Hassan',     '070-1740611', 'PARENT'),
       (9,  'fatima.hassan@example.com',   '$argon2id$v=19$m=16384,t=2,p=1$bXtfI+gRhonijXrDMsvfJw$4YPTeq1xRLqhdeXcQ7w/x+RmUzLYeV0emlK3eFtO/04',  'Fatima',  'Hassan',     '070-1740612', 'PARENT'),
       (10, 'johan.lindberg@example.com',  '$argon2id$v=19$m=16384,t=2,p=1$bXtfI+gRhonijXrDMsvfJw$4YPTeq1xRLqhdeXcQ7w/x+RmUzLYeV0emlK3eFtO/04',  'Johan',   'Lindberg',   '070-1740613', 'PARENT'),
       (11, 'sara.nystrom@example.com',    '$argon2id$v=19$m=16384,t=2,p=1$bXtfI+gRhonijXrDMsvfJw$4YPTeq1xRLqhdeXcQ7w/x+RmUzLYeV0emlK3eFtO/04',  'Sara',    'Nyström',    NULL,          'PARENT'),
       (12, 'peter.oberg@example.com',     '$argon2id$v=19$m=16384,t=2,p=1$bXtfI+gRhonijXrDMsvfJw$4YPTeq1xRLqhdeXcQ7w/x+RmUzLYeV0emlK3eFtO/04',  'Peter',   'Öberg',      '070-1740614', 'PARENT');

INSERT INTO `school_group` (`id`, `class_name`, `description`)
VALUES (1, 'Blåklinten', 'Åldrar 1 till 3'),
       (2, 'Solrosen', 'Åldrar 3 till 5');

INSERT INTO `child` (`id`, `class_id`, `first_name`, `last_name`, `date_of_birth`)
VALUES (1, 1, 'Stina',  'Lamm',     '2022-04-15'),
       (2, 1, 'William','Hult',     '2024-09-03'),
       (3, 2, 'Kent',   'Lamm',     '2021-01-20'),
       (4, 1, 'Yusuf',  'Hassan',   '2025-03-11'),
       (5, 1, 'Leila',  'Hassan',   '2023-07-29'),
       (6, 2, 'Alva',   'Lindberg', '2020-12-20'),
       (7, 1, 'Nils',   'Öberg',    '2022-12-01'),
       (8, 1, 'Maja',   'Öberg',    '2025-11-30');
INSERT INTO parents_children (child_id, user_id)
VALUES (1, 5),
       (1, 6),
       (2, 5),
       (2, 6),
       (3, 7),
       (4, 8),
       (4, 9),
       (5, 8),
       (5, 9),
       (6, 10),
       (6, 11),
       (7, 12),
       (8, 12);

INSERT INTO teachers_groups (schoolgroup_id, user_id)
VALUES (1, 2),
       (1, 3),
       (2, 2),
       (2, 3);