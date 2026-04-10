package com.jobportal.service;

import com.jobportal.dto.SavedJobResponse;
import com.jobportal.entity.Job;
import com.jobportal.entity.SavedJob;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.SavedJobRepository;
import com.jobportal.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SavedJobService {

    private final SavedJobRepository savedJobRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    public SavedJobResponse saveJob(Long userId, Long jobId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        if (savedJobRepository.existsByUserIdAndJobId(userId, jobId)) {
            throw new BadRequestException("Job already saved");
        }

        SavedJob saved = savedJobRepository.save(
                SavedJob.builder()
                        .user(user)
                        .job(job)
                        .build()
        );

        return toResponse(saved);
    }

    public List<SavedJobResponse> getSavedJobs(Long userId) {
        return savedJobRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public void deleteSavedJob(Long userId, Long jobId) {
        SavedJob saved = savedJobRepository.findByUserIdAndJobId(userId, jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved job not found for userId=" + userId + " and jobId=" + jobId));
        savedJobRepository.delete(saved);
    }

    private SavedJobResponse toResponse(SavedJob saved) {
        Job job = saved.getJob();
        return SavedJobResponse.builder()
                .id(saved.getId())
                .jobId(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .location(job.getLocation())
                .salary(job.getSalary())
                .companyId(job.getCompany().getId())
                .companyName(job.getCompany().getName())
                .savedAt(saved.getSavedAt())
                .build();
    }
}

