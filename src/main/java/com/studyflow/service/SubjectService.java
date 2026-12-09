
package com.studyflow.service;

import com.studyflow.model.Subject;
import com.studyflow.repository.SubjectRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class SubjectService {

    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository =
                Objects.requireNonNull(subjectRepository);
    }

    // Create a new subject
    public void createSubject(Subject subject)
            throws SQLException {

        if (subject == null) {
            throw new IllegalArgumentException(
                    "Subject cannot be null."
            );
        }

        if (subject.getName() == null
                || subject.getName().isBlank()) {

            throw new IllegalArgumentException(
                    "Subject name cannot be empty."
            );
        }

        if (subject.getColor() == null
                || subject.getColor().isBlank()) {

            throw new IllegalArgumentException(
                    "Subject color cannot be empty."
            );
        }

        subject.setName(subject.getName().trim());
        subject.setColor(subject.getColor().trim());

        subjectRepository.create(subject);
    }

    // Get all subjects
    public List<Subject> getAllSubjects()
            throws SQLException {

        return subjectRepository.findAll();
    }
}
