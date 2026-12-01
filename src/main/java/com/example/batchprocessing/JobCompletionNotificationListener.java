package com.example.batchprocessing;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class JobCompletionNotificationListener implements JobExecutionListener, SkipListener<Person, Person> {

	private static final Logger log = LoggerFactory.getLogger(JobCompletionNotificationListener.class);

	private final JdbcTemplate jdbcTemplate;

	private final List<Failure> failures = new ArrayList<>();

	private record Failure(Person person, String reason) {
	}

	@Autowired
	public JobCompletionNotificationListener(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public void beforeJob(JobExecution jobExecution) {
		failures.clear();
	}

	@Override
	public void onSkipInProcess(Person person, Throwable t) {
		log.error("Failed to process <{{}}>. Skipped: {}", person, t.getMessage());
		failures.add(new Failure(person, t.getMessage()));
	}

	@Override
	public void afterJob(JobExecution jobExecution) {
		if(jobExecution.getStatus() == BatchStatus.COMPLETED) {
			log.info("!!! JOB FINISHED! Time to verify the results");

			List<Person> successes = jdbcTemplate.query("SELECT first_name, last_name, tenant_id FROM people",
				(rs, row) -> new Person(
					rs.getString(1),
					rs.getString(2),
					rs.getString(3)));

			log.info("========== SUCCEEDED: {} ==========", successes.size());
			successes.forEach(person -> log.info("Found <{{}}> in the database.", person));

			log.info("========== FAILED: {} ==========", failures.size());
			failures.forEach(failure -> log.info("Failed <{{}}>: {}", failure.person(), failure.reason()));

			logSummary(successes);
		}
	}

	private void logSummary(List<Person> successes) {
		Map<String, Long> succeeded = countByTenant(successes);
		Map<String, Long> failed = countByTenant(failures.stream().map(Failure::person).toList());
		Map<String, Long> tenants = new TreeMap<>(succeeded);
		tenants.putAll(failed);

		log.info("========== SUMMARY ==========");
		tenants.keySet().forEach(tenantId -> log.info("{}: succeeded={}, failed={}",
				tenantId, succeeded.getOrDefault(tenantId, 0L), failed.getOrDefault(tenantId, 0L)));
		log.info("TOTAL: succeeded={}, failed={}", successes.size(), failures.size());
	}

	private static Map<String, Long> countByTenant(List<Person> people) {
		return people.stream().collect(Collectors.groupingBy(Person::getTenantId, TreeMap::new, Collectors.counting()));
	}
}
