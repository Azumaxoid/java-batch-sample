package com.example.batchprocessing;

import java.util.Locale;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TenantService {

	private static final Logger log = LoggerFactory.getLogger(TenantService.class);

	/** For the demo: processing always fails for these tenants. */
	private static final Set<String> ERROR_TENANTS = Set.of("tenant-b", "tenant-d");

	/**
	 * Validates the tenant ID of a record and returns it in its canonical form
	 * (trimmed, lower case).
	 *
	 * @throws TenantProcessingException for the tenants of the error demo
	 */
	public String resolveTenant(String tenantId) {
		if (tenantId == null || tenantId.isBlank()) {
			throw new IllegalArgumentException("tenantId is required");
		}
		final String resolved = tenantId.trim().toLowerCase(Locale.ROOT);
		log.debug("Resolved tenant ({}) to ({})", tenantId, resolved);
		if (ERROR_TENANTS.contains(resolved)) {
			throw new TenantProcessingException(resolved);
		}
		return resolved;
	}

}
