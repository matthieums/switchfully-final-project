package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassMemberResponse;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.api.dto.LmsCoachDetails;
import com.lms.lms.api.dto.LmsCoachResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class LmsCoachMapperTest {

    private LmsCoach coach(Long id, String first, String last, String display, String email) {
        LmsUser user = new LmsUser("kc-c" + id, first, last, display, email);
        user.setId(id);
        LmsCoach c = new LmsCoach.CoachBuilder().withUser(user).build();
        c.setId(id);
        return c;
    }

    private LmsCoach coach(Long id) {
        return coach(id, "Co", "Ach", "Coach " + id, "c" + id + "@lms.com");
    }

    private LmsClass lmsClass(Long id, String name) {
        LmsClass c = new LmsClass(name, null);
        c.setId(id);
        return c;
    }

    @Nested
    @DisplayName("toDto")
    class ToDto {

        @Test
        void mapsTheId() {
            assertThat(LmsCoachMapper.toDto(coach(10L)).id()).isEqualTo(10L);
        }

        @Test
        void mapsAListInOrder() {
            List<LmsCoachResponse> result =
                    LmsCoachMapper.toDto(List.of(coach(10L), coach(11L)));

            assertThat(result).extracting(LmsCoachResponse::id).containsExactly(10L, 11L);
        }

        @Test
        void mapsAnEmptyListToAnEmptyList() {
            assertThat(LmsCoachMapper.toDto(List.<LmsCoach>of())).isEmpty();
        }
    }

    @Nested
    @DisplayName("toDetails")
    class ToDetails {

        @Test
        void mapsUserFields() {
            LmsCoach c = coach(10L, "Carl", "Coach", "Coach Carl", "carl@lms.com");

            LmsCoachDetails d = LmsCoachMapper.toDetails(c);

            assertThat(d.id()).isEqualTo(10L);
            assertThat(d.firstname()).isEqualTo("Carl");
            assertThat(d.lastname()).isEqualTo("Coach");
            assertThat(d.displayName()).isEqualTo("Coach Carl");
            assertThat(d.email()).isEqualTo("carl@lms.com");
        }

        @Test
        void mapsTheClassesTheCoachTeaches() {
            LmsCoach c = coach(10L);
            c.getLmsClasses().add(lmsClass(5L, "Java"));

            LmsCoachDetails d = LmsCoachMapper.toDetails(c);

            assertThat(d.lmsClasses())
                    .extracting(ClassResponse::getId, ClassResponse::getName)
                    .containsExactly(tuple(5L, "Java"));
        }

        @Test
        void returnsAnEmptyListWhenTheCoachHasNoClasses() {
            assertThat(LmsCoachMapper.toDetails(coach(10L)).lmsClasses())
                    .isNotNull()
                    .isEmpty();
        }
    }

    @Nested
    @DisplayName("toClassMember")
    class ToClassMember {

        @Test
        void exposesOnlyIdAndDisplayName() {
            ClassMemberResponse m =
                    LmsCoachMapper.toClassMember(coach(10L, "Carl", "Coach", "Coach Carl", "carl@lms.com"));

            assertThat(m.id()).isEqualTo(10L);
            assertThat(m.displayName()).isEqualTo("Coach Carl");
        }

        @Test
        void mapsAListInOrder() {
            List<ClassMemberResponse> result = LmsCoachMapper.toClassMember(List.of(
                    coach(10L, "A", "A", "Carl", "a@lms.com"),
                    coach(11L, "B", "B", "Dana", "b@lms.com")));

            assertThat(result)
                    .extracting(ClassMemberResponse::id, ClassMemberResponse::displayName)
                    .containsExactly(tuple(10L, "Carl"), tuple(11L, "Dana"));
        }

        @Test
        void mapsAnEmptyListToAnEmptyList() {
            assertThat(LmsCoachMapper.toClassMember(List.<LmsCoach>of())).isEmpty();
        }
    }
}