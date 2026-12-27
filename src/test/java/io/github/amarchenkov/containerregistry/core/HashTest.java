package io.github.amarchenkov.containerregistry.core;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.exceptions.HashingFailedException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HashTest {

	@DisplayName("Good hashes")
	@ParameterizedTest
	@ValueSource(strings = {
			"sha256:deadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeef",
			"sha256:0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
	})
	void shouldParseCorrectHashes(String input) {
		Hash hash = Hash.parse(input);

		assertEquals("sha256", hash.getAlgorithm());
		assertEquals(input, hash.toString());
	}

	@DisplayName("Bad hashes")
	@ParameterizedTest
	@ValueSource(strings = {
			"sha256:deadbeef",
			"sha256:o123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
			"sdaw:0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
			"md51:0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
			"0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
			"md5:sha256:0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
	})
	void shouldFailedOnBadHashes(String input) {
		assertThrows(IllegalArgumentException.class, () -> Hash.parse(input));
	}

	@Test
	@DisplayName("Hash input")
	void shouldHashInputStream() {
		String input = "asdf";
		Hash hash = Hash.sha256(new ByteArrayInputStream(input.getBytes()));
		assertNotNull(hash);
		assertEquals("sha256", hash.getAlgorithm());
		assertEquals("f0e4c2f76c58916ec258f246851bea091d14d4247a2fc3e18694461b1816e13b", hash.getHex());
	}

	@Test
	@DisplayName("Hash of a bad input")
	void shouldNotHashInputStream() throws IOException {
		try (InputStream inputStream = mock(InputStream.class)) {
			when(inputStream.read(any(byte[].class), anyInt(), anyInt())).thenThrow(IOException.class);
			assertThrows(HashingFailedException.class, () -> Hash.sha256(inputStream));
		}
	}

	@Test
	@DisplayName("Serde Json")
	void shouldSerializeAndDeserializeJson() {
		var mapper = new ObjectMapper();
		Map<String, Hash> example = new HashMap<>();
		example.put("test", Hash.parse("sha256:deadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeef"));

		String json = assertDoesNotThrow(() -> mapper.writeValueAsString(example));
		assertNotNull(json);
		assertFalse(json.isEmpty());

		Map<String, Hash> parsed = assertDoesNotThrow(() -> mapper.readValue(json, new TypeReference<>() {
		}));
		assertNotNull(parsed);
		assertFalse(parsed.isEmpty());
		assertEquals("sha256", parsed.get("test").getAlgorithm());
		assertEquals("deadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeef", parsed.get("test").getHex());
	}

	@Test
	@DisplayName("Equality test")
	void shouldBeEquals() {
		Hash first = Hash.parse("sha256:deadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeef");
		Hash second = Hash.parse("sha256:deadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeef");
		Hash third = Hash.parse("sha256:deadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeee");
		Hash four = Hash.parse("sha1:6216f8a75fd5bb3d5f22b6f9958cdede3fc086c2");

		assertEquals(first, second);
		assertEquals(first.hashCode(), second.hashCode());

		assertNotEquals(first, third);
		assertNotEquals(four, third);
		assertNotEquals(first.hashCode(), third.hashCode());

		assertNotEquals("", first.toString());
	}

}