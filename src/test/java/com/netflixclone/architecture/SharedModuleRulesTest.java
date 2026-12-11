package com.netflixclone.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "com.netflixclone", importOptions = ImportOption.DoNotIncludeTests.class)
class SharedModuleRulesTest {

	// allowEmptyShould: shared has no classes yet. The rule becomes a real guard as soon as it has some.
	@ArchTest
	static final ArchRule should_not_let_shared_depend_on_any_other_module = noClasses()
			.that().resideInAPackage("com.netflixclone.shared..")
			.should().dependOnClassesThat().resideInAnyPackage(
					"com.netflixclone.identity..", "com.netflixclone.profile..", "com.netflixclone.catalog..",
					"com.netflixclone.media..", "com.netflixclone.playback..", "com.netflixclone.watchparty..")
			.allowEmptyShould(true);
}
