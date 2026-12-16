package com.lms.lms.service;

import com.lms.lms.api.dto.ListOverviewLmsSubModulesResponse;
import com.lms.lms.api.dto.LmsSubModuleIncludeCodelabsResponse;
import com.lms.lms.api.dto.OverviewLmsSubModuleResponse;
import com.lms.lms.api.dto.UpdateLmsSubModuleRequest;
import com.lms.lms.api.dto.UpdatedLmsSubModuleResponse;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.exception.ModuleNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.mapper.LmsCodelabMapper;
import com.lms.lms.repository.LmsCodelabRepository;
import com.lms.lms.repository.LmsModuleRepository;
import com.lms.lms.repository.LmsSubModuleRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LmsSubModuleServiceTest {

    @Mock
    private LmsSubModuleRepository lmsSubModuleRepository;

    @Mock
    private LmsModuleRepository lmsModuleRepository;

    @Mock
    private StudentAccessService studentAccessService;

    @Mock
    private LmsCodelabRepository lmsCodelabRepository;

    @InjectMocks
    private LmsSubModuleService lmsSubModuleService;

    // ---------- helpers ----------

    private static LmsSubModule subModule(long id, String name) {
        LmsSubModule subModule = new LmsSubModule(name);
        subModule.setId(id);
        return subModule;
    }

    private static LmsCodelab codelab(long id, String name) {
        // LmsCodelab.equals() relies on the id, so it must be set
        LmsCodelab codelab = new LmsCodelab(name, "Description of " + name);
        codelab.setId(id);
        return codelab;
    }

    // ---------- save ----------

    @Nested
    class Save {

        @Test
        void savesSubModuleUsingRepository() {
            LmsSubModule subModule = new LmsSubModule("Inheritance");

            lmsSubModuleService.save(subModule);

            verify(lmsSubModuleRepository).save(subModule);
        }

        @Test
        void whenRepositoryFails_propagatesException() {
            LmsSubModule subModule = new LmsSubModule("Inheritance");
            RuntimeException failure = new RuntimeException("Save failed");
            when(lmsSubModuleRepository.save(subModule)).thenThrow(failure);

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> lmsSubModuleService.save(subModule));

            assertSame(failure, exception);
        }
    }

    // ---------- updateSubModule ----------

    @Nested
    class UpdateSubModule {

        @Test
        void renamesSubModuleAndReturnsOldAndNewName() {
            LmsSubModule subModule = subModule(1L, "Inheritance");
            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule));

            UpdatedLmsSubModuleResponse response = lmsSubModuleService.updateSubModule(
                    1L, new UpdateLmsSubModuleRequest("Polymorphism"));

            assertEquals("Polymorphism", subModule.getName());
            assertEquals(new UpdatedLmsSubModuleResponse("Inheritance", "Polymorphism"), response);
        }

        @Test
        void doesNotCallSaveExplicitly_reliesOnDirtyChecking() {
            LmsSubModule subModule = subModule(1L, "Inheritance");
            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule));

            lmsSubModuleService.updateSubModule(1L, new UpdateLmsSubModuleRequest("Polymorphism"));

            verify(lmsSubModuleRepository, never()).save(any());
        }

        @Test
        void whenSubModuleNotFound_throwsModuleNotFoundException() {
            when(lmsSubModuleRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ModuleNotFoundException.class,
                    () -> lmsSubModuleService.updateSubModule(99L, new UpdateLmsSubModuleRequest("Polymorphism")));
        }
    }

    // ---------- getOverviewLmsSubModules ----------

    @Nested
    class GetOverviewLmsSubModules {

        @Test
        void whenStudentHasAccess_returnsSubModulesOfModule() {
            LmsModule module = new LmsModule("Java basics");
            module.setId(10L);
            module.add(subModule(1L, "Inheritance"));
            module.add(subModule(2L, "Polymorphism"));

            when(studentAccessService.hasModuleAccess(10L)).thenReturn(true);
            when(lmsModuleRepository.findById(10L)).thenReturn(Optional.of(module));

            ListOverviewLmsSubModulesResponse response = lmsSubModuleService.getOverviewLmsSubModules(10L);

            // the module holds a HashSet, so order is not guaranteed: compare as sets
            assertEquals(
                    Set.of(new OverviewLmsSubModuleResponse(1L, "Inheritance"),
                            new OverviewLmsSubModuleResponse(2L, "Polymorphism")),
                    new HashSet<>(response.subModules()));
            assertEquals(2, response.subModules().size());
        }

        @Test
        void whenModuleHasNoSubModules_returnsEmptyList() {
            LmsModule module = new LmsModule("Empty module");
            module.setId(10L);

            when(studentAccessService.hasModuleAccess(10L)).thenReturn(true);
            when(lmsModuleRepository.findById(10L)).thenReturn(Optional.of(module));

            ListOverviewLmsSubModulesResponse response = lmsSubModuleService.getOverviewLmsSubModules(10L);

            assertTrue(response.subModules().isEmpty());
        }

        @Test
        void whenStudentHasNoAccess_throwsAccessDeniedAndNeverQueriesModule() {
            when(studentAccessService.hasModuleAccess(10L)).thenReturn(false);

            assertThrows(AccessDeniedException.class,
                    () -> lmsSubModuleService.getOverviewLmsSubModules(10L));

            verifyNoInteractions(lmsModuleRepository);
        }

        @Test
        void whenModuleNotFound_throwsModuleNotFoundException() {
            when(studentAccessService.hasModuleAccess(10L)).thenReturn(true);
            when(lmsModuleRepository.findById(10L)).thenReturn(Optional.empty());

            assertThrows(ModuleNotFoundException.class,
                    () -> lmsSubModuleService.getOverviewLmsSubModules(10L));
        }
    }

    // ---------- getLmsSubModulesIncludeCodelabs ----------

    @Nested
    class GetLmsSubModulesIncludeCodelabs {

        @Test
        void returnsSubModuleWithItsCodelabs() {
            LmsSubModule subModule = subModule(1L, "Inheritance");
            LmsCodelab codelab = codelab(100L, "Extending classes");
            subModule.addCodelab(codelab);
            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule));

            LmsSubModuleIncludeCodelabsResponse response =
                    lmsSubModuleService.getLmsSubModulesIncludeCodelabs(1L);

            assertEquals(1L, response.subModuleId());
            assertEquals("Inheritance", response.name());
            assertEquals(List.of(LmsCodelabMapper.toResponse(codelab)), response.codelabs());
        }

        @Test
        void whenSubModuleHasNoCodelabs_returnsEmptyCodelabList() {
            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule(1L, "Inheritance")));

            LmsSubModuleIncludeCodelabsResponse response =
                    lmsSubModuleService.getLmsSubModulesIncludeCodelabs(1L);

            assertTrue(response.codelabs().isEmpty());
        }

        @Test
        void whenSubModuleNotFound_throwsNotFoundException() {
            when(lmsSubModuleRepository.findById(99L)).thenReturn(Optional.empty());

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> lmsSubModuleService.getLmsSubModulesIncludeCodelabs(99L));

            assertEquals("SubModule not found.", exception.getMessage());
        }
    }

    // ---------- getAllLmsSubModules ----------

    @Nested
    class GetAllLmsSubModules {

        @Test
        void returnsAllSubModulesInRepositoryOrder() {
            when(lmsSubModuleRepository.findAll()).thenReturn(List.of(
                    subModule(1L, "Inheritance"),
                    subModule(2L, "Polymorphism")));

            ListOverviewLmsSubModulesResponse response = lmsSubModuleService.getAllLmsSubModules();

            assertEquals(List.of(
                            new OverviewLmsSubModuleResponse(1L, "Inheritance"),
                            new OverviewLmsSubModuleResponse(2L, "Polymorphism")),
                    response.subModules());
        }

        @Test
        void whenNoSubModules_returnsEmptyList() {
            when(lmsSubModuleRepository.findAll()).thenReturn(List.of());

            ListOverviewLmsSubModulesResponse response = lmsSubModuleService.getAllLmsSubModules();

            assertTrue(response.subModules().isEmpty());
        }
    }

    // ---------- removeSubModule (removes a codelab from a sub-module) ----------

    @Nested
    class RemoveSubModule {

        @Test
        void removesCodelabFromSubModule() {
            LmsSubModule subModule = subModule(1L, "Inheritance");
            LmsCodelab toRemove = codelab(100L, "Extending classes");
            LmsCodelab toKeep = codelab(101L, "Abstract classes");
            subModule.addCodelab(toRemove);
            subModule.addCodelab(toKeep);

            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule));
            when(lmsCodelabRepository.findById(100L)).thenReturn(Optional.of(toRemove));

            lmsSubModuleService.removeSubModule(1L, 100L);

            assertEquals(Set.of(toKeep), subModule.getCodelabs());
        }

        @Test
        void whenCodelabNotLinked_leavesSubModuleUnchanged() {
            LmsSubModule subModule = subModule(1L, "Inheritance");
            LmsCodelab linked = codelab(100L, "Extending classes");
            subModule.addCodelab(linked);

            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule));
            when(lmsCodelabRepository.findById(200L)).thenReturn(Optional.of(codelab(200L, "Unrelated")));

            lmsSubModuleService.removeSubModule(1L, 200L);

            assertEquals(Set.of(linked), subModule.getCodelabs());
        }

        @Test
        void whenSubModuleNotFound_throwsNotFoundAndNeverLooksUpCodelab() {
            when(lmsSubModuleRepository.findById(99L)).thenReturn(Optional.empty());

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> lmsSubModuleService.removeSubModule(99L, 100L));

            assertEquals("SubModule not found.", exception.getMessage());
            verifyNoInteractions(lmsCodelabRepository);
        }

        @Test
        void whenCodelabNotFound_throwsNotFoundException() {
            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule(1L, "Inheritance")));
            when(lmsCodelabRepository.findById(999L)).thenReturn(Optional.empty());

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> lmsSubModuleService.removeSubModule(1L, 999L));

            assertEquals("Codelab not found.", exception.getMessage());
        }
    }

    // ---------- addCodelab ----------

    @Nested
    class AddCodelab {

        @Test
        void addsCodelabToSubModule() {
            LmsSubModule subModule = subModule(1L, "Inheritance");
            LmsCodelab codelab = codelab(100L, "Extending classes");

            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule));
            when(lmsCodelabRepository.findById(100L)).thenReturn(Optional.of(codelab));

            lmsSubModuleService.addCodelab(1L, 100L);

            assertEquals(Set.of(codelab), subModule.getCodelabs());
        }

        @Test
        void addingSameCodelabTwice_doesNotDuplicate() {
            LmsSubModule subModule = subModule(1L, "Inheritance");
            LmsCodelab codelab = codelab(100L, "Extending classes");
            subModule.addCodelab(codelab);

            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule));
            when(lmsCodelabRepository.findById(100L)).thenReturn(Optional.of(codelab(100L, "Extending classes")));

            lmsSubModuleService.addCodelab(1L, 100L);

            assertEquals(1, subModule.getCodelabs().size());
        }

        @Test
        void whenSubModuleNotFound_throwsNotFoundAndNeverLooksUpCodelab() {
            when(lmsSubModuleRepository.findById(99L)).thenReturn(Optional.empty());

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> lmsSubModuleService.addCodelab(99L, 100L));

            assertEquals("Sub-Module not found.", exception.getMessage());
            verifyNoInteractions(lmsCodelabRepository);
        }

        @Test
        void whenCodelabNotFound_throwsNotFoundAndLeavesSubModuleUnchanged() {
            LmsSubModule subModule = subModule(1L, "Inheritance");
            when(lmsSubModuleRepository.findById(1L)).thenReturn(Optional.of(subModule));
            when(lmsCodelabRepository.findById(999L)).thenReturn(Optional.empty());

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> lmsSubModuleService.addCodelab(1L, 999L));

            assertEquals("Codelab not found.", exception.getMessage());
            assertTrue(subModule.getCodelabs().isEmpty());
        }
    }
}