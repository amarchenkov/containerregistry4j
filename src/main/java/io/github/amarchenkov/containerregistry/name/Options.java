package io.github.amarchenkov.containerregistry.name;

import lombok.Getter;

@Getter
public class Options {

	public static final Options DEFAULT = new Options();

	public static final String DEFAULT_REGISTRY = "index.docker.io";

	public static final String DEFAULT_REGISTRY_ALIAS = "docker.io";

	public static final String DEFAULT_TAG = "latest";

	private boolean strict;

	private boolean insecure;

	private String defaultRegistry;

	private String defaultTag;

	public Options() {
		this.defaultRegistry = DEFAULT_REGISTRY;
		this.defaultTag = DEFAULT_TAG;
	}

	/**
	 * Allows image references to be fetched without TLS
	 *
	 * @return Options
	 */
	public Options insecure() {
		this.insecure = true;
		return this;
	}

	/**
	 * Requires image references to be fully specified
	 *
	 * @return Options
	 */
	public Options strictValidation() {
		this.strict = true;
		return this;
	}

	/**
	 * Allows to use default registry and tag
	 *
	 * @return Options
	 */
	public Options weakValidation() {
		this.strict = false;
		return this;
	}

	/**
	 * @param nonStandardDefaultRegistry default registry that will be used if one is not provided
	 * @return Options
	 */
	public Options withDefaultRegistry(String nonStandardDefaultRegistry) {
		this.defaultRegistry = nonStandardDefaultRegistry;
		return this;
	}

	/**
	 * @param nonStandardDefaultTag default tag that will be used if one is not provided
	 * @return Options
	 */
	public Options withDefaultTag(String nonStandardDefaultTag) {
		this.defaultTag = nonStandardDefaultTag;
		return this;
	}

}
