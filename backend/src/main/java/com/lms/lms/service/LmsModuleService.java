package com.lms.lms.service;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.exception.ModuleNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.mapper.LmsModuleMapper;
import com.lms.lms.mapper.LmsSubModuleMapper;
import com.lms.lms.repository.LmsModuleRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class LmsModuleService {


    private final LmsModuleRepository lmsModuleRepository;
    private final LmsSubModuleService lmsSubModuleService;
    private final LmsCourseService lmsCourseService;
    private final LmsModuleMapper lmsModuleMapper;

    public LmsModuleService(LmsModuleRepository lmsModuleRepository,
                            LmsSubModuleService lmsSubModuleService,
                            LmsCourseService lmsCourseService,
                            LmsModuleMapper lmsModuleMapper)
    {
        this.lmsModuleRepository = lmsModuleRepository;
        this.lmsSubModuleService = lmsSubModuleService;
        this.lmsCourseService = lmsCourseService;
        this.lmsModuleMapper = lmsModuleMapper;
    }


    public LmsSubModuleResponse createSubModule(
            long moduleId,
            LmsCreateSubModuleRequest request) {


        LmsModule module = lmsModuleRepository
                .findById(moduleId)
                .orElseThrow(ModuleNotFoundException::new);

        LmsSubModule subModule = LmsSubModuleMapper.toEntity(request);

        lmsSubModuleService.save(subModule);

        module.add(subModule);

        return LmsSubModuleMapper.toResponse(subModule, moduleId);

    }

    public LmsSubModuleSummaryResponse createSubModule(
            LmsCreateSubModuleRequest request) {
        LmsSubModule subModule = LmsSubModuleMapper.toEntity(request);
        lmsSubModuleService.save(subModule);

        return LmsSubModuleMapper.toSummaryResponse(subModule);
    }

    public LmsModuleResponse createModule(Long courseId, LmsModuleCreateRequest request) {
        LmsCourse course = lmsCourseService.findById(courseId);
        LmsModule module = lmsModuleRepository.save(lmsModuleMapper.toEntity(request));
        course.addModule(module);
        return lmsModuleMapper.toResponse(module);
    }

    public LmsModuleResponse createModule(LmsModuleCreateRequest request) {
        LmsModule module = lmsModuleRepository.save(lmsModuleMapper.toEntity(request));
        return lmsModuleMapper.toResponse(module);
    }

    public LmsModule findById(Long id) {
        return lmsModuleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Module not found."));
    }

    public LmsModule update(Long id, LmsModuleUpdateRequest request){
        LmsModule module = lmsModuleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Module not found."));

        module.setName(request.name());

        return module;
    }


}