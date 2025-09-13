//package io.github.amarchenkov.containerregistry.core;
//
//import lombok.Getter;
//import lombok.RequiredArgsConstructor;
//
//import java.io.InputStream;
//
//@Getter
//@RequiredArgsConstructor
//public abstract class Layer {
//
//	/**
//	 * Digest returns the Hash of the compressed layer
//	 */
//	protected final Hash digest;
//
//	/**
//	 * DiffID returns the Hash of the uncompressed layer
//	 */
//	protected final Hash diffID;
//
//	/**
//	 * Size returns the compressed size of the Layer
//	 */
//	protected final long size;
//
//	/**
//	 * MediaType returns the media type of the Layer
//	 */
//	protected final MediaType mediaType;
//
//	/**
//	 * @return Data stream for the compressed layer contents
//	 */
//	public abstract InputStream getCompressed();
//
//	/**
//	 * @return Data stream for the uncompressed layer contents
//	 */
//	public abstract InputStream getUncompressed();
//
//}
