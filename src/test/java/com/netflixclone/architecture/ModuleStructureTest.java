package com.netflixclone.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import archfixture.violation.ViolationFixtureApplication;
import com.netflixclone.NetflixCloneBackendApplication;
import com.tngtech.archunit.core.importer.ImportOption;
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

	@Test
	void should_have_no_module_boundary_violations() {
		// Given
		ApplicationModules modules = ApplicationModules.of(NetflixCloneBackendApplication.class);

		// When / Then
		modules.verify();
	}

	@Test
	void should_fail_verification_when_a_module_uses_an_internal_package_of_another_module() {
		// Given a fake application where module a uses b.internal
		ApplicationModules modules = ApplicationModules.of(ViolationFixtureApplication.class, new ImportOption.DoNotIncludeJars());
		// Modulith skips test classes by default, so the fixture is imported with an option that keeps them

		// When / Then: proves that verify() is not a test that always passes
		assertThatThrownBy(modules::verify)
				.hasMessageContaining("archfixture.violation.b.internal");
	}
}
