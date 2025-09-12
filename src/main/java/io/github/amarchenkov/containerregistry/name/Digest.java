package io.github.amarchenkov.containerregistry.name;

import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Digest implements Reference {

	private static final String SHA256 = "sha256";

	private static final char DIGEST_DELIMITER = '@';

	@Getter
	private final Repository repository;

	@Getter
	private final String digestValue;

	private final String original;

	@Override
	public Repository getContext() {
		return repository;
	}

	@Override
	public String getIdentifier() {
		return digestValue;
	}

	@Override
	public String getName() {
		return this.repository.getName() + DIGEST_DELIMITER + digestValue;
	}

	@Override
	public String getScope(String scope) {
		return "";
	}

	@Contract("_ -> new")
	public static @NotNull Digest of(String value) {
		String[] parts = StringUtils.split(value, DIGEST_DELIMITER);
		if (parts.length != 2) {
			throw new BadNameException("Digest must contain exactly one '@' separator");
		}

		String base = parts[0];
		String digestValue = parts[1];
		String prefix = SHA256 + ":";

		if (!StringUtils.startsWith(digestValue, prefix)) {
			throw new BadNameException(MessageFormat.format("Unsupported digest algorithm {0}", digestValue));
		}

		String hex = StringUtils.removeStart(digestValue, prefix);

//		if err := digest.Canonical.Validate(hex); err != nil {
//			return Digest{}, err
//		}
//
//		tag, err := NewTag(base, opts...)
//		if err == nil {
//			base = tag.Repository.Name()
//		}
//
//		repo, err := NewRepository(base, opts...)
//		if err != nil {
//			return Digest{}, err
//		}
		return new Digest(null, digestValue, value);
	}

	@Override
	public String toString() {
		return original;
	}
}
