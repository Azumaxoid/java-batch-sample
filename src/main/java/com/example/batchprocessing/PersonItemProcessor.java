package com.example.batchprocessing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.batch.infrastructure.item.ItemProcessor;

public class PersonItemProcessor implements ItemProcessor<Person, Person> {

	private static final Logger log = LoggerFactory.getLogger(PersonItemProcessor.class);

	private final TenantService tenantService = new TenantService();

	@Override
	public Person process(final Person person) throws Exception {
		Thread.sleep(10);
		final String tenantId = tenantService.resolveTenant(person.getTenantId());
		final String firstName = person.getFirstName().toUpperCase();
		final String lastName = person.getLastName().toUpperCase();

		final Person transformedPerson = new Person();
		transformedPerson.setFirstName(firstName);
		transformedPerson.setLastName(firstName);
		transformedPerson.setTenantId(tenantId);

		log.info("Converting (" + person + ") into (" + transformedPerson + ")");

		return transformedPerson;
	}

}
