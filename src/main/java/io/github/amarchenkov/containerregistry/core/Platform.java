package io.github.amarchenkov.containerregistry.core;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.SystemUtils;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Target os/arch for an image.
 */
@Getter
@Setter
public final class Platform {

	public static final Platform LINUX_AMD64 = Platform.parse("linux/amd64");

	@JsonProperty("architecture")
	private String architecture;

	@JsonProperty("os")
	private String os;

	@JsonProperty("os.version")
	private String osVersion;

	@JsonProperty("os.features")
	private String[] osFeatures;

	@JsonProperty("variant")
	private String variant;

	@JsonProperty("features")
	private String[] features;

	/**
	 * @return Current server's platform
	 */
	public static @NotNull Platform determine() {
		var platform = new Platform();
		platform.setOs(SystemUtils.IS_OS_WINDOWS ? "windows" : "linux");
		platform.setArchitecture(SystemUtils.OS_ARCH);
		return platform;
	}

	/**
	 * Parses a string representing a Platform, if possible
	 *
	 * @param spec String representation
	 * @return Platform object or null
	 */
	public static @NotNull Platform parse(@NotNull String spec) {
		final var platform = new Platform();
		String[] parts = StringUtils.split(spec.trim(), ":");
		if (parts.length == 0) {
			throw new IllegalArgumentException("Empty platform spec");
		}
		if (parts.length == 2) {
			platform.setOsVersion(parts[1]);
		}
		parts = StringUtils.split(parts[0], "/");
		if (parts.length > 0) {
			platform.setOs(parts[0]);
		}
		if (parts.length > 1) {
			platform.setArchitecture(parts[1]);
		}
		if (parts.length > 2) {
			platform.setVariant(parts[2]);
		}
		if (parts.length > 3) {
			throw new IllegalArgumentException("Too many slashes in platform spec");
		}
		platform.setOsFeatures(new String[0]);
		return platform;
	}

	/**
	 * This is different from Equals and that Satisfies is not reflexive.
	 * The given spec represents "requirements" such that any missing values in the spec are not compared.
	 * For OSFeatures and Features, Satisfies will return true if this Platform's
	 * fields contain a superset of the values in the spec's fields (order ignored).
	 *
	 * @param spec Platform requirements
	 * @return Returns true if this Platform "satisfies" the given spec Platform
	 */
	public boolean satisfies(@NotNull Platform spec) {
		return satisfies(spec.getOs(), os)
			   && satisfies(spec.getArchitecture(), architecture)
			   && satisfies(spec.getVariant(), variant)
			   && satisfies(spec.getOsVersion(), osVersion)
			   && satisfiesList(spec.getOsFeatures(), osFeatures)
			   && satisfiesList(spec.getFeatures(), features);
	}

	private boolean satisfies(String target, String actual) {
		return "".equals(target) || StringUtils.equals(target, actual);
	}

	private boolean satisfiesList(String[] target, String[] actual) {
		if (target == null || target.length == 0) {
			return true;
		}
		final Set<String> set = new HashSet<>(Arrays.asList(ArrayUtils.nullToEmpty(actual)));
		return Arrays.stream(target).allMatch(set::contains);
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Platform platform)) {
			return false;
		}
		return Objects.equals(os, platform.os)
			   && Objects.equals(architecture, platform.architecture)
			   && Objects.equals(variant, platform.variant)
			   && Objects.equals(osVersion, platform.osVersion)

			   && Objects.deepEquals(sortClonedArray(osFeatures), sortClonedArray(platform.osFeatures))
			   && Objects.deepEquals(sortClonedArray(features), sortClonedArray(platform.features));
	}

	@Override
	public int hashCode() {
		return Objects.hash(architecture, os, osVersion,
				Arrays.hashCode(sortClonedArray(osFeatures)), variant,
				Arrays.hashCode(sortClonedArray(features)));
	}

	private static String @NotNull [] sortClonedArray(String[] sourceArray) {
		if (sourceArray == null) {
			return new String[0];
		}
		String[] clonedArray = new String[sourceArray.length];
		System.arraycopy(sourceArray, 0, clonedArray, 0, sourceArray.length);
		Arrays.sort(clonedArray);
		return clonedArray;
	}

	@Override
	public @NotNull String toString() {
		if (StringUtils.isBlank(this.os)) {
			return "";
		}

		final var sb = new StringBuilder(os);
		if (StringUtils.isNoneBlank(architecture)) {
			sb.append('/').append(this.architecture);
		}
		if (StringUtils.isNoneBlank(variant)) {
			sb.append('/').append(this.variant);
		}
		if (StringUtils.isNoneBlank(osVersion)) {
			sb.append(':').append(this.osVersion);
		}
		return sb.toString();
	}

}
