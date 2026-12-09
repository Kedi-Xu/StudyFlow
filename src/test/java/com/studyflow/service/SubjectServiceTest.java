
package com.studyflow.service;

import com.studyflow.model.Subject;
import com.studyflow.repository.SubjectRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubjectServiceTest {

    private SubjectRepository subjectRepository;
    private SubjectService subjectService;

    @BeforeEach
    void setUp() {
        subjectRepository = mock(SubjectRepository.class);
        subjectService = new SubjectService(subjectRepository);
    }

    // Test 1: Create a valid subject
    @Test
    void createSubject_shouldSaveSubject() throws SQLException {

        Subject subject = new Subject(
                "  Java  ",
                "  #FFFFFF  "
        );

        subjectService.createSubject(subject);

        assertEquals("Java", subject.getName());
        assertEquals("#FFFFFF", subject.getColor());

        verify(subjectRepository).create(subject);
    }

    // Test 2: Reject null subject
    @Test
    void createSubject_shouldRejectNullSubject() {

        assertThrows(
                IllegalArgumentException.class,
                () -> subjectService.createSubject(null)
        );

        verifyNoInteractions(subjectRepository);
    }

    // Test 3: Reject empty subject name
    @Test
    void createSubject_shouldRejectEmptyName() {

        Subject subject = new Subject(
                "   ",
                "#FFFFFF"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> subjectService.createSubject(subject)
        );

        verifyNoInteractions(subjectRepository);
    }

    // Test 4: Reject null subject name
    @Test
    void createSubject_shouldRejectNullName() {

        Subject subject = new Subject(
                null,
                "#FFFFFF"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> subjectService.createSubject(subject)
        );

        verifyNoInteractions(subjectRepository);
    }

    // Test 5: Reject empty subject color
    @Test
    void createSubject_shouldRejectEmptyColor() {

        Subject subject = new Subject(
                "Java",
                "   "
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> subjectService.createSubject(subject)
        );

        verifyNoInteractions(subjectRepository);
    }

    // Test 6: Reject null subject color
    @Test
    void createSubject_shouldRejectNullColor() {

        Subject subject = new Subject(
                "Java",
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> subjectService.createSubject(subject)
        );

        verifyNoInteractions(subjectRepository);
    }

    // Test 7: Get all subjects
    @Test
    void getAllSubjects_shouldReturnAllSubjects() throws SQLException {

        List<Subject> expected = List.of(
                new Subject("Java", "#FFFFFF"),
                new Subject("Python", "#000000")
        );

        when(subjectRepository.findAll())
                .thenReturn(expected);

        List<Subject> result = subjectService.getAllSubjects();

        assertEquals(expected, result);

        verify(subjectRepository).findAll();
    }
}
