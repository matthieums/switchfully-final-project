package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCreateSubModuleRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.domain.LmsSubModule;
import org.springframework.stereotype.Component;

@Component
public class LmsSubModuleMapper {

    public LmsSubModuleMapper() {
    }

    public static LmsSubModule toEntity(LmsCreateSubModuleRequest request){
        LmsSubModule subModule = new LmsSubModule();
        subModule.setName(request.name());

        return subModule;
    }

    public static LmsSubModuleResponse toResponse(LmsSubModule subModule, long moduleId){
        return new LmsSubModuleResponse(
                subModule.getId(),
                moduleId,
                subModule.getName()
        );
    }

}
