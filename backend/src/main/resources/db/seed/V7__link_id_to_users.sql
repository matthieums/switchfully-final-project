UPDATE lms.lms_users u
SET keycloak_id = v.keycloak_id
    FROM (VALUES
    -- Coach
    ('dr.evil@villain-academy.test',      '8e3a4f75-6902-4891-bf45-378373bb0cc9'),
    -- Students
    ('farquaad@villain-academy.test',     '951021bd-d2a1-44ab-b4b0-2dd1e9eb9249'),
    ('draco.malfoy@villain-academy.test', '90067740-19d6-47f4-8d3a-377f35da54df'),
    ('bellatrix@villain-academy.test',    '9a896891-10c1-4cf8-b947-59797c686f6a')
) AS v(email, keycloak_id)
WHERE u.email = v.email;