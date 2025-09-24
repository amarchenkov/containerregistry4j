package io.github.amarchenkov.containerregistry.name;

import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.regex.Pattern;

@Slf4j
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Digest implements Reference {

	private static final Pattern SHA256_DIGEST_PATTERN = Pattern.compile("[a-f0-9]{64}");

	private static final String SHA256 = "sha256";

	private static final char DIGEST_DELIMITER = '@';

	Digest(Repository repository, String digestValue) {
		this.repository = repository;
		this.digestValue = digestValue;
		this.original = getName();
	}

	@Getter
	private final Repository repository;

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

	@NotNull
	public static Digest of(String value, Options options) {
		String[] parts = StringUtils.split(value, DIGEST_DELIMITER);
		if (parts.length != 2) {
			throw new BadNameException("Digest must contain exactly one '@' separator");
		}

		String base = parts[0];
		String digestValue = parts[1];
		String prefix = SHA256 + ":";

		if (!Strings.CS.startsWith(digestValue, prefix)) {
			throw new BadNameException(MessageFormat.format("Unsupported digest algorithm {0}", digestValue));
		}

		String hex = Strings.CI.removeStart(digestValue, prefix);

		validateDigest(hex);

		final Tag tag = Tag.of(base, options);
		return new Digest(tag.getRepository(), digestValue, value);
	}

	private static void validateDigest(String hex) {
		if (!SHA256_DIGEST_PATTERN.matcher(hex).matches()) {
			throw new IllegalArgumentException("Invalid SHA256 checksum format");
		}
		if (hex.length() != 32 * 2) {
			throw new IllegalArgumentException("Invalid checksum digest length. Must be 64");
		}
	}

	@Override
	public String toString() {
		return original;
	}

}
