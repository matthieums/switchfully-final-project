package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.api.dto.LmsSubmoduleResponse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubmodule;
import org.springframework.stereotype.Component;

@Component
public class LmsSubmoduleMapper {

    public LmsSubmoduleResponse toResponse(LmsSubmodule entity){
        return new LmsSubmoduleResponse(

        )
    }

}
