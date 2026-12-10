package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCodelabCommentCreateRequest;
import com.lms.lms.api.dto.LmsCodelabCommentResponse;
import com.lms.lms.domain.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LmsCodelabCommentMapper {

    public LmsCodelabCommentMapper() {
    }

    public static LmsCodelabComment toEntity(LmsCodelabCommentCreateRequest request, LmsCodelab codelab, LmsStudent student) {
        return new LmsCodelabComment(student, codelab, request.message());
    }

    public static LmsCodelabCommentResponse toResponse(LmsCodelabComment comment) {
        return new LmsCodelabCommentResponse(comment.getId(), comment.getComment(), comment.getCreatedAt());
    }

    public static List<LmsCodelabCommentResponse> toResponse(List<LmsCodelabComment> comments) {
        return comments.stream()
                .map(comment -> toResponse(comment))
                .toList();
    }
}
