package com.genc.lmsps.service;

import com.genc.lmsps.entity.AssignmentSubmission;
import com.genc.lmsps.entity.CourseMaterial;
import com.genc.lmsps.repository.AssignmentSubmissionRepository;
import com.genc.lmsps.repository.CourseMaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * ContentService manages course materials and assignment submissions.
 * Plagiarism score is simulated with a random value (0-30%).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ContentService {

    private final CourseMaterialRepository        materialRepository;
    private final AssignmentSubmissionRepository  submissionRepository;
    private final Random random = new Random();

    // --- Course Materials ---

    public CourseMaterial uploadContent(CourseMaterial material)         { return materialRepository.save(material); }
    public List<CourseMaterial> getCourseMaterials(String courseCode)    { return materialRepository.findByCourseCode(courseCode); }
    public List<CourseMaterial> getAllMaterials()                         { return materialRepository.findAll(); }
    public Optional<CourseMaterial> getMaterialById(Long id)             { return materialRepository.findById(id); }
    public void deleteMaterial(Long id)                                   { materialRepository.deleteById(id); }

    // --- Assignment Submissions ---

    public AssignmentSubmission submitAssignment(AssignmentSubmission submission) {
        // Simulate plagiarism check on submission
        submission.setPlagiarismScore((double) random.nextInt(31));
        submission.setSubmissionStatus(AssignmentSubmission.SubmissionStatus.SUBMITTED);
        return submissionRepository.save(submission);
    }

    public AssignmentSubmission evaluateSubmission(Long id, String feedback, Double marks, Double plagiarism) {
        AssignmentSubmission s = submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found: " + id));

        double plagiarismScore = (plagiarism != null) ? plagiarism
                : (s.getPlagiarismScore() != null) ? s.getPlagiarismScore()
                : random.nextInt(31);

        s.setPlagiarismScore(plagiarismScore);
        s.setFeedback(feedback);
        s.setMarks(marks);

        // Require resubmit if plagiarism too high or marks too low
        boolean needsResubmit = plagiarismScore > 30 || (marks != null && marks < 30);
        s.setSubmissionStatus(needsResubmit
                ? AssignmentSubmission.SubmissionStatus.RESUBMIT
                : AssignmentSubmission.SubmissionStatus.EVALUATED);

        return submissionRepository.save(s);
    }

    public List<AssignmentSubmission> getSubmissionsByStudent(Long studentId) { return submissionRepository.findByStudentId(studentId); }
    public List<AssignmentSubmission> getSubmissionsByCourse(String code)     { return submissionRepository.findByCourseCode(code); }
    public List<AssignmentSubmission> getAllSubmissions()                      { return submissionRepository.findAll(); }
    public Optional<AssignmentSubmission> getSubmissionById(Long id)          { return submissionRepository.findById(id); }
    public void deleteSubmission(Long id)                                      { submissionRepository.deleteById(id); }
}

