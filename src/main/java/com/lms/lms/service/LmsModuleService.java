package com.lms.lms.service;

import com.lms.lms.api.dto.LmsModuleCreateRequest;
import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.mapper.LmsModuleMapper;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsModuleRepository;
import jakarta.validation.Valid;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;

@Service
public class LmsModuleService {
    private final LmsModuleRepository lmsModuleRepository;
    private final LmsCourseService lmsCourseService;
    private final LmsModuleMapper lmsModuleMapper;

    public LmsModuleService(LmsModuleRepository lmsModuleRepository, LmsCourseService lmsCourseService, LmsModuleMapper lmsModuleMapper) {
        this.lmsModuleRepository = lmsModuleRepository;
        this.lmsCourseService = lmsCourseService;
        this.lmsModuleMapper = lmsModuleMapper;
    }

    public LmsModuleResponse createModule(Long courseId, LmsModuleCreateRequest request) {
        LmsCourse course = lmsCourseService.findById(courseId);
        LmsModule module = lmsModuleRepository.save(lmsModuleMapper.toEntity(request));
        course.addModule(module);
        return lmsModuleMapper.toResponse(module);
    }
}
