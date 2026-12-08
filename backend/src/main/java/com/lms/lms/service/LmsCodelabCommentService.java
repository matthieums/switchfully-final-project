package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCodelabCommentCreateRequest;
import com.lms.lms.api.dto.LmsCodelabCommentResponse;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsCodelabComment;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.exception.CodelabNotFoundException;
import com.lms.lms.mapper.LmsCodelabCommentMapper;
import com.lms.lms.repository.LmsCodelabCommentRepository;
import com.lms.lms.repository.LmsCodelabRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LmsCodelabCommentService {

    private final UserService userService;
    private LmsCodelabCommentRepository lmsCodelabCommentRepository;
    private StudentService studentService;
    private LmsCodelabRepository lmsCodelabRepository;
    private LmsCodelabCommentMapper codelabCommentMapper;


    public LmsCodelabCommentService(LmsCodelabCommentRepository lmsCodelabCommentRepository, StudentService studentService, LmsCodelabRepository lmsCodelabRepository, LmsCodelabCommentMapper codelabCommentMapper, UserService userService) {
        this.lmsCodelabCommentRepository = lmsCodelabCommentRepository;
        this.studentService = studentService;
        this.lmsCodelabRepository = lmsCodelabRepository;
        this.codelabCommentMapper = codelabCommentMapper;
        this.userService = userService;
    }

    public LmsCodelabCommentResponse createComment(LmsCodelabCommentCreateRequest request, Long codelabId) {
        LmsStudent student = studentService.findById(userService.currentUserId());
        LmsCodelab codelab = lmsCodelabRepository.findById(codelabId).orElseThrow(CodelabNotFoundException::new);
        LmsCodelabComment newComment = codelabCommentMapper.toEntity(request, codelab, student);
        LmsCodelabComment comment = lmsCodelabCommentRepository.save(newComment);
        return codelabCommentMapper.toResponse(comment);
    }

    public List<LmsCodelabCommentResponse> getComments(Long codelabId) {
        if (!lmsCodelabRepository.existsById(codelabId)) {
            throw new CodelabNotFoundException();
        }
        Long currentUserId = userService.currentUserId();
        return codelabCommentMapper.toResponse(
                lmsCodelabCommentRepository.findByCodelabIdAndStudentIdOrderByCreatedAtAsc(codelabId, currentUserId)
        );
    }
}
