package io.github.slopeherqa.homeorganizer;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class HomeOrganizerApplicationTests {

	@Test
	void contextLoads() {
	}

}
