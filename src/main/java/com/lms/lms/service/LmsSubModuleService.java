package com.lms.lms.service;

import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.repository.LmsSubModuleRepository;
import org.springframework.stereotype.Service;

@Service
public class LmsSubModuleService {

    private final LmsSubModuleRepository lmsSubModuleRepository;

    public LmsSubModuleService(LmsSubModuleRepository lmsSubModuleRepository) {
        this.lmsSubModuleRepository = lmsSubModuleRepository;
    }

    public void save(LmsSubModule subModule){
        lmsSubModuleRepository.save(subModule);
    }



}
