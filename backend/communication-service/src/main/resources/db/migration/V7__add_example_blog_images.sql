-- The images are static files in frontend/public/demo.
UPDATE blog_post SET image_url = '/demo/skogen.webp'
WHERE child_id = 3 AND title = 'Kent räknade till tjugo';

INSERT INTO blog_post (child_id, title, content, image_url, author_id, author_name, created_at)
VALUES (1, 'Mysig samling', 'Vi tände en lykta och läste en saga om en räv. Stina lyssnade noga hela tiden.',
        '/demo/samling.webp', 2, 'Sara Gustavsson', NOW() - INTERVAL 5 HOUR),
       (2, 'Höstträd av silkespapper', 'William rev silkespapper och klistrade löv på sitt träd.',
        '/demo/hosttrad.webp', 3, 'Michael Lindberg', NOW() - INTERVAL 3 HOUR);