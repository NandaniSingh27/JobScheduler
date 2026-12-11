package com.polodan.JobScheduler.job;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByOwnerId(Long ownerId);

    @Transactional
    @Query(value = """
            UPDATE jobs
            SET status = 'RUNNING',
                locked_by = :worker,
                locked_until = now() + (:leaseSeconds * interval '1 second'),
                attempts = attempts + 1
            WHERE id = (
                SELECT id FROM jobs
                WHERE status = 'PENDING' AND run_at <= now()
                ORDER BY run_at
                FOR UPDATE SKIP LOCKED
                LIMIT 1
            )
            RETURNING *
            """, nativeQuery = true)
    Optional<Job> claimNext(@Param("worker") String worker,
                            @Param("leaseSeconds") int leaseSeconds);
}