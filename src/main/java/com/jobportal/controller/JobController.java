package com.jobportal.controller;

import com.jobportal.dto.ApiResponse;
import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
import com.jobportal.dto.PageData;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.service.RecommendationService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Validated
@Tag(name = "Job APIs", description = "Job management, search, pagination and recommendations")
public class JobController {

    private final JobService jobService;
    private final RecommendationService recommendationService;
    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Create job", description = "Recruiter creates a new job")
    public ResponseEntity<ApiResponse<JobResponse>> createJob(@Valid @RequestBody JobRequest request,
                                                                Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Job created successfully", jobService.createJob(request, authentication.getName())));
    }

    @GetMapping
    @Operation(summary = "Get jobs with pagination", description = "Fetch paginated jobs with sorting. Example: /api/jobs?page=0&size=5&sort=salary,desc")
    public ResponseEntity<ApiResponse<PageData<JobResponse>>> getAllJobs(Pageable pageable) {
        var page = jobService.getJobs(pageable);
        String sort = pageable.getSort().isUnsorted() ? "" : pageable.getSort().toString();

        PageData<JobResponse> data = PageData.<JobResponse>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .sort(sort)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Jobs fetched successfully", data));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job by id", description = "Fetch a single job by id")
    public ResponseEntity<ApiResponse<JobResponse>> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Job fetched successfully", jobService.getJobById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Update job", description = "Recruiter updates an existing job")
    public ResponseEntity<ApiResponse<JobResponse>> updateJob(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Job updated successfully", jobService.updateJob(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Delete job", description = "Recruiter deletes a job")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.ok(ApiResponse.success("Job deleted successfully", null));
    }

    @GetMapping("/search")
    @Operation(summary = "Search jobs", description = "Search jobs by title/location keyword")
    public ResponseEntity<ApiResponse<List<JobResponse>>> searchJobs(@RequestParam String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure("keyword query parameter cannot be empty", null));
        }
        return ResponseEntity.ok(ApiResponse.success("Jobs fetched successfully", jobService.searchJobs(keyword.trim())));
    }

    @GetMapping("/recommendations/{userId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get job recommendations", description = "Get personalized recommendations based on applied jobs and location similarity")
    public ResponseEntity<ApiResponse<List<JobResponse>>> getJobRecommendations(@PathVariable Long userId,
                                                                                  Authentication authentication) {
        User student = userService.getByEmail(authentication.getName());
        if (!student.getId().equals(userId)) {
            throw new BadRequestException("Students can only view their own job recommendations");
        }
        return ResponseEntity.ok(
                ApiResponse.success("Job recommendations fetched successfully",
                        recommendationService.recommendJobsForUser(userId))
        );
    }
}
