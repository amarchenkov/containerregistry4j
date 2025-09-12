package io.github.amarchenkov.containerregistry.name;

import io.github.amarchenkov.containerregistry.exceptions.BadNameException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

	@ParameterizedTest
	@CsvSource({
			"gcr.io/g-convoy/hello-world",
			"gcr.io/google.com/project-id/hello-world",
			"us.gcr.io/project-id/sub-repo",
			"example.text/foo/bar",
			"mirror.gcr.io/ubuntu",
			"index.docker.io/library/ubuntu",
	})
	@DisplayName("String validation repository")
	void shouldPerformStrictValidation(String reference) {
		assertDoesNotThrow(() -> {
			Repository repository = Repository.of(reference, new Options().strictValidation());
			assertEquals(reference, repository.getName());
		});
	}

	@ParameterizedTest
	@CsvSource({
			"white space",
			"b@char/image",
	})
	@DisplayName("Bad registry name")
	void shouldThrowOnBadRegistryName(String reference) {
		assertThrows(BadNameException.class, () -> Repository.of(reference, new Options().strictValidation()));
	}

}