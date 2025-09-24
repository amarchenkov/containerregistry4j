package io.github.amarchenkov.containerregistry.name;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.github.amarchenkov.containerregistry.core.Hash;
import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.Arrays;

@JsonSerialize(using = Tag.TagJsonSerializer.class)
@JsonDeserialize(using = Tag.TagJsonDeserializer.class)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Tag implements Reference, Scoped {

	private static final String TAG_DELIMITER = ":";

	private static final String TAG_NAME_ALLOWED_CHARS = "abcdefghijklmnopqrstuvwxyz0123456789_-.ABCDEFGHIJKLMNOPQRSTUVWXYZ";

	@Getter
	private final Repository repository;

	private final String tagName;

	private final String original;

	public Tag(Repository repository, String tagName) {
		this.repository = repository;
		this.tagName = tagName;
		this.original = this.getName();
	}

	@Override
	public Repository getContext() {
		return this.repository;
	}

	@Override
	public String getIdentifier() {
		return this.tagName;
	}

	@Override
	public String getName() {
		return this.repository.getName() + TAG_DELIMITER + this.tagName;
	}

	@Override
	public String getScope(String action) {
		return this.repository.getScope(action);
	}

	@Override
	public String toString() {
		return this.original;
	}

	@Contract("_, _ -> new")
	public static @NotNull Tag of(String name, @NotNull Options options) {
		String base = name;
		String tag = options.getDefaultTag();

		String[] parts = StringUtils.split(name, TAG_DELIMITER);
		if (parts.length > 1 && !Strings.CS.contains(parts[parts.length - 1], Repository.REGISTRY_REPOSITORY_DELIMITER)) {
			base = StringUtils.join(Arrays.copyOfRange(parts, 0, parts.length - 1), TAG_DELIMITER);
			tag = parts[parts.length - 1];
			if (StringUtils.isBlank(tag)) {
				throw new BadNameException(MessageFormat.format("{0} must specify a tag after colon", name));
			}
		}

		CheckNameUtils.checkStringElement(tag, TAG_NAME_ALLOWED_CHARS, 1, 128);

		final Repository repo = Repository.of(base, options);

		return new Tag(repo, tag, name);
	}

	static class TagJsonSerializer extends JsonSerializer<Tag> {

		@Override
		public void serialize(@NotNull Tag tag, @NotNull JsonGenerator jsonGenerator,
							  SerializerProvider serializerProvider) throws IOException {
			jsonGenerator.writeString(tag.original);
		}

	}

	static class TagJsonDeserializer extends JsonDeserializer<Tag> {

		@Override
		public Tag deserialize(@NotNull JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
			return Tag.of(jsonParser.getValueAsString(), new Options());
		}

	}

}
