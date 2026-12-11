package com.netflixclone.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.netflixclone.NetflixCloneBackendApplication;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModuleStructureTest {

	private static final Set<String> EXPECTED_MODULES =
			Set.of("identity", "profile", "catalog", "media", "playback", "watchparty", "shared");

	@Test
	void should_detect_the_seven_expected_modules() {
		// Given
		ApplicationModules modules = ApplicationModules.of(NetflixCloneBackendApplication.class);

		// When
		Set<String> detected = modules.stream()
				.map(module -> module.getIdentifier().toString())
				.collect(Collectors.toSet());

		// Then
		assertThat(detected).containsExactlyInAnyOrderElementsOf(EXPECTED_MODULES);
	}
}
