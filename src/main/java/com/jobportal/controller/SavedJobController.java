package com.jobportal.controller;

import com.jobportal.dto.ApiResponse;
import com.jobportal.dto.SavedJobResponse;
import com.jobportal.exception.BadRequestException;
import com.jobportal.service.SavedJobService;
import com.jobportal.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.entity.User;

@RestController
@RequestMapping("/api/saved-jobs")
@RequiredArgsConstructor
@Tag(name = "Saved Job APIs", description = "Bookmark APIs for students")
public class SavedJobController {

    private final SavedJobService savedJobService;
    private final UserService userService;

    @PostMapping("/{jobId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Save job", description = "Student bookmarks a job")
    public ResponseEntity<ApiResponse<SavedJobResponse>> saveJob(@PathVariable Long jobId,
                                                                    Authentication authentication) {
        User student = userService.getByEmail(authentication.getName());
        SavedJobResponse response = savedJobService.saveJob(student.getId(), jobId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Job saved successfully", response));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get saved jobs", description = "Get all saved jobs for the logged-in student")
    public ResponseEntity<ApiResponse<List<SavedJobResponse>>> getSavedJobs(@PathVariable Long userId,
                                                                               Authentication authentication) {
        User student = userService.getByEmail(authentication.getName());
        if (!student.getId().equals(userId)) {
            throw new BadRequestException("Students can only view their own saved jobs");
        }
        return ResponseEntity.ok(
                ApiResponse.success("Saved jobs fetched successfully", savedJobService.getSavedJobs(userId))
        );
    }

    @DeleteMapping("/{jobId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Delete saved job", description = "Remove bookmarked job by job id")
    public ResponseEntity<ApiResponse<Void>> deleteSavedJob(@PathVariable Long jobId,
                                                              Authentication authentication) {
        User student = userService.getByEmail(authentication.getName());
        savedJobService.deleteSavedJob(student.getId(), jobId);
        return ResponseEntity.ok(ApiResponse.success("Saved job deleted successfully", null));
    }
}

