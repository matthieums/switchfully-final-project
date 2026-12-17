-- ---------------------------------------------------------------------
-- Users
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_users (keycloak_id, firstname, lastname, display_name, email)
VALUES ('seed-coach-drevil',         'Douglas', 'Powers',   'DrEvil',       'dr.evil@villain-academy.test'),
       ('seed-student-farquaad',     'Lord',    'Farquaad', 'LordFarquaad', 'farquaad@villain-academy.test');


-- ---------------------------------------------------------------------
-- Dr. Evil: coach of the Volcano Lair Squad (he knows a thing or two about lairs)
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_coaches (user_id)
SELECT id FROM lms.lms_users WHERE email = 'dr.evil@villain-academy.test';

INSERT INTO lms.lms_class_coaches (class_id, coach_id)
SELECT c.id, u.id
FROM lms.lms_classes c
         JOIN lms.lms_users   u ON u.email = 'dr.evil@villain-academy.test'
WHERE c.name = 'Volcano Lair Squad';


-- ---------------------------------------------------------------------
-- Lord Farquaad: student in the Class of Doom
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_students (user_id, class_id)
SELECT u.id, c.id
FROM lms.lms_users   u
         JOIN lms.lms_classes c ON c.name = 'Class of Doom'
WHERE u.email = 'farquaad@villain-academy.test';


-- ---------------------------------------------------------------------
-- Codelab comments
-- ---------------------------------------------------------------------
INSERT INTO lms.lms_codelab_comments (student_id, codelab_id, comment, created_at)
SELECT u.id, c.id, v.comment, NOW() - v.age
FROM (VALUES
          ('farquaad@villain-academy.test', 'Minion Onboarding Flow',
           'Can the onboarding include a mandatory loyalty quiz? Asking for my kingdom.', INTERVAL '3 hours'),
          ('farquaad@villain-academy.test', 'Blending into a Crowd',
           'Is there a version of this lab for people who prefer to stand out? Tall people, for instance.', INTERVAL '1 hour')
     ) AS v(email, codelab, comment, age)
         JOIN lms.lms_users    u ON u.email = v.email
         JOIN lms.lms_codelabs c ON c.name  = v.codelab;