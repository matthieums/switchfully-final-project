package com.lms.lms.api.dto;

import java.util.List;

public class LmsModuleResponse {
    private Long id;
    private String name;
    private List<LmsSubModuleResponse> submodules;

    public LmsModuleResponse(){}

    public LmsModuleResponse withId(Long id){
        this.id = id;
        return this;
    }

    public LmsModuleResponse withName(String name){
        this.name = name;
        return this;
    }

    public LmsModuleResponse withSubmoduleResponseList(List<LmsSubModuleResponse> submodules){
        this.submodules = submodules;
        return this;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<LmsSubModuleResponse> getSubmodules() {
        return submodules;
    }
}
