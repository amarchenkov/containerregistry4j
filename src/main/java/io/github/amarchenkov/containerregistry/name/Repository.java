package io.github.amarchenkov.containerregistry.name;

import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.MessageFormat;

/**
 * Docker repository
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class Repository implements Scoped {

	public static final String REGISTRY_REPOSITORY_DELIMITER = "/";

	private static final String DEFAULT_NAMESPACE = "library";

	private static final String REPOSITORY_NAME_ALLOWED_CHARS = "abcdefghijklmnopqrstuvwxyz0123456789_-./";

	@Getter
	private final Registry registry;

	private final String repositoryName;

	public String getScope(String action) {
		return MessageFormat.format("repository:{0}:{1}", getShortName(), action);
	}

	private static boolean hasImplicitNamespace(String repositoryName, Registry registry) {
		return !Strings.CS.contains(repositoryName, "/")
			   && Strings.CS.contains(registry.getRegistryName(), Options.DEFAULT_REGISTRY);
	}

	/**
	 * @return Only namespace and name part
	 */
	public String getShortName() {
		if (hasImplicitNamespace(repositoryName, registry)) {
			return MessageFormat.format("{0}/{1}", DEFAULT_NAMESPACE, repositoryName);
		}
		return repositoryName;
	}

	/**
	 * @return Full repository name including registry
	 */
	public String getName() {
		final String registryName = registry.getRegistryName();
		if (StringUtils.isNoneBlank(registryName)) {
			return registryName + REGISTRY_REPOSITORY_DELIMITER + getShortName();

		}
		return getShortName();
	}

	/**
	 * @param identifier Tag name
	 * @return a Tag with  current repository
	 */
	public Tag addTag(String identifier) {
		return new Tag(this, identifier);
	}

	/**
	 * @param identifier Checksum digest
	 * @return a Digest with current repository
	 */
	public Digest addDigest(String identifier) {
		return new Digest(this, identifier);
	}

	@Override
	public String toString() {
		return getName();
	}

	/**
	 * Static constructor method to create Repository entity based on reference and given options
	 *
	 * @param reference Reference on repository. May contain repo name, registry and/or namespace
	 * @param options   Configuration options
	 * @return Repository naming entity
	 */
	public static @NotNull Repository of(@Nullable String reference, @NotNull Options options) {
		if (StringUtils.isBlank(reference)) {
			throw new BadNameException("Repository name must be specified");
		}
		String registryName = null;
		String repo = reference;

		String[] parts = reference.split(REGISTRY_REPOSITORY_DELIMITER, 2);
		if (parts.length == 2 && (Strings.CS.contains(parts[0], ".") || Strings.CS.contains(parts[0], ":"))) {
			registryName = parts[0];
			repo = parts[1];
		}

		CheckNameUtils.checkStringElement(repo, REPOSITORY_NAME_ALLOWED_CHARS, 2, 255);
		final Registry registry = Registry.of(registryName, options);

		if (hasImplicitNamespace(repo, registry) && options.isStrict()) {
			throw new BadNameException("Strict validation requires the full repository path (missing 'library')");
		}

		return new Repository(registry, repo);
	}

}
