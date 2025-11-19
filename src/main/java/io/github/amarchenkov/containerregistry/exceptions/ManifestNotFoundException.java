package io.github.amarchenkov.containerregistry.exceptions;

/**
 *
 */
public class ManifestNotFoundException extends RuntimeException {

	public ManifestNotFoundException(String message) {
		super(message);
	}

	public ManifestNotFoundException(String message, Exception cause) {
		super(message, cause);
	}
}
