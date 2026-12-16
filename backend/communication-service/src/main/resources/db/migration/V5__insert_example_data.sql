-- Parent groups
INSERT INTO parent_group (name, description, created_by_id, created_at)
VALUES ('Föräldrarådet', 'Föräldrar som träffar personalen en gång per termin', 2, NOW() - INTERVAL 14 DAY);
SET @council_id = LAST_INSERT_ID();

INSERT INTO group_member (group_id, user_id, user_name)
VALUES (@council_id, 5, 'Nisse Hult'),
       (@council_id, 7, 'Maria Johansson'),
       (@council_id, 9, 'Fatima Hassan');

INSERT INTO parent_group (name, description, created_by_id, created_at)
VALUES ('Festkommittén', 'Planerar sommarfesten', 3, NOW() - INTERVAL 10 DAY);
SET @party_id = LAST_INSERT_ID();

INSERT INTO group_member (group_id, user_id, user_name)
VALUES (@party_id, 6, 'Erik Andersson'),
       (@party_id, 12, 'Peter Öberg');

-- Announcements
INSERT INTO announcement (title, content, target_type, target_id, target_name, author_id, author_name, created_at)
VALUES ('Välkommen till Förskoleportalen', 'Här hittar ni information, scheman och närvaro.',
        'ALL', NULL, NULL, 1, 'Admin Adminsson', NOW() - INTERVAL 12 DAY),
       ('Utflykt till skogen', 'På torsdag går vi till skogen. Ta med oömma kläder och stövlar.',
        'SCHOOL_GROUP', 1, 'Blåklinten', 2, 'Sara Gustavsson', NOW() - INTERVAL 3 DAY),
       ('Vi behöver extrakläder', 'Fyll gärna på med extrakläder i barnens lådor.',
        'SCHOOL_GROUP', 2, 'Solrosen', 3, 'Michael Lindberg', NOW() - INTERVAL 2 DAY),
       ('Nästa möte', 'Vi ses på tisdag klockan 17.30 i personalrummet.',
        'GROUP', @council_id, 'Föräldrarådet', 2, 'Sara Gustavsson', NOW() - INTERVAL 1 DAY);

-- Blog posts
INSERT INTO blog_post (child_id, title, content, image_url, author_id, author_name, created_at)
VALUES (1, 'Stina byggde en koja', 'I dag byggde Stina en stor koja av kuddar och filtar.',
        NULL, 2, 'Sara Gustavsson', NOW() - INTERVAL 2 DAY),
       (2, 'William målade', 'William målade med fingerfärg för första gången.',
        NULL, 3, 'Michael Lindberg', NOW() - INTERVAL 1 DAY),
       (3, 'Kent räknade till tjugo', 'Kent räknade alla kottar vi hittade på gården.',
        NULL, 2, 'Sara Gustavsson', NOW() - INTERVAL 1 DAY);

-- Notifications
INSERT INTO notification (user_id, title, message, link, is_read, created_at)
VALUES (5, 'Nytt blogginlägg om Stina', 'Stina byggde en koja', '/children/1', FALSE, NOW() - INTERVAL 2 DAY),
       (6, 'Nytt blogginlägg om Stina', 'Stina byggde en koja', '/children/1', TRUE, NOW() - INTERVAL 2 DAY),
       (7, 'Nytt blogginlägg om Kent', 'Kent räknade till tjugo', '/children/3', FALSE, NOW() - INTERVAL 1 DAY);