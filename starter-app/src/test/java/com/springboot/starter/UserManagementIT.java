package com.springboot.starter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.springboot.starter.user.client.CreateUserCommand;
import com.springboot.starter.user.client.Role;
import com.springboot.starter.user.client.UserCommandClient;
import com.springboot.starter.user.client.UserView;

import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserManagementIT {

	private static final String ADMIN_PASSWORD = "adminPass123";
	private static final String USER_PASSWORD = "userPass123";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private UserCommandClient userCommandClient;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void cleanDatabase() {
		jdbcTemplate.update("delete from revoked_access_tokens");
		jdbcTemplate.update("delete from user_refresh_tokens");
		jdbcTemplate.update("delete from users");
	}

	@Test
	void loginRefreshLogoutAndChangePasswordFlow() throws Exception {
		UserView admin = createUser("admin@example.com", "Admin User", ADMIN_PASSWORD, Role.ADMIN, true);

		MvcResult login = login("admin@example.com", ADMIN_PASSWORD)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.data.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.data.user.email").value("admin@example.com"))
				.andReturn();
		String accessToken = read(login, "$.data.accessToken");
		String refreshToken = read(login, "$.data.refreshToken");

		MvcResult refresh = mockMvc.perform(post("/api/v1/auth/refresh")
						.contentType(MediaType.APPLICATION_JSON)
						.content(json(Map.of("refreshToken", refreshToken))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.refreshToken").exists())
				.andReturn();
		String rotatedAccessToken = read(refresh, "$.data.accessToken");
		String rotatedRefreshToken = read(refresh, "$.data.refreshToken");
		assertThat(rotatedRefreshToken).isNotEqualTo(refreshToken);

		mockMvc.perform(post("/api/v1/auth/refresh")
						.contentType(MediaType.APPLICATION_JSON)
						.content(json(Map.of("refreshToken", refreshToken))))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/v1/auth/logout")
						.header(HttpHeaders.AUTHORIZATION, bearer(rotatedAccessToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content(json(Map.of("refreshToken", rotatedRefreshToken))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true));

		mockMvc.perform(get("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(rotatedAccessToken)))
				.andExpect(status().isUnauthorized());

		MvcResult secondLogin = login("admin@example.com", ADMIN_PASSWORD).andReturn();
		String secondAccessToken = read(secondLogin, "$.data.accessToken");
		String secondRefreshToken = read(secondLogin, "$.data.refreshToken");

		mockMvc.perform(post("/api/v1/auth/change-password")
						.header(HttpHeaders.AUTHORIZATION, bearer(secondAccessToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content(json(Map.of(
								"currentPassword", ADMIN_PASSWORD,
								"newPassword", "newAdminPass123"
						))))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/v1/auth/refresh")
						.contentType(MediaType.APPLICATION_JSON)
						.content(json(Map.of("refreshToken", secondRefreshToken))))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/v1/users/" + admin.id())
						.header(HttpHeaders.AUTHORIZATION, bearer(secondAccessToken)))
				.andExpect(status().isUnauthorized());

		login("admin@example.com", ADMIN_PASSWORD).andExpect(status().isUnauthorized());
		login("admin@example.com", "newAdminPass123").andExpect(status().isOk());
	}

	@Test
	void enforcesAdminAndOwnerAuthorizationRules() throws Exception {
		createUser("admin@example.com", "Admin User", ADMIN_PASSWORD, Role.ADMIN, true);
		UserView owner = createUser("owner@example.com", "Owner User", USER_PASSWORD, Role.USER, true);
		UserView other = createUser("other@example.com", "Other User", USER_PASSWORD, Role.USER, true);
		String userAccessToken = read(login("owner@example.com", USER_PASSWORD).andReturn(), "$.data.accessToken");

		mockMvc.perform(get("/api/v1/users"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(userAccessToken)))
				.andExpect(status().isForbidden());

		mockMvc.perform(patch("/api/v1/users/" + owner.id())
						.header(HttpHeaders.AUTHORIZATION, bearer(userAccessToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content(json(Map.of("fullName", "Owner Renamed"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.fullName").value("Owner Renamed"));

		mockMvc.perform(patch("/api/v1/users/" + owner.id())
						.header(HttpHeaders.AUTHORIZATION, bearer(userAccessToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content(json(Map.of("role", "ADMIN"))))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/v1/users/" + other.id())
						.header(HttpHeaders.AUTHORIZATION, bearer(userAccessToken)))
				.andExpect(status().isForbidden());
	}

	@Test
	void returnsCurrentUserProfileForAuthenticatedUser() throws Exception {
		UserView user = createUser("profile@example.com", "Profile User", USER_PASSWORD, Role.USER, true);
		String userAccessToken = read(login("profile@example.com", USER_PASSWORD).andReturn(), "$.data.accessToken");

		mockMvc.perform(get("/api/v1/auth/me"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/v1/auth/me")
						.header(HttpHeaders.AUTHORIZATION, bearer(userAccessToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.message").value("Profile retrieved"))
				.andExpect(jsonPath("$.data.id").value(user.id().toString()))
				.andExpect(jsonPath("$.data.email").value("profile@example.com"))
				.andExpect(jsonPath("$.data.fullName").value("Profile User"))
				.andExpect(jsonPath("$.data.role").value("USER"))
				.andExpect(jsonPath("$.data.active").value(true));
	}

	@Test
	void adminCanCreateSearchAndSoftDeleteUsers() throws Exception {
		createUser("admin@example.com", "Admin User", ADMIN_PASSWORD, Role.ADMIN, true);
		String adminAccessToken = read(login("admin@example.com", ADMIN_PASSWORD).andReturn(), "$.data.accessToken");

		MvcResult createResult = mockMvc.perform(post("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminAccessToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content(json(Map.of(
								"email", "john@example.com",
								"fullName", "John Searchable",
								"password", "johnPass123",
								"role", "USER",
								"active", true
						))))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.email").value("john@example.com"))
				.andExpect(jsonPath("$.data.role").value("USER"))
				.andReturn();
		UUID createdUserId = UUID.fromString(read(createResult, "$.data.id"));

		mockMvc.perform(get("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminAccessToken))
						.param("keyword", "searchable")
						.param("role", "USER")
						.param("active", "true")
						.param("sort", "email")
						.param("direction", "ASC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.content[0].email").value("john@example.com"))
				.andExpect(jsonPath("$.data.pagination.totalElements").value(1));

		mockMvc.perform(get("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminAccessToken))
						.param("sort", "passwordHash"))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/api/v1/users/" + createdUserId)
						.header(HttpHeaders.AUTHORIZATION, bearer(adminAccessToken)))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminAccessToken))
						.param("keyword", "john"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.pagination.totalElements").value(0));
	}

	private org.springframework.test.web.servlet.ResultActions login(String email, String password) throws Exception {
		return mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json(Map.of("email", email, "password", password))));
	}

	private UserView createUser(String email, String fullName, String password, Role role, boolean active) {
		return userCommandClient.create(new CreateUserCommand(email, fullName, password, role, active));
	}

	private String json(Object body) throws Exception {
		return objectMapper.writeValueAsString(body);
	}

	private String read(MvcResult result, String path) throws Exception {
		return JsonPath.read(result.getResponse().getContentAsString(), path);
	}

	private String bearer(String accessToken) {
		return "Bearer " + accessToken;
	}

}
