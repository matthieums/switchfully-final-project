package com.lms.lms.api.dto;

import com.lms.lms.domain.LmsSubmodule;

import java.util.List;

public class LmsModuleResponse{
    private Long id;
    private String name;
    private List<LmsSubmoduleResponse> submodules;

    public LmsModuleResponse(){}

    public LmsModuleResponse withId(Long id){
        this.id = id;
        return this;
    }

    public LmsModuleResponse withName(String name){
        this.name = name;
        return this;
    }

    public LmsModuleResponse withSubmoduleResponseList(List<LmsSubmoduleResponse> submodules){
        this.submodules = submodules;
        return this;
    }
}
