package com.jobportal.repository;

import com.jobportal.entity.Application;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUserId(Long userId);
    boolean existsByUserIdAndJobId(Long userId, Long jobId);
}
