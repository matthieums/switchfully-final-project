package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCreateSubModuleRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.mapper.LmsSubModuleMapper;
import com.lms.lms.repository.LmsModuleRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

@Service
public class LmsModuleService {


    private final LmsModuleRepository lmsModuleRepository;
    private final LmsSubModuleService LmsSubModuleService;


    public LmsModuleService(LmsModuleRepository lmsModuleRepository, LmsSubModuleService lmsSubModuleService) {
        this.lmsModuleRepository = lmsModuleRepository;
        LmsSubModuleService = lmsSubModuleService;
    }

    @Transactional
    public LmsSubModuleResponse createSubModule(
            long moduleId,
            LmsCreateSubModuleRequest request) {


        LmsModule module = lmsModuleRepository
                .findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        LmsSubModule subModule = LmsSubModuleMapper.toEntity(request);

        LmsSubModuleService.save(subModule);

        module.getSubModules().add(subModule);

        return LmsSubModuleMapper.toResponse(subModule, moduleId);

    }
}
