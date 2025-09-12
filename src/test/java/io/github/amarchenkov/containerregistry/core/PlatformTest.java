package io.github.amarchenkov.containerregistry.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

}