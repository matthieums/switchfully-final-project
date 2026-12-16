UPDATE lms.lms_users u
SET keycloak_id = v.keycloak_id
    FROM (VALUES ('voldemort@villain-academy.test', '23186d54-8afc-45b5-9d5f-0658f3fc8240'),
             ('thanos@villain-academy.test',    '9d554777-7023-4197-849c-239aa9b39eaf'),
             ('ursula@villain-academy.test',    '60ad0962-4d82-431e-8432-02b6f330c9ba')) AS v(email, keycloak_id)
WHERE u.email = v.email;