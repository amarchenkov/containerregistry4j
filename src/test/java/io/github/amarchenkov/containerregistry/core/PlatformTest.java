package io.github.amarchenkov.containerregistry.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PlatformTest {

	@ParameterizedTest
	@DisplayName("Good platform spec")
	@ValueSource(strings = {
			"linux",
			"linux/amd64",
			"linux/amd64/v7",
			"linux/amd64:1.2.3.4"
	})
	void shouldParsePlatformString(String input) {
		Platform platform = Platform.parse(input);
		assertEquals(input, platform.toString());
	}

	@Test
	@EnabledOnOs(OS.LINUX)
	@DisplayName("Auto detect platform")
	void shouldDeterminePlatform() {
		Platform platform = Platform.determine();

		assertEquals("linux", platform.getOs());
		assertEquals("amd64", platform.getArchitecture());
	}

	@ParameterizedTest
	@DisplayName("Bad platform spec")
	@ValueSource(strings = {
			"",
			"linux/amd64/v7/s9"
	})
	void shouldNotParsePlatformString(String input) {
		assertThrows(IllegalArgumentException.class, () -> {
			Platform.parse(input);
		});
	}

	@Test
	@DisplayName("Platform equals")
	void shouldBeEquals() {
		assertEquals(Platform.parse("linux/amd64"), Platform.parse("linux/amd64"));
		assertEquals(Platform.parse("linux/amd64").hashCode(), Platform.parse("linux/amd64").hashCode());
		assertNotEquals(Platform.parse("amd64/linux"), Platform.parse("linux/amd64"));
		assertNotEquals(Platform.parse("linux/amd64"), Platform.parse("linux/amd64/v4"));
		assertNotEquals(Platform.parse("linux/amd64/v5"), Platform.parse("linux/amd64/v4"));

		Platform first = Platform.parse("linux/amd64");
		first.setOsFeatures(new String[]{"a", "b"});
		first.setFeatures(new String[]{"a", "b"});

		Platform second = Platform.parse("linux/amd64");
		second.setOsFeatures(new String[]{"b", "a"});
		second.setFeatures(new String[]{"b", "a"});

		assertEquals(first, second);
		assertEquals(first.hashCode(), first.hashCode());

		assertNotEquals(new Object(), first);
	}

}