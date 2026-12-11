package com.lms.lms.service;

import com.lms.lms.domain.LmsClass;
import com.lms.lms.exception.ForbiddenException;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService {
    private final UserService userService;
    private final LmsCoachService lmsCoachService;
    private final StudentService studentService;

    public AuthorizationService(
            UserService userService,
            LmsCoachService lmsCoachService,
            StudentService studentService
    ) {
        this.userService = userService;
        this.lmsCoachService = lmsCoachService;
        this.studentService = studentService;
    }

    public void assertCanViewClassDetails(LmsClass lmsClass) {
        Long userId = userService.currentUserId();
        boolean allowed;

        if (userService.currentUserIsCoach()) {
            allowed = lmsCoachService.getCoachesFromClass(lmsClass.getId())
                    .stream()
                    .anyMatch(c -> c.getId().equals(userId));

        } else if (userService.currentUserIsStudent()) {
            allowed = studentService.getStudentsFromClass(lmsClass.getId())
                    .stream()
                    .anyMatch(s -> s.getId().equals(userId));
        } else {
            throw new IllegalStateException("User is neither a coach nor a student.");
        }

        if (!allowed) {
            throw new ForbiddenException("You cannot view this class.");
        }
    }


}
