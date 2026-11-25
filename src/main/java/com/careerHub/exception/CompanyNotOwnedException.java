package com.careerHub.exception;

public class CompanyNotOwnedException extends RuntimeException {
	
	public CompanyNotOwnedException(String message)
	{
		super(message);
	}

}
