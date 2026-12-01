package com.lms.lms.service;

import com.lms.lms.api.dto.CodelabResponse;
import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.mapper.LmsCodelabMapper;
import com.lms.lms.repository.LmsCodelabRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LmsCodelabService {
    private final LmsCodelabRepository codeLabRepositoryLms;
    private final LmsCodelabMapper lmsCodelabMapper;

    public LmsCodelabService(LmsCodelabRepository codeLabRepositoryLms, LmsCodelabMapper lmsCodelabMapper) {
        this.codeLabRepositoryLms = codeLabRepositoryLms;
        this.lmsCodelabMapper = lmsCodelabMapper;
    }

    public CodelabResponse createCodelab(CodelabCreateRequest request) {
        LmsCodelab codelab = codeLabRepositoryLms.save(
                lmsCodelabMapper.toEntity(request));
        return lmsCodelabMapper.toResponse(codelab);
    }

    private void verifyCodelabNameIsUnique(String name) {
      //if (codeLabRepository.existsByName(name)) throw codelabConflictException.duplicateDivisionException(name);
        if (codeLabRepositoryLms.existsByName(name)) throw new IllegalArgumentException(name);
    }

}
