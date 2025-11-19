package io.github.amarchenkov.containerregistry.name;

import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import io.github.amarchenkov.containerregistry.exceptions.InvalidReferenceException;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Interface that consumers use when they can take either a tag or a digest
 */
public interface Reference {

	Logger LOG = LoggerFactory.getLogger(Reference.class);

	/**
	 * @return Repository context of the reference
	 */
	Repository getContext();

	/**
	 * @return type-specific portion of the reference
	 */
	String getIdentifier();

	/**
	 * @return fully-qualified reference name
	 */
	String getName();

	@Contract(pure = true)
	static @NotNull Reference parse(String value, Options options) {
		try {
			return Tag.of(value, options);
		} catch (BadNameException e) {
			LOG.warn("Image tag parsing failed", e);
			try {
				return Digest.of(value, options);
			} catch (BadNameException e1) {
				LOG.warn("Image digest parsing failed", e1);
				throw new InvalidReferenceException("Could not parse reference: " + value, e);
			}
		}
	}

}
