package com.polodan.JobScheduler.job;

import jakarta.validation.Valid;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jobs")
public class JobController {

    // Temporary: all jobs belong to user 1 until real login exists in Step 9
    private static final Long TEMP_OWNER_ID = 1L;

    private final JobRepository jobRepository;

    public JobController(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @PostMapping
    public ResponseEntity<Job> create(@Valid @RequestBody CreateJobRequest request) {
        Job job = new Job();
        job.setOwnerId(TEMP_OWNER_ID);
        job.setType(request.type());
        job.setPayload(request.payload());
        job.setRunAt(request.runAt() != null ? request.runAt() : OffsetDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(jobRepository.save(job));
    }

    @GetMapping
    public List<Job> list() {
        return jobRepository.findByOwnerId(TEMP_OWNER_ID);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        return jobRepository.findById(id)
                .filter(j -> j.getOwnerId().equals(TEMP_OWNER_ID))
                .map(j -> {
                    j.setStatus(JobStatus.CANCELLED);
                    jobRepository.save(j);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}