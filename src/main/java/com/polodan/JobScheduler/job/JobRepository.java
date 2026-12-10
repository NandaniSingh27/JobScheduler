package com.polodan.JobScheduler.job;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByOwnerId(Long ownerId);
    List<Job> findByStatusAndRunAtLessThanEqual(JobStatus status, OffsetDateTime time);
}
