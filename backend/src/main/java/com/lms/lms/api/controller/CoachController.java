package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsCoachDetails;
import com.lms.lms.api.dto.LmsCoachResponse;
import com.lms.lms.mapper.LmsCoachMapper;
import com.lms.lms.service.LmsCoachService;
import com.lms.lms.service.UserService;
import io.swagger.v3.oas.models.media.UUIDSchema;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coaches")
public class CoachController {
    LmsCoachService coachService;
    UserService userService;

    public CoachController(LmsCoachService coachService, UserService userService) {
        this.coachService = coachService;
        this.userService = userService;
    }

    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/me")
    public LmsCoachDetails getMyProfile() {
        Long id = userService.currentUserId();
        return LmsCoachMapper.toDetails(coachService.findById(id));
    }
}
