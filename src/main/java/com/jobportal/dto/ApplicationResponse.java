package com.jobportal.dto;

import com.jobportal.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class ApplicationResponse {
    private Long id;
    private Long userId;
    private String userName;
    private Long jobId;
    private String jobTitle;
    private String resumeUrl;
    private ApplicationStatus status;
}
