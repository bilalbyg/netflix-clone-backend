package com.netflixclone;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Tag("integration")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class NetflixCloneBackendApplicationTests {

	@Test
	void should_start_application_context_against_real_postgres() {
	}

}
