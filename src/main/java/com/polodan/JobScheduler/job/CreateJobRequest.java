package com.polodan.JobScheduler.job;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record CreateJobRequest(
        @NotNull JobType type,
        @Size(max = 1000) String payload,
        OffsetDateTime runAt) {
}