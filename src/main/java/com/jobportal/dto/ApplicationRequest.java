package com.jobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationRequest {

    @NotNull(message = "Job id is required")
    private Long jobId;

    @NotBlank(message = "Resume URL is required")
    private String resumeUrl;
}
