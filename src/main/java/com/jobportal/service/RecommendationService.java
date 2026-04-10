package com.jobportal.service;

import com.jobportal.dto.JobResponse;
import com.jobportal.entity.Application;
import com.jobportal.entity.Job;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public List<JobResponse> recommendJobsForUser(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        List<Application> applications = applicationRepository.findByUserId(userId);

        // If the user has no application history yet, return latest jobs (simple but useful).
        if (applications.isEmpty()) {
            return jobRepository.findAll().stream()
                    .limit(10)
                    .map(this::toResponse)
                    .toList();
        }

        Set<Long> appliedJobIds = new HashSet<>();
        Set<String> appliedLocations = new HashSet<>();
        Set<String> keywords = new HashSet<>();

        for (Application app : applications) {
            Job appliedJob = app.getJob();
            appliedJobIds.add(appliedJob.getId());
            appliedLocations.add(appliedJob.getLocation().toLowerCase(Locale.ROOT).trim());

            String title = appliedJob.getTitle() == null ? "" : appliedJob.getTitle().toLowerCase(Locale.ROOT);
            for (String token : title.split("\\s+")) {
                if (token.length() >= 3) {
                    keywords.add(token);
                }
            }
        }

        List<Job> candidates = jobRepository.findAll().stream()
                .filter(job -> !appliedJobIds.contains(job.getId()))
                .toList();

        // Score based on: keyword matches in title + location similarity.
        List<Job> scored = new ArrayList<>(candidates);
        scored.sort(Comparator.comparingInt((Job j) -> score(j, keywords, appliedLocations)).reversed());

        return scored.stream()
                .limit(10)
                .map(this::toResponse)
                .toList();
    }

    private int score(Job job, Set<String> keywords, Set<String> appliedLocations) {
        if (job.getTitle() == null) {
            return 0;
        }

        String title = job.getTitle().toLowerCase(Locale.ROOT);
        String location = job.getLocation() == null ? "" : job.getLocation().toLowerCase(Locale.ROOT).trim();

        int keywordScore = 0;
        for (String keyword : keywords) {
            if (!keyword.isBlank() && title.contains(keyword)) {
                keywordScore++;
            }
        }

        int locationScore = appliedLocations.contains(location) ? 5 : 0;
        return keywordScore * 2 + locationScore;
    }

    private JobResponse toResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .location(job.getLocation())
                .salary(job.getSalary())
                .companyId(job.getCompany().getId())
                .companyName(job.getCompany().getName())
                .build();
    }
}

