package com.jobportal.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class SavedJobResponse {
    private Long id;
    private Long jobId;
    private String title;
    private String description;
    private String location;
    private Double salary;
    private Long companyId;
    private String companyName;
    private LocalDateTime savedAt;
}

