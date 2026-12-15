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
import com.lms.lms.repository.LmsSubModuleRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@Transactional
public class LmsModuleService {


    private final LmsModuleRepository lmsModuleRepository;
    private final LmsSubModuleService lmsSubModuleService;
    private final LmsCourseService lmsCourseService;
    private final LmsModuleMapper lmsModuleMapper;
    private final LmsSubModuleRepository lmsSubModuleRepository;

    public LmsModuleService(LmsModuleRepository lmsModuleRepository,
                            LmsSubModuleService lmsSubModuleService,
                            LmsCourseService lmsCourseService,
                            LmsModuleMapper lmsModuleMapper, LmsSubModuleRepository lmsSubModuleRepository)
    {
        this.lmsModuleRepository = lmsModuleRepository;
        this.lmsSubModuleService = lmsSubModuleService;
        this.lmsCourseService = lmsCourseService;
        this.lmsModuleMapper = lmsModuleMapper;
        this.lmsSubModuleRepository = lmsSubModuleRepository;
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

    public Set<LmsModule> getAll() {
        return new HashSet<>(lmsModuleRepository.findAll());
    }

    public void addModule(Long moduleId, Long submoduleId) {
        LmsModule module = lmsModuleRepository.findById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module not found."));

        LmsSubModule subModule = lmsSubModuleRepository.findById(submoduleId)
                .orElseThrow(() -> new NotFoundException("SubModule not found."));

        module.add(subModule);
    }

    public void removeSubModule(Long moduleId, Long submoduleId) {
        LmsModule module = lmsModuleRepository.findById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module not found."));

        LmsSubModule subModule = lmsSubModuleRepository.findById(submoduleId)
                .orElseThrow(() -> new NotFoundException("SubModule not found."));

        module.removeSubModule(subModule);
    }
}