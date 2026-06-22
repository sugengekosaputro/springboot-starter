package com.springboot.starter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class StarterApplicationTests {

	@Autowired
	private Environment environment;

	@Test
	void contextLoads() {
		assertThat(environment.getProperty("app.environment")).isEqualTo("default");
		assertThat(environment.getProperty("app.debug", Boolean.class)).isFalse();
	}

}

abstract class ProfileConfigurationTestSupport {

	@Autowired
	private Environment environment;

	protected void assertProfileConfiguration(String expectedEnvironment, boolean expectedDebug, String expectedPort) {
		assertThat(environment.getProperty("app.environment")).isEqualTo(expectedEnvironment);
		assertThat(environment.getProperty("app.debug", Boolean.class)).isEqualTo(expectedDebug);
		assertThat(environment.getProperty("server.port")).isEqualTo(expectedPort);
	}

}

@SpringBootTest
@ActiveProfiles({ "local", "test" })
class LocalProfileTests extends ProfileConfigurationTestSupport {

	@Test
	void loadsLocalProfileConfiguration() {
		assertProfileConfiguration("local", true, "8080");
	}

}

@SpringBootTest
@ActiveProfiles({ "dev", "test" })
class DevProfileTests extends ProfileConfigurationTestSupport {

	@Test
	void loadsDevProfileConfiguration() {
		assertProfileConfiguration("dev", true, "8081");
	}

}

@SpringBootTest
@ActiveProfiles({ "staging", "test" })
class StagingProfileTests extends ProfileConfigurationTestSupport {

	@Test
	void loadsStagingProfileConfiguration() {
		assertProfileConfiguration("staging", false, "8082");
	}

}

@SpringBootTest
@ActiveProfiles({ "prod", "test" })
class ProdProfileTests extends ProfileConfigurationTestSupport {

	@Test
	void loadsProdProfileConfiguration() {
		assertProfileConfiguration("prod", false, "8080");
	}

}
