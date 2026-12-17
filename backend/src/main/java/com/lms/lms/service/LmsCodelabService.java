package com.lms.lms.service;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.exception.CodelabNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.mapper.LmsCodelabMapper;
import com.lms.lms.repository.LmsCodelabRepository;
import com.lms.lms.repository.LmsSubModuleRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Validated
@Transactional
public class LmsCodelabService {
    private final LmsCodelabRepository lmsCodelabRepository;
    private final LmsCodelabMapper lmsCodelabMapper;
    private final LmsSubModuleRepository lmsSubModuleRepository;

    public LmsCodelabService(LmsCodelabRepository lmsCodelabRepository, LmsCodelabMapper lmsCodelabMapper, LmsSubModuleRepository lmsSubModuleRepository) {
        this.lmsCodelabRepository = lmsCodelabRepository;
        this.lmsCodelabMapper = lmsCodelabMapper;
        this.lmsSubModuleRepository = lmsSubModuleRepository;
    }

    @PreAuthorize("""
        hasRole('COACH') or
        (hasRole('STUDENT') and 
        @studentAccessService.hasCodelabAccess(#codelabId))
""")
    public CodelabDetailResponse getCodelab(Long codelabId) {
        LmsCodelab codelab = lmsCodelabRepository.findById(codelabId)
                .orElseThrow(CodelabNotFoundException::new);
        return lmsCodelabMapper.toDetailResponse(codelab);
    }

    @PreAuthorize("hasRole('COACH')")
    public CodelabCreatedResponse createCodelab(@NotNull @Valid CodelabCreateRequest request) {
        LmsCodelab codelab = lmsCodelabRepository.save(
                lmsCodelabMapper.toEntity(request));
        return lmsCodelabMapper.toCreatedResponse(codelab);
    }

    @PreAuthorize("hasRole('COACH')")
    public CodelabDetailResponse update(Long codelabId, @NotNull @Valid CodelabUpdateRequest request) {
        LmsCodelab codelab = lmsCodelabRepository.findById(codelabId)
                .orElseThrow(CodelabNotFoundException::new);

        codelab.setName(request.name());
        codelab.setDescription(request.description());

        Set<LmsSubModule> newSubModules = new HashSet<>(lmsSubModuleRepository.findAllById(request.subModuleIds()));

        if (newSubModules.size() != request.subModuleIds().size()) {
            throw new NotFoundException("Submodule not found");
        }
        codelab.updateSubModules(newSubModules);
        return lmsCodelabMapper.toDetailResponse(codelab);
    }

    @PreAuthorize("hasRole('COACH')")
    @Transactional(readOnly = true)
    public List<CodelabResponse> getAllCodelabs() {
        return lmsCodelabRepository.findAll().stream()
                .map(LmsCodelabMapper::toResponse)
                .toList();
    }

}