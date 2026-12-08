package com.naresh.jobscheduler.repository;

import com.naresh.jobscheduler.domain.Job;
import com.naresh.jobscheduler.domain.JobStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JobRepositoryIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JobRepository jobRepository;

    @Test
    void findsDueActiveJobs() {
        Job job = new Job();
        job.setName("due-job");
        job.setCronExpression("0 */5 * * * *");
        job.setJobType("NOOP");
        job.setStatus(JobStatus.ACTIVE);
        job.setNextRunAt(Instant.now().minusSeconds(60));
        job.setCreatedAt(Instant.now());
        jobRepository.save(job);

        List<Job> due = jobRepository.findByStatusAndNextRunAtLessThanEqual(JobStatus.ACTIVE, Instant.now());

        assertThat(due).extracting(Job::getName).contains("due-job");
    }
}
