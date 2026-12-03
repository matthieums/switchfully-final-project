package com.lms.lms.service;

import com.lms.lms.api.dto.ListOverviewLmsSubModulesResponse;
import com.lms.lms.api.dto.UpdateLmsSubModuleRequest;
import com.lms.lms.api.dto.UpdatedLmsSubModuleResponse;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.exception.ModuleNotFoundException;
import com.lms.lms.mapper.LmsSubModuleMapper;
import com.lms.lms.repository.LmsSubModuleRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class LmsSubModuleService {

    private final LmsSubModuleRepository lmsSubModuleRepository;

    public LmsSubModuleService(LmsSubModuleRepository lmsSubModuleRepository) {
        this.lmsSubModuleRepository = lmsSubModuleRepository;
    }

    public void save(LmsSubModule subModule){
        lmsSubModuleRepository.save(subModule);
    }

    @Transactional
    public UpdatedLmsSubModuleResponse updateSubModule(long subModuleId, @Valid UpdateLmsSubModuleRequest request) {

        LmsSubModule subModule = lmsSubModuleRepository.findById(subModuleId).orElseThrow(ModuleNotFoundException::new);

        String oldName = subModule.getName();
        subModule.setName(request.newName());

        return LmsSubModuleMapper.toUpdateResponse(oldName, subModule.getName());
    }

    public ListOverviewLmsSubModulesResponse getOverviewLmsSubModules() {
        return LmsSubModuleMapper.toListOverviewResponse(lmsSubModuleRepository.findAll().stream().toList());
    }
}
