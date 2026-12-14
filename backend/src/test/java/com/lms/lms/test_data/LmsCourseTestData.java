package com.lms.lms.test_data;
import com.lms.lms.domain.*;

import java.util.List;

public final class LmsCourseTestData {

    private LmsCourseTestData() {}

    public static LmsCourse course(Long id, String name, LmsModule... modules) {
        LmsCourse course = new LmsCourse(name);
        course.setId(id);
        for (LmsModule m : modules) course.addModule(m);
        return course;
    }

    public static LmsModule module(Long id, String name, LmsSubModule... subModules) {
        LmsModule module = new LmsModule(name);
        module.setId(id);
        for (LmsSubModule s : subModules) module.add(s);
        return module;
    }

    public static LmsSubModule subModule(Long id, String name, LmsCodelab... codelabs) {
        LmsSubModule subModule = new LmsSubModule();
        subModule.setId(id);
        subModule.setName(name);
        subModule.getCodelabs().addAll(List.of(codelabs));
        return subModule;
    }

    public static LmsCodelab codelab(Long id, String name) {
        LmsCodelab codelab = new LmsCodelab(name, null);
        codelab.setId(id);
        return codelab;
    }

    public static LmsCourse javaCourse() {
        return course(5L, "Java",
                module(1L, "Java basics",
                        subModule(10L, "Variables",
                                codelab(100L, "Hello World"))));
    }
}