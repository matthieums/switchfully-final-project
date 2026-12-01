package com.lms.lms.api.controller;


import com.lms.lms.api.dto.LmsModuleCreateRequest;
import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.service.LmsModuleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/modules")
public class LmsModuleController {

    LmsModuleService lmsModuleService;

    public LmsModuleController(LmsModuleService lmsModuleService) {
        this.lmsModuleService = lmsModuleService;
    }

    @PostMapping
    public LmsModuleResponse createModule(@Valid LmsModuleCreateRequest request){
        return lmsModuleService.createModule(request);
    }

}
