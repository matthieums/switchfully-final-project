-- =====================================================================
--  Villain Academy - seed data
--  IDs are never hard-coded: every relation is resolved by name/email,
--  so identity sequences stay in sync and the script is order-safe.
-- =====================================================================


-- ---------------------------------------------------------------------
-- Courses
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_courses (name)
VALUES ('Villainy Fundamentals'),
       ('Advanced World Domination');


-- ---------------------------------------------------------------------
-- Modules
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_modules (name)
VALUES ('Evil Planning 101'),
       ('Lair Management'),
       ('Henchman Leadership'),
       ('Escaping Justice');

INSERT INTO lms.lms_course_modules (course_id, module_id)
SELECT c.id, m.id
FROM (VALUES ('Villainy Fundamentals',     'Evil Planning 101'),
             ('Villainy Fundamentals',     'Henchman Leadership'),
             ('Advanced World Domination', 'Evil Planning 101'),
             ('Advanced World Domination', 'Lair Management'),
             ('Advanced World Domination', 'Escaping Justice')) AS v(course, module)
JOIN lms.lms_courses c ON c.name = v.course
JOIN lms.lms_modules m ON m.name = v.module;


-- ---------------------------------------------------------------------
-- Sub-modules
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_sub_modules (name)
VALUES ('Monologuing (and When to Stop)'),
       ('Doomsday Devices'),
       ('Volcano Lairs'),
       ('Secret Island Real Estate'),
       ('Recruiting Minions'),
       ('Henchman Retention'),
       ('Prison Breaks'),
       ('Disguises and Fake Moustaches');

INSERT INTO lms.lms_module_sub_modules (module_id, sub_module_id)
SELECT m.id, s.id
FROM (VALUES ('Evil Planning 101',   'Monologuing (and When to Stop)'),
             ('Evil Planning 101',   'Doomsday Devices'),
             ('Lair Management',     'Volcano Lairs'),
             ('Lair Management',     'Secret Island Real Estate'),
             ('Henchman Leadership', 'Recruiting Minions'),
             ('Henchman Leadership', 'Henchman Retention'),
             ('Escaping Justice',    'Prison Breaks'),
             ('Escaping Justice',    'Disguises and Fake Moustaches')) AS v(module, sub_module)
JOIN lms.lms_modules     m ON m.name = v.module
JOIN lms.lms_sub_modules s ON s.name = v.sub_module;


-- ---------------------------------------------------------------------
-- Codelabs
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_codelabs (name, description)
VALUES ('Write a Monologue Under 30 Seconds',
        'Explain your master plan before the hero escapes. Bonus points if you never explain it at all.'),
       ('Build Your First -inator',
        'Design, build and test a device ending in "-inator". Self-destruct button is mandatory and must be clearly labelled.'),
       ('Laser Calibration Lab',
        'Slow-moving lasers give heroes time to escape. Learn to aim, fire and stop narrating while doing so.'),
       ('Lava Temperature Monitoring',
        'Implement alerts for when the lava gets too close to the server room.'),
       ('Shark Tank Maintenance',
        'Feeding schedules, water quality and fitting frickin'' laser beams to their heads.'),
       ('Minion Onboarding Flow',
        'Build a welcome flow for new henchmen: matching jumpsuits, a badge and a short safety briefing they will ignore.'),
       ('Exit Interviews for Defeated Henchmen',
        'Collect feedback from henchmen who were knocked out by a single punch. Identify patterns.'),
       ('Tunnel Digging with a Spoon',
        'Estimate how long it takes to escape a high-security prison with cutlery. Write the algorithm, then optimise it.'),
       ('Blending into a Crowd',
        'Pick a disguise that does not include a cape, a scar or ominous background music.');

INSERT INTO lms.lms_sub_module_codelabs (sub_module_id, codelab_id)
SELECT s.id, c.id
FROM (VALUES ('Monologuing (and When to Stop)', 'Write a Monologue Under 30 Seconds'),
             ('Doomsday Devices',               'Build Your First -inator'),
             ('Doomsday Devices',               'Laser Calibration Lab'),
             ('Volcano Lairs',                  'Lava Temperature Monitoring'),
             ('Volcano Lairs',                  'Shark Tank Maintenance'),
             ('Secret Island Real Estate',      'Shark Tank Maintenance'),
             ('Recruiting Minions',             'Minion Onboarding Flow'),
             ('Henchman Retention',             'Exit Interviews for Defeated Henchmen'),
             ('Prison Breaks',                  'Tunnel Digging with a Spoon'),
             ('Disguises and Fake Moustaches',  'Blending into a Crowd')) AS v(sub_module, codelab)
JOIN lms.lms_sub_modules s ON s.name = v.sub_module
JOIN lms.lms_codelabs    c ON c.name = v.codelab;


-- ---------------------------------------------------------------------
-- Classes
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_classes (name, course_id)
SELECT v.class_name, c.id
FROM (VALUES ('Dark Side Cohort',   'Villainy Fundamentals'),
             ('Class of Doom',      'Villainy Fundamentals'),
             ('Volcano Lair Squad', 'Advanced World Domination')) AS v(class_name, course)
JOIN lms.lms_courses c ON c.name = v.course;


-- ---------------------------------------------------------------------
-- Users
-- NOTE: keycloak_id values are placeholders. Replace them with the real
-- Keycloak user IDs if you want to log in as these users.
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_users (keycloak_id, firstname, lastname, display_name, email)
VALUES
    -- Coaches
    ('seed-coach-vader',        'Anakin',    'Skywalker',        'Darth Vader',       'darth.vader@villain-academy.test'),
    ('seed-coach-voldemort',    'Tom',       'Riddle',           'Lord Voldemort',    'voldemort@villain-academy.test'),
    ('seed-coach-thanos',       'Thanos',    'of Titan',         'Thanos',            'thanos@villain-academy.test'),
    ('seed-coach-ursula',       'Ursula',    'Sea Witch',        'Ursula',            'ursula@villain-academy.test'),
    ('seed-coach-doofenshmirtz','Heinz',     'Doofenshmirtz',    'Dr. Doofenshmirtz', 'doofenshmirtz@villain-academy.test'),
    ('seed-coach-gru',          'Felonius',  'Gru',              'Gru',               'gru@villain-academy.test'),
    -- Students
    ('seed-student-draco',      'Draco',     'Malfoy',           'Draco',             'draco.malfoy@villain-academy.test'),
    ('seed-student-bellatrix',  'Bellatrix', 'Lestrange',        'Bellatrix',         'bellatrix@villain-academy.test'),
    ('seed-student-cruella',    'Cruella',   'De Vil',           'Cruella',           'cruella@villain-academy.test'),
    ('seed-student-kylo',       'Ben',       'Solo',             'Kylo Ren',          'kylo.ren@villain-academy.test'),
    ('seed-student-hans',       'Hans',      'Westergaard',      'Prince Hans',       'hans@villain-academy.test'),
    ('seed-student-loki',       'Loki',      'Laufeyson',        'Loki',              'loki@villain-academy.test'),
    ('seed-student-plankton',   'Sheldon',   'Plankton',         'Plankton',          'plankton@villain-academy.test'),
    ('seed-student-lex',        'Lex',       'Luthor',           'Lex Luthor',        'lex.luthor@villain-academy.test'),
    ('seed-student-hades',      'Hades',     'of the Underworld','Hades',             'hades@villain-academy.test');


-- ---------------------------------------------------------------------
-- Coaches
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_coaches (user_id)
SELECT u.id
FROM lms.lms_users u
WHERE u.email IN ('darth.vader@villain-academy.test',
                  'voldemort@villain-academy.test',
                  'thanos@villain-academy.test',
                  'ursula@villain-academy.test',
                  'doofenshmirtz@villain-academy.test',
                  'gru@villain-academy.test');

INSERT INTO lms.lms_class_coaches (class_id, coach_id)
SELECT c.id, u.id
FROM (VALUES ('Dark Side Cohort',   'darth.vader@villain-academy.test'),
             ('Class of Doom',      'voldemort@villain-academy.test'),
             ('Class of Doom',      'ursula@villain-academy.test'),
             ('Class of Doom',      'gru@villain-academy.test'),
             ('Volcano Lair Squad', 'thanos@villain-academy.test'),
             ('Volcano Lair Squad', 'doofenshmirtz@villain-academy.test'),
             ('Volcano Lair Squad', 'gru@villain-academy.test')) AS v(class_name, email)
JOIN lms.lms_classes c ON c.name  = v.class_name
JOIN lms.lms_users   u ON u.email = v.email;


-- ---------------------------------------------------------------------
-- Students (Hades has no class yet: tests the nullable class_id)
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_students (user_id, class_id)
SELECT u.id, c.id
FROM (VALUES ('draco.malfoy@villain-academy.test', 'Class of Doom'),
             ('bellatrix@villain-academy.test',    'Class of Doom'),
             ('cruella@villain-academy.test',      'Class of Doom'),
             ('kylo.ren@villain-academy.test',     'Dark Side Cohort'),
             ('hans@villain-academy.test',         'Dark Side Cohort'),
             ('loki@villain-academy.test',         'Volcano Lair Squad'),
             ('plankton@villain-academy.test',     'Volcano Lair Squad'),
             ('lex.luthor@villain-academy.test',   'Volcano Lair Squad'),
             ('hades@villain-academy.test',        NULL)) AS v(email, class_name)
JOIN      lms.lms_users   u ON u.email = v.email
LEFT JOIN lms.lms_classes c ON c.name  = v.class_name;


-- ---------------------------------------------------------------------
-- Codelab comments
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_codelab_comments (student_id, codelab_id, comment, created_at)
SELECT u.id, c.id, v.comment, NOW() - v.age
FROM (VALUES
    ('kylo.ren@villain-academy.test',     'Write a Monologue Under 30 Seconds',
     'Mine was 45 minutes. I don''t see why that is a problem. I will finish what Vader started.', INTERVAL '6 days'),
    ('hans@villain-academy.test',         'Write a Monologue Under 30 Seconds',
     'Pro tip: reveal your plan AFTER the coronation, not before.',                                  INTERVAL '5 days'),
    ('plankton@villain-academy.test',     'Build Your First -inator',
     'My Formula-Stealinator blew up again. Is that a bug or a feature?',                            INTERVAL '4 days'),
    ('lex.luthor@villain-academy.test',   'Laser Calibration Lab',
     'Calibrated perfectly. A man in a cape still flew straight through it.',                        INTERVAL '3 days'),
    ('loki@villain-academy.test',         'Blending into a Crowd',
     'Easiest lab so far. I simply became someone else.',                                           INTERVAL '2 days'),
    ('draco.malfoy@villain-academy.test', 'Minion Onboarding Flow',
     'My father will hear about how long this codelab took.',                                        INTERVAL '1 day'),
    ('cruella@villain-academy.test',      'Shark Tank Maintenance',
     'Could we swap the sharks for dalmatians? Asking for a coat.',                                  INTERVAL '12 hours'),
    ('bellatrix@villain-academy.test',    'Tunnel Digging with a Spoon',
     'Why dig when you can just blow the wall up?',                                                  INTERVAL '2 hours')
) AS v(email, codelab, comment, age)
JOIN lms.lms_users    u ON u.email = v.email
JOIN lms.lms_codelabs c ON c.name  = v.codelab;
