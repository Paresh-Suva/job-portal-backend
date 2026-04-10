package com.jobportal.controller;

import com.jobportal.dto.ApiResponse;
import com.jobportal.dto.ApplicationRequest;
import com.jobportal.dto.ApplicationResponse;
import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Application APIs", description = "Job application APIs for students")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserService userService;

    @PostMapping("/apply")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Apply to job", description = "Student applies to a job")
    public ResponseEntity<ApiResponse<ApplicationResponse>> applyToJob(@Valid @RequestBody ApplicationRequest request,
                                                                        Authentication authentication) {
        User loggedInUser = userService.getByEmail(authentication.getName());
        ApplicationResponse response = applicationService.applyToJob(loggedInUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Application submitted successfully", response));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get user applications", description = "Fetch applications for a student user")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> getApplicationsByUser(@PathVariable Long userId,
                                                                                            Authentication authentication) {
        User loggedInUser = userService.getByEmail(authentication.getName());
        if (loggedInUser.getRole() == Role.STUDENT && !loggedInUser.getId().equals(userId)) {
            throw new BadRequestException("Students can only view their own applications");
        }
        return ResponseEntity.ok(ApiResponse.success("Applications fetched successfully", applicationService.getApplicationsByUserId(userId)));
    }
}
