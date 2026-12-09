package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCodelabCommentCreateRequest;
import com.lms.lms.api.dto.LmsCodelabCommentResponse;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsCodelabComment;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.exception.CodelabNotFoundException;
import com.lms.lms.mapper.LmsCodelabCommentMapper;
import com.lms.lms.repository.LmsCodelabCommentRepository;
import com.lms.lms.repository.LmsCodelabRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LmsCodelabCommentServiceTest {

    @Mock
    private LmsCodelabCommentRepository lmsCodelabCommentRepository;

    @Mock
    private LmsCodelabRepository lmsCodelabRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private UserService userService;

    private final LmsCodelabCommentMapper codelabCommentMapper = new LmsCodelabCommentMapper();

    @InjectMocks
    private LmsCodelabCommentService lmsCodelabCommentService;

    // --- CREATE COMMENT TESTS ---

    @Test
    void shouldCreateComment() {
        // Arrange
        Long codelabId = 10L;
        Long studentId = 1L;
        LmsCodelabCommentCreateRequest request = new LmsCodelabCommentCreateRequest("Good exercise!");

        LmsStudent student = mock(LmsStudent.class);
        LmsCodelab codelab = mock(LmsCodelab.class);

        when(userService.currentUserId()).thenReturn(studentId);
        when(studentService.findById(studentId)).thenReturn(student);
        when(lmsCodelabRepository.findById(codelabId)).thenReturn(Optional.of(codelab));
        when(lmsCodelabCommentRepository.save(any(LmsCodelabComment.class)))
                .thenAnswer(invocation -> {
                    LmsCodelabComment comment = invocation.getArgument(0);
                    comment.setId(100L);
                    return comment;
                });

        // Act
        LmsCodelabCommentResponse response = lmsCodelabCommentService.createComment(request, codelabId);

        // Assert
        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.comment()).isEqualTo("Good exercise!");
        assertThat(response.createdAt()).isNotNull();

        verify(lmsCodelabCommentRepository).save(argThat(saved ->
                saved.getComment().equals("Good exercise!")
                        && saved.getStudent() == student
                        && saved.getCodelab() == codelab
        ));
    }

    @Test
    void shouldThrowExceptionWhenCreatingCommentForNonExistingCodelab() {
        // Arrange
        Long codelabId = 99L;
        Long studentId = 1L;
        LmsCodelabCommentCreateRequest request = new LmsCodelabCommentCreateRequest("A comment");
        LmsStudent student = mock(LmsStudent.class);

        when(userService.currentUserId()).thenReturn(studentId);
        when(studentService.findById(studentId)).thenReturn(student);
        when(lmsCodelabRepository.findById(codelabId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> lmsCodelabCommentService.createComment(request, codelabId))
                .isInstanceOf(CodelabNotFoundException.class);

        verify(lmsCodelabCommentRepository, never()).save(any(LmsCodelabComment.class));
    }

    // --- GET COMMENTS TESTS ---

    @Test
    void shouldReturnCommentsForCurrentStudentAndCodelab() {
        // Arrange
        Long codelabId = 10L;
        Long studentId = 1L;

        LmsStudent student = mock(LmsStudent.class);
        LmsCodelab codelab = mock(LmsCodelab.class);

        LmsCodelabComment comment1 = new LmsCodelabComment(student, codelab, "Comment 1");
        comment1.setId(1L);
        LmsCodelabComment comment2 = new LmsCodelabComment(student, codelab, "Comment 2");
        comment2.setId(2L);

        when(lmsCodelabRepository.existsById(codelabId)).thenReturn(true);
        when(userService.currentUserId()).thenReturn(studentId);
        when(lmsCodelabCommentRepository.findByCodelabIdAndStudentIdOrderByCreatedAtAsc(codelabId, studentId))
                .thenReturn(List.of(comment1, comment2));

        // Act
        List<LmsCodelabCommentResponse> responses = lmsCodelabCommentService.getComments(codelabId);

        // Assert
        assertThat(responses).hasSize(2);
        assertThat(responses)
                .extracting(LmsCodelabCommentResponse::comment)
                .containsExactly("Comment 1", "Comment 2");
    }

    @Test
    void shouldThrowExceptionWhenGettingCommentsForNonExistingCodelab() {
        // Arrange
        Long codelabId = 99L;

        when(lmsCodelabRepository.existsById(codelabId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> lmsCodelabCommentService.getComments(codelabId))
                .isInstanceOf(CodelabNotFoundException.class);

        verify(lmsCodelabCommentRepository, never()).findByCodelabIdAndStudentIdOrderByCreatedAtAsc(any(), any());
    }
}

