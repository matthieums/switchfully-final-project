package com.lms.lms.service;

import com.lms.lms.api.dto.LmsModuleCreateRequest;
import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.repository.LmsModuleRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

@Service
public class LmsModuleService {

    LmsModuleRepository lmsModuleRepository;

    public LmsModuleService(LmsModuleRepository lmsModuleRepository) {
        this.lmsModuleRepository = lmsModuleRepository;
    }

    public LmsModuleResponse createModule(LmsModuleCreateRequest request) {
        return lmsModuleRepository.save();
    }
}
