package com.genc.lmsps.controller;

import com.genc.lmsps.entity.AssignmentSubmission;
import com.genc.lmsps.entity.CourseMaterial;
import com.genc.lmsps.service.ContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * ContentController — course materials and assignment submissions.
 * Base URL: /api/content
 */
@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ContentController {

    private final ContentService contentService;

    // === COURSE MATERIALS ===

    @PostMapping("/materials")
    public ResponseEntity<?> uploadContent(@RequestBody CourseMaterial material) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contentService.uploadContent(material));
    }

    @GetMapping("/materials")
    public ResponseEntity<List<CourseMaterial>> getAllMaterials() {
        return ResponseEntity.ok(contentService.getAllMaterials());
    }

    @GetMapping("/materials/{id}")
    public ResponseEntity<?> getMaterialById(@PathVariable Long id) {
        return contentService.getMaterialById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/materials/course/{courseCode}")
    public ResponseEntity<List<CourseMaterial>> getCourseMaterials(@PathVariable String courseCode) {
        return ResponseEntity.ok(contentService.getCourseMaterials(courseCode));
    }

    @GetMapping("/materials/{id}/download")
    public ResponseEntity<byte[]> downloadMaterial(@PathVariable Long id) {
        return contentService.getMaterialById(id)
                .filter(m -> m.getFileData() != null && !m.getFileData().isEmpty())
                .map(m -> {
                    byte[] data = Base64.getDecoder().decode(m.getFileData());
                    String name = m.getFileName() != null ? m.getFileName() : m.getTitle() + ".bin";
                    String type = m.getFileType() != null ? m.getFileType() : "application/octet-stream";
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"")
                            .contentType(MediaType.parseMediaType(type))
                            .body(data);
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("/materials/{id}")
    public ResponseEntity<?> deleteMaterial(@PathVariable Long id) {
        contentService.deleteMaterial(id);
        return ResponseEntity.ok(Map.of("message", "Material deleted successfully"));
    }

    // === ASSIGNMENT SUBMISSIONS ===

    @PostMapping("/submissions")
    public ResponseEntity<?> submitAssignment(@RequestBody AssignmentSubmission submission) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contentService.submitAssignment(submission));
    }

    @GetMapping("/submissions")
    public ResponseEntity<List<AssignmentSubmission>> getAllSubmissions() {
        return ResponseEntity.ok(contentService.getAllSubmissions());
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<?> getSubmissionById(@PathVariable Long id) {
        return contentService.getSubmissionById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/submissions/student/{studentId}")
    public ResponseEntity<List<AssignmentSubmission>> getSubmissionsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(contentService.getSubmissionsByStudent(studentId));
    }

    @GetMapping("/submissions/course/{courseCode}")
    public ResponseEntity<List<AssignmentSubmission>> getSubmissionsByCourse(@PathVariable String courseCode) {
        return ResponseEntity.ok(contentService.getSubmissionsByCourse(courseCode));
    }

    @GetMapping("/submissions/{id}/download")
    public ResponseEntity<byte[]> downloadSubmission(@PathVariable Long id) {
        return contentService.getSubmissionById(id)
                .filter(s -> s.getFileData() != null && !s.getFileData().isEmpty())
                .map(s -> {
                    byte[] data = Base64.getDecoder().decode(s.getFileData());
                    String name = s.getFileName() != null ? s.getFileName() : s.getAssignmentTitle() + ".bin";
                    String type = s.getFileType() != null ? s.getFileType() : "application/octet-stream";
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"")
                            .contentType(MediaType.parseMediaType(type))
                            .body(data);
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PutMapping("/submissions/{id}/evaluate")
    public ResponseEntity<?> evaluateSubmission(@PathVariable Long id,
            @RequestParam String feedback,
            @RequestParam Double marks,
            @RequestParam(required = false) Double plagiarism) {
        try {
            return ResponseEntity.ok(contentService.evaluateSubmission(id, feedback, marks, plagiarism));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/submissions/{id}")
    public ResponseEntity<?> deleteSubmission(@PathVariable Long id) {
        contentService.deleteSubmission(id);
        return ResponseEntity.ok(Map.of("message", "Submission deleted successfully"));
    }
}

