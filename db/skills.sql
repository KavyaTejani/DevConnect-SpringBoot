-- Run once, after the app has started for the first time (Hibernate creates the tables).
INSERT INTO skills (name, category) VALUES
  ('Java', 'Language'),
  ('Spring Boot', 'Framework'),
  ('PostgreSQL', 'Database'),
  ('React', 'Frontend');

SELECT skill_id, name FROM skills ORDER BY skill_id;
