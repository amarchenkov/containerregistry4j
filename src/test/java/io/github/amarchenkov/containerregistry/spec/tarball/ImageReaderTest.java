package io.github.amarchenkov.containerregistry.spec.tarball;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.auth.AnonymousCredentials;
import io.github.amarchenkov.containerregistry.core.Image;
import io.github.amarchenkov.containerregistry.name.Options;
import io.github.amarchenkov.containerregistry.name.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 *
 */
class ImageReaderTest {

	@Test
	void test() {
		final ImageReader reader = new ImageReader(new ObjectMapper());

		Image image = reader.readImageFromPath(Path.of("alpine.tar"), Tag.of("alpine:latest", new Options()));
	}

}