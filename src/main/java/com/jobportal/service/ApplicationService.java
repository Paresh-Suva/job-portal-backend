package com.jobportal.service;

import com.jobportal.dto.ApplicationRequest;
import com.jobportal.dto.ApplicationResponse;
import com.jobportal.entity.Application;
import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    public ApplicationResponse applyToJob(Long userId, ApplicationRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + request.getJobId()));

        if (applicationRepository.existsByUserIdAndJobId(userId, request.getJobId())) {
            throw new BadRequestException("You already applied to this job");
        }

        Application savedApplication = applicationRepository.save(
                Application.builder()
                        .user(user)
                        .job(job)
                        .resumeUrl(request.getResumeUrl())
                        .status(ApplicationStatus.APPLIED)
                        .build()
        );
        log.info("Application submitted: userId={}, jobId={}", userId, request.getJobId());
        return toResponse(savedApplication);
    }

    public List<ApplicationResponse> getApplicationsByUserId(Long userId) {
        return applicationRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    private ApplicationResponse toResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .userId(application.getUser().getId())
                .userName(application.getUser().getName())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .resumeUrl(application.getResumeUrl())
                .status(application.getStatus())
                .build();
    }
}
