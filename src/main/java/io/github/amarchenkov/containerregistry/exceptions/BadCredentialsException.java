package io.github.amarchenkov.containerregistry.exceptions;

public class BadCredentialsException extends RuntimeException {

	public BadCredentialsException(String message, Throwable cause) {
		super(message, cause);
	}

	public BadCredentialsException(String message) {
		super(message);
	}

}
