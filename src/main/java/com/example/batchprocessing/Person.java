package com.example.batchprocessing;

public class Person {

	private String lastName;
	private String firstName;
	private String tenantId;

	public Person() {
	}

	public Person(String firstName, String lastName, String tenantId) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.tenantId = tenantId;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getTenantId() {
		return tenantId;
	}

	public void setTenantId(String tenantId) {
		this.tenantId = tenantId;
	}

	@Override
	public String toString() {
		return "firstName: " + firstName + ", lastName: " + lastName + ", tenantId: " + tenantId;
	}

}
