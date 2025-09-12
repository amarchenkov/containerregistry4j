package io.github.amarchenkov.containerregistry.exceptions;

public class BadNameException extends RuntimeException {

	public BadNameException(String message) {
		super(message);
	}

	public BadNameException(String message, Throwable e) {
		super(message, e);
	}

}
