package com.lms.lms.service;

import com.lms.lms.api.dto.CodelabCreatedResponse;
import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabUpdateRequest;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.exception.CodelabNotFoundException;
import com.lms.lms.mapper.LmsCodelabMapper;
import com.lms.lms.repository.LmsCodelabRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LmsCodelabService {
    private final LmsCodelabRepository lmsCodelabRepository;
    private final LmsCodelabMapper lmsCodelabMapper;

    public LmsCodelabService(LmsCodelabRepository lmsCodelabRepository, LmsCodelabMapper lmsCodelabMapper) {
        this.lmsCodelabRepository = lmsCodelabRepository;
        this.lmsCodelabMapper = lmsCodelabMapper;
    }

    public CodelabCreatedResponse createCodelab(CodelabCreateRequest request) {
        LmsCodelab codelab = lmsCodelabRepository.save(
                lmsCodelabMapper.toEntity(request));
        return lmsCodelabMapper.toResponse(codelab);
    }

    public CodelabCreatedResponse update(Long id, CodelabUpdateRequest request) {
        LmsCodelab codelabToupdate = lmsCodelabRepository.findById(id)
                .orElseThrow(CodelabNotFoundException::new);
        codelabToupdate.setName(request.name());
        codelabToupdate.setDescription(request.description());
        return lmsCodelabMapper.toResponse(lmsCodelabRepository.save(codelabToupdate));
    }



}