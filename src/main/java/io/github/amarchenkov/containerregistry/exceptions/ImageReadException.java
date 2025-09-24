package io.github.amarchenkov.containerregistry.exceptions;

/**
 *
 */
public class ImageReadException extends RuntimeException {

	public ImageReadException(String message) {
		super(message);
	}

	public ImageReadException(String message, Throwable cause) {
		super(message, cause);
	}
}
