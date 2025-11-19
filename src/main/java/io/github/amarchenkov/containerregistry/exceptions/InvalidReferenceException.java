package io.github.amarchenkov.containerregistry.exceptions;

public class InvalidReferenceException extends RuntimeException {

	public InvalidReferenceException(String message) {
		super(message);
	}

	public InvalidReferenceException(String message, Throwable cause) {
		super(message, cause);
	}

}
