package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCodelabCommentCreateRequest;
import com.lms.lms.api.dto.LmsCodelabCommentCreatedResponse;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsCodelabComment;
import com.lms.lms.domain.Student;
import com.lms.lms.exception.CodelabNotFoundException;
import com.lms.lms.mapper.LmsCommentMapper;
import com.lms.lms.repository.LmsCodelabCommentRepository;
import com.lms.lms.repository.LmsCodelabRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LmsCodelabCommentService {

    private LmsCodelabCommentRepository lmsCodelabCommentRepository;
    private StudentService studentService;
    private LmsCodelabRepository lmsCodelabRepository;
    private LmsCommentMapper codelabCommentMapper;


    public LmsCodelabCommentService(LmsCodelabCommentRepository lmsCodelabCommentRepository, StudentService studentService, LmsCodelabRepository lmsCodelabRepository, LmsCommentMapper codelabCommentMapper) {
        this.lmsCodelabCommentRepository = lmsCodelabCommentRepository;
        this.studentService = studentService;
        this.lmsCodelabRepository = lmsCodelabRepository;
        this.codelabCommentMapper = codelabCommentMapper;
    }

    public LmsCodelabCommentCreatedResponse createCodelab(LmsCodelabCommentCreateRequest request, Long codelabId) {

        Student student = studentService.findById();
        LmsCodelab codelab = lmsCodelabRepository.findById(codelabId).orElseThrow(CodelabNotFoundException::new);
        LmsCodelabComment comment = lmsCodelabCommentRepository.save(codelabCommentMapper.toEntity(request, codelab, student));
        return lsmC
    }
}
