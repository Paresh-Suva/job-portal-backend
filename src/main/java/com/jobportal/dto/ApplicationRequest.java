package com.jobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationRequest {

    @NotNull(message = "Job id is required")
    private Long jobId;

    @NotBlank(message = "Resume URL is required")
    @Size(max = 2048, message = "Resume URL must be at most 2048 characters")
    private String resumeUrl;
}
