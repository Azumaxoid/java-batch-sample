package com.example.batchprocessing;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TenantService {

	private static final Logger log = LoggerFactory.getLogger(TenantService.class);

	/**
	 * Validates the tenant ID of a record and returns it in its canonical form
	 * (trimmed, lower case).
	 */
	public String resolveTenant(String tenantId) {
		if (tenantId == null || tenantId.isBlank()) {
			throw new IllegalArgumentException("tenantId is required");
		}
		final String resolved = tenantId.trim().toLowerCase(Locale.ROOT);
		log.debug("Resolved tenant ({}) to ({})", tenantId, resolved);
		return resolved;
	}

}
