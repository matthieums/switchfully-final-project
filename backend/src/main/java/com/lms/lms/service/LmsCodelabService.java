package com.lms.lms.service;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.exception.CodelabNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.mapper.LmsCodelabMapper;
import com.lms.lms.repository.LmsCodelabRepository;
import com.lms.lms.repository.LmsSubModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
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

    public CodelabDetailResponse getCodelab(Long codelabId) {
        LmsCodelab codelab = lmsCodelabRepository.findById(codelabId)
                .orElseThrow(CodelabNotFoundException::new);
        return lmsCodelabMapper.toDetailResponse(codelab);
    }

    public List<CodelabDetailResponse> getAllCodelabs() {
        return lmsCodelabRepository.findAll().stream()
                .map(lmsCodelabMapper::toDetailResponse)
                .toList();
    }

    public CodelabCreatedResponse createCodelab(CodelabCreateRequest request) {
        LmsCodelab codelab = lmsCodelabRepository.save(
                lmsCodelabMapper.toEntity(request));
        return lmsCodelabMapper.toCreatedResponse(codelab);
    }


    public CodelabDetailResponse update(Long codelabId, CodelabUpdateRequest request) {
        LmsCodelab codelab = lmsCodelabRepository.findById(codelabId)
                .orElseThrow(CodelabNotFoundException::new);

        codelab.setName(request.name());
        codelab.setDescription(request.description());

        Set<Long> ids = request.subModuleIds() != null ? request.subModuleIds() : Set.of();
        Set<LmsSubModule> newSubModules = new HashSet<>(lmsSubModuleRepository.findAllById(request.subModuleIds()));

        if (newSubModules.size() != request.subModuleIds().size()) {
            throw new NotFoundException("Submodule not found");
        }
        codelab.updateSubModules(newSubModules);
        return lmsCodelabMapper.toDetailResponse(codelab);
    }

    public List<CodelabResponse> getAllCodelabs() {
        return lmsCodelabRepository.findAll().stream()
                .map(LmsCodelabMapper::toResponse)
                .toList();
    }
}