package com.polodan.JobScheduler.job;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class JobWorker {

    private static final Logger log = LoggerFactory.getLogger(JobWorker.class);
    private static final int LEASE_SECONDS = 60;

    private final JobRepository jobRepository;
    private final String workerId = "worker-" + UUID.randomUUID().toString().substring(0, 8);

    public JobWorker(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
        log.info("Worker started with id {}", workerId);
    }

    @Scheduled(fixedDelay = 2000)
    public void poll() {
        while (true) {
            Optional<Job> claimed = jobRepository.claimNext(workerId, LEASE_SECONDS);
            if (claimed.isEmpty()) {
                return;
            }
            run(claimed.get());
        }
    }

    private void run(Job job) {
        try {
            switch (job.getType()) {
                case LOG_MESSAGE -> log.info("[{}] JOB {}: {}", workerId, job.getId(), job.getPayload());
                case SEND_REMINDER -> log.info("[{}] JOB {}: reminder -> {}", workerId, job.getId(), job.getPayload());
                case CANCEL_UNPAID_ORDER -> log.info("[{}] JOB {}: cancel order {}", workerId, job.getId(), job.getPayload());
            }
            Thread.sleep(300); // pretend to do work, so you can see workers sharing jobs
            job.setStatus(JobStatus.DONE);
        } catch (Exception e) {
            log.error("[{}] JOB {} failed", workerId, job.getId(), e);
            job.setStatus(JobStatus.FAILED);
        }
        job.setLockedUntil(null);
        jobRepository.save(job);
    }
}