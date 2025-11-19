package io.github.amarchenkov.containerregistry.exceptions;

/**
 * Throws when an image fetch operation encounters an error
 * that indicates the HTTP Registry API V2 is not supported by given registry
 */
public class NotRegistryException extends RuntimeException {

	public NotRegistryException(String message) {
		super(message);
	}

	public NotRegistryException(String message, Exception e) {
		super(message, e);
	}
}
