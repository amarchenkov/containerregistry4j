package io.github.amarchenkov.containerregistry.exceptions;

public class HashingFailedException extends RuntimeException {

	public HashingFailedException(String message, Throwable cause) {
		super(message, cause);
	}

}
