package io.github.amarchenkov.containerregistry.exceptions;

/**
 *
 */
public class BlobFetchException extends Exception {

	public BlobFetchException(String message, Throwable cause) {
		super(message, cause);
	}

	public BlobFetchException(String message) {
		super(message);
	}

}
