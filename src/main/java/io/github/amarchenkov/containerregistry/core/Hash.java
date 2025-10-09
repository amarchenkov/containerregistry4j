package io.github.amarchenkov.containerregistry.core;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.github.amarchenkov.containerregistry.exceptions.HashingFailedException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.text.MessageFormat;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Digest of some content, e.g. sha256:deadbeef
 */
@JsonSerialize(using = Hash.HashJsonSerializer.class)
@JsonDeserialize(using = Hash.HashJsonDeserializer.class)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class Hash {

	private static final Pattern HEX_PATTERN = Pattern.compile("^[0-9a-fA-F]+$");

	private final String algorithm;

	private final String hex;

	@Contract("_ -> new")
	public static @NotNull Hash parse(String unquoted) {
		String[] parts = StringUtils.split(unquoted, ":");
		if (parts.length != 2) {
			throw new IllegalArgumentException(MessageFormat.format("Wrong format of input. Cannot parse hash {0}", unquoted));
		}
		if (!HEX_PATTERN.matcher(parts[1]).find()) {
			throw new IllegalArgumentException(MessageFormat.format("Found non-hex character in hash {0}", parts[1]));
		}
		final MessageDigest digest = DigestUtils.getDigest(parts[0]);

		if ((digest.getDigestLength() * 2) != parts[1].getBytes().length) {
			throw new IllegalArgumentException(MessageFormat.format("Wrong number of hex digits for {0}:{1}", parts[0], parts[1]));
		}
		return new Hash(parts[0], parts[1]);
	}

	/**
	 * computes the SHA256 Hash of the provided input stream
	 *
	 * @param inputStream Input data
	 * @return Hash object representation
	 */
	@Contract("_ -> new")
	public static @NotNull Hash sha256(InputStream inputStream) {
		try {
			final String hash = DigestUtils.sha256Hex(inputStream);
			return new Hash("sha256", hash);
		} catch (IOException e) {
			throw new HashingFailedException("SHA256 calculation has failed", e);
		}
	}

	@Contract(pure = true)
	@Override
	public @NotNull String toString() {
		return MessageFormat.format("{0}:{1}", algorithm, hex);
	}

	static class HashJsonSerializer extends JsonSerializer<Hash> {

		@Override
		public void serialize(@NotNull Hash hash, @NotNull JsonGenerator jsonGenerator,
							  SerializerProvider serializerProvider) throws IOException {
			jsonGenerator.writeString(hash.toString());
		}

	}

	static class HashJsonDeserializer extends JsonDeserializer<Hash> {

		@Override
		public Hash deserialize(@NotNull JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
			return Hash.parse(jsonParser.getValueAsString());
		}

	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Hash hash)) {
			return false;
		}
		return Objects.equals(algorithm, hash.algorithm) && Objects.equals(hex, hash.hex);
	}

	@Override
	public int hashCode() {
		return Objects.hash(algorithm, hex);
	}

}
