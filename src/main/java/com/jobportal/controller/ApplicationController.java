package com.jobportal.controller;

import com.jobportal.dto.ApplicationRequest;
import com.jobportal.dto.ApplicationResponse;
import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.UserService;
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
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserService userService;

    @PostMapping("/apply")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApplicationResponse> applyToJob(@Valid @RequestBody ApplicationRequest request,
                                                          Authentication authentication) {
        User loggedInUser = userService.getByEmail(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.applyToJob(loggedInUser.getId(), request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsByUser(@PathVariable Long userId,
                                                                            Authentication authentication) {
        User loggedInUser = userService.getByEmail(authentication.getName());
        if (loggedInUser.getRole() == Role.STUDENT && !loggedInUser.getId().equals(userId)) {
            throw new BadRequestException("Students can only view their own applications");
        }
        return ResponseEntity.ok(applicationService.getApplicationsByUserId(userId));
    }
}
