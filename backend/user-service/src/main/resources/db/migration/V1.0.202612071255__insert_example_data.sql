INSERT INTO `user` (`id`, `email`, `first_name`, `last_name`, `phone`, `role`)
VALUES (1, 'admin@school.com', 'System', 'Admin', '555-0100', 'ADMIN'),
       (2, 'teacher.gustavsson@school.com', 'Sara', 'Gustavsson', '555-0101', 'TEACHER'),
       (3, 'teacher.lindberg@school.com', 'Michael', 'Lindberg', '555-0102', 'TEACHER'),
       (4, 'lena.lamm@email.com', 'Lena', 'Lamm', '555-0201', 'PARENT'),
       (5, 'nisse.hult@email.com', 'Nisse', 'Hult', '555-0202', 'PARENT'),
       (6,  'erik.andersson@example.com',  'Erik',   'Andersson', '070-1740609', 'PARENT'),
       (7,  'maria.johansson@example.com', 'Maria',  'Johansson', '070-1740610', 'PARENT'),
       (8,  'ahmed.hassan@example.com',    'Ahmed',  'Hassan',    '070-1740611', 'PARENT'),
       (9,  'fatima.hassan@example.com',   'Fatima', 'Hassan',    '070-1740612', 'PARENT'),
       (10, 'johan.lindberg@example.com',  'Johan',  'Lindberg',  '070-1740613', 'PARENT'),
       (11, 'sara.nystrom@example.com',    'Sara',   'Nyström',   NULL,          'PARENT'),
       (12, 'peter.oberg@example.com',     'Peter',  'Öberg',     '070-1740614', 'PARENT');

INSERT INTO `school_group` (`id`, `class_name`, `description`)
VALUES (1, 'Blåklinten', 'Åldrar 1 till 3'),
       (2, 'Solrosen', 'Åldrar 3 till 5');

INSERT INTO `child` (`id`, `class_id`, `first_name`, `last_name`)
VALUES (1, 1, 'Stina', 'Lamm'),
       (2, 1, 'William', 'Hult'),
       (3, 2, 'Kent', 'Lamm'),
       (4, 1,    'Yusuf', 'Hassan'),
       (5, 1,    'Leila', 'Hassan'),
       (6, 2,    'Alva',  'Lindberg'),
       (7, 1,    'Nils',  'Öberg'),
       (8, 1, 'Maja',  'Öberg');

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