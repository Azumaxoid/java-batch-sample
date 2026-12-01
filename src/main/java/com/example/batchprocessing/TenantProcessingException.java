package com.example.batchprocessing;

public class TenantProcessingException extends RuntimeException {

	public TenantProcessingException(String tenantId) {
		super("Tenant processing failed: tenantId=" + tenantId);
	}

}
