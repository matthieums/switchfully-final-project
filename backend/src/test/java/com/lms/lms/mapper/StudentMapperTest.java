package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassMemberResponse;
import com.lms.lms.api.dto.LmsStudentDetails;
import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.domain.LmsUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StudentMapperTest {

    private LmsStudent student(Long id, String first, String last, String display, String email) {
        LmsStudent s = new LmsStudent(new LmsUser("kc-" + id, first, last, display, email));
        s.setId(id);
        return s;
    }

    private LmsClass lmsClass(Long id, String name) {
        LmsClass c = new LmsClass(name, null);
        c.setId(id);
        return c;
    }

    @Nested
    @DisplayName("mapToStudentResponse")
    class MapToStudentResponse {

        @Test
        void mapsUserFieldsAndClassName() {
            LmsStudent s = student(1L, "Ann", "Lee", "Annie", "ann@lms.com");
            s.setLmsClass(lmsClass(5L, "Java 2027"));

            StudentResponse r = StudentMapper.mapToStudentResponse(s);

            assertThat(r.id()).isEqualTo(1L);
            assertThat(r.firstname()).isEqualTo("Ann");
            assertThat(r.lastname()).isEqualTo("Lee");
            assertThat(r.displayName()).isEqualTo("Annie");
            assertThat(r.email()).isEqualTo("ann@lms.com");
            assertThat(r.lmsClassName()).isEqualTo("Java 2027");
        }

        @Test
        void hasNullClassNameWhenStudentHasNoClass() {
            LmsStudent s = student(1L, "Ann", "Lee", "Annie", "ann@lms.com");

            assertThat(StudentMapper.mapToStudentResponse(s).lmsClassName()).isNull();
        }

        @Test
        void mapsAListInOrder() {
            List<LmsStudent> students = List.of(
                    student(1L, "Ann", "Lee", "Annie", "ann@lms.com"),
                    student(2L, "Bob", "Ray", "Bobby", "bob@lms.com"));

            List<StudentResponse> result = StudentMapper.mapToStudentResponse(students);

            assertThat(result).extracting(StudentResponse::id).containsExactly(1L, 2L);
            assertThat(result).extracting(StudentResponse::email)
                    .containsExactly("ann@lms.com", "bob@lms.com");
        }

        @Test
        void mapsAnEmptyListToAnEmptyList() {
            assertThat(StudentMapper.mapToStudentResponse(List.<LmsStudent>of())).isEmpty();
        }
    }

    @Nested
    @DisplayName("toDetails")
    class ToDetails {

        @Test
        void mapsUserFieldsAndTheClassAsAnObject() {
            LmsStudent s = student(1L, "Ann", "Lee", "Annie", "ann@lms.com");
            s.setLmsClass(lmsClass(5L, "Java 2027"));

            LmsStudentDetails d = StudentMapper.toDetails(s);

            assertThat(d.id()).isEqualTo(1L);
            assertThat(d.firstname()).isEqualTo("Ann");
            assertThat(d.lastname()).isEqualTo("Lee");
            assertThat(d.displayName()).isEqualTo("Annie");
            assertThat(d.email()).isEqualTo("ann@lms.com");
            assertThat(d.lmsClass()).isNotNull();
            assertThat(d.lmsClass().getId()).isEqualTo(5L);
            assertThat(d.lmsClass().getName()).isEqualTo("Java 2027");
        }

        @Test
        void hasNullClassWhenStudentHasNoClass() {
            LmsStudent s = student(1L, "Ann", "Lee", "Annie", "ann@lms.com");

            assertThat(StudentMapper.toDetails(s).lmsClass()).isNull();
        }
    }

    @Nested
    @DisplayName("toDisplayNames")
    class ToDisplayNames {

        @Test
        void exposesOnlyIdAndDisplayName() {
            LmsStudent s = student(1L, "Ann", "Lee", "Annie", "ann@lms.com");

            ClassMemberResponse m = StudentMapper.toClassMember(s);

            assertThat(m.id()).isEqualTo(1L);
            assertThat(m.displayName()).isEqualTo("Annie");
        }

        @Test
        void doesNotLeakPrivateFields() {
            // guards against someone adding email or names to the record later
            assertThat(ClassMemberResponse.class.getRecordComponents())
                    .extracting(c -> c.getName())
                    .containsExactly("id", "displayName");
        }

        @Test
        void mapsAListInOrder() {
            List<ClassMemberResponse> result = StudentMapper.toClassMember(List.of(
                    student(1L, "Ann", "Lee", "Annie", "ann@lms.com"),
                    student(2L, "Bob", "Ray", "Bobby", "bob@lms.com")));

            assertThat(result).extracting(ClassMemberResponse::displayName)
                    .containsExactly("Annie", "Bobby");
        }

        @Test
        void mapsAnEmptyListToAnEmptyList() {
            assertThat(StudentMapper.toClassMember(List.<LmsStudent>of())).isEmpty();
        }
    }
}