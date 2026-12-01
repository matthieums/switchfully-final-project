package com.lms.lms.domain;

import java.util.List;


public class LmsModule {
    String name;
    List<LmsSubmodule> submoduleList;

    public String getName() {
        return name;
    }

    public List<LmsSubmodule> getSubmoduleList() {
        return submoduleList;
    }
}
