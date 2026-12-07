package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCodelabCommentCreateRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.domain.*;

public class LmsCommentMapper {

    public LmsCommentMapper() {
    }

    public static LmsCodelabComment toEntity(LmsCodelabCommentCreateRequest request, LmsCodelab codelab, Student student){
        LmsCodelabComment comment = new LmsCodelabComment();
        comment.setComment(request.message());
        comment.setCodelab(codelab);
        comment.setStudent(student);
    }

    public static LmsSubModuleResponse toResponse(LmsSubModule subModule, long moduleId){
        return new LmsSubModuleResponse(
                subModule.getId(),
                moduleId,
                subModule.getName()
        );
    }


}
