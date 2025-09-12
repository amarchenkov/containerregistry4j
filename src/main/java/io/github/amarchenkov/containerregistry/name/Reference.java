package io.github.amarchenkov.containerregistry.name;

import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;

/**
 * Interface that consumers use when they can take either a tag or a digest
 */
public interface Reference {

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

	/**
	 * @param scope Scope for reference
	 * @return scope needed to access this reference
	 */
	String getScope(String scope);

	@Contract(pure = true)
	static @NotNull Reference parse(String value, Options options) {
//		try {
//			if t, err :=NewTag(s, opts...);
//			err == nil {
//				return t,nil
//			}
//		} catch (BadNameException e) {
//			if d, err :=NewDigest(s, opts...);
//			err == nil {
//				return d,nil
//			}
//		}
		throw new BadNameException(MessageFormat.format("Could not parse reference: {0}", value));
	}

}
