package com.polodan.JobScheduler.job;

import java.time.OffsetDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class JobWorker {

    private static final Logger log = LoggerFactory.getLogger(JobWorker.class);

    private final JobRepository jobRepository;

    public JobWorker(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Scheduled(fixedDelay = 5000)
    public void poll() {
        List<Job> due = jobRepository
                .findByStatusAndRunAtLessThanEqual(JobStatus.PENDING, OffsetDateTime.now());
        for (Job job : due) {
            run(job);
        }
    }

    private void run(Job job) {
        job.setStatus(JobStatus.RUNNING);
        job.setAttempts(job.getAttempts() + 1);
        jobRepository.save(job);
        try {
            switch (job.getType()) {
                case LOG_MESSAGE -> log.info("JOB {}: {}", job.getId(), job.getPayload());
                case SEND_REMINDER -> log.info("JOB {}: reminder -> {}", job.getId(), job.getPayload());
                case CANCEL_UNPAID_ORDER -> log.info("JOB {}: cancel order {}", job.getId(), job.getPayload());
            }
            job.setStatus(JobStatus.DONE);
        } catch (Exception e) {
            log.error("JOB {} failed", job.getId(), e);
            job.setStatus(JobStatus.FAILED);
        }
        jobRepository.save(job);
    }
}