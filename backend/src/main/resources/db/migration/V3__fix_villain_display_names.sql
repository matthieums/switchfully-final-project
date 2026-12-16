UPDATE lms.lms_users u
SET display_name = v.new_name
    FROM (VALUES ('darth.vader@villain-academy.test',   'DarthVader'),
             ('voldemort@villain-academy.test',     'LordVoldemort'),
             ('doofenshmirtz@villain-academy.test', 'DrDoofenshmirtz'),
             ('kylo.ren@villain-academy.test',      'KyloRen'),
             ('hans@villain-academy.test',          'PrinceHans'),
             ('lex.luthor@villain-academy.test',    'LexLuthor')) AS v(email, new_name)
WHERE u.email = v.email;