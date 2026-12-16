package com.lms.lms.service;

import com.lms.lms.api.dto.ListOverviewLmsSubModulesResponse;
import com.lms.lms.api.dto.LmsSubModuleIncludeCodelabsResponse;
import com.lms.lms.api.dto.UpdateLmsSubModuleRequest;
import com.lms.lms.api.dto.UpdatedLmsSubModuleResponse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.exception.ModuleNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.mapper.LmsSubModuleMapper;
import com.lms.lms.repository.LmsModuleRepository;
import com.lms.lms.repository.LmsSubModuleRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class LmsSubModuleService {

    private final LmsSubModuleRepository lmsSubModuleRepository;
    private final LmsModuleRepository lmsModuleRepository;
    private final StudentAccessService studentAccessService;

    public LmsSubModuleService(LmsSubModuleRepository lmsSubModuleRepository, LmsModuleRepository lmsModuleRepository, StudentAccessService studentAccessService) {
        this.lmsSubModuleRepository = lmsSubModuleRepository;
        this.lmsModuleRepository = lmsModuleRepository;
        this.studentAccessService = studentAccessService;
    }

    public void save(LmsSubModule subModule){
        lmsSubModuleRepository.save(subModule);
    }

    @PreAuthorize("hasRole('COACH')")
    @Transactional
    public UpdatedLmsSubModuleResponse updateSubModule(long subModuleId, @Valid UpdateLmsSubModuleRequest request) {

        LmsSubModule subModule = lmsSubModuleRepository.findById(subModuleId).orElseThrow(ModuleNotFoundException::new);

        String oldName = subModule.getName();
        subModule.setName(request.newName());

        return LmsSubModuleMapper.toUpdateResponse(oldName, subModule.getName());
    }

    @PreAuthorize("hasRole('COACH')")
    @Transactional
    public ListOverviewLmsSubModulesResponse getOverviewLmsSubModules(long moduleId) {

        if (!studentAccessService.hasModuleAccess(moduleId)) {
            throw new AccessDeniedException("Access Denied");
        }

        LmsModule module = lmsModuleRepository.findById(moduleId)
                .orElseThrow(ModuleNotFoundException::new);

        return LmsSubModuleMapper.toListOverviewResponse(module.getSubModules().stream().toList());
    }

    @PreAuthorize("hasRole('COACH')")
    @Transactional
    public LmsSubModuleIncludeCodelabsResponse getLmsSubModulesIncludeCodelabs(long subModuleId) {

        LmsSubModule subModule = lmsSubModuleRepository.findById(subModuleId)
                .orElseThrow(() -> new NotFoundException("SubModule not found."));

        return LmsSubModuleMapper.toSubModuleIncludeCodelabsResponse(subModule);
    }

    @PreAuthorize("hasRole('COACH')")
    @Transactional
    public ListOverviewLmsSubModulesResponse getAllLmsSubModules() {
        return LmsSubModuleMapper.toListOverviewResponse(lmsSubModuleRepository.findAll());
    }
}
