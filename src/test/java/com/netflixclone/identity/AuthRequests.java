package com.netflixclone.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** The auth requests that several tests send. */
final class AuthRequests {

	static final String LAPTOP = "11111111-1111-4111-8111-111111111111";
	static final String PHONE = "22222222-2222-4222-8222-222222222222";

	private AuthRequests() {
	}

	/** action is login or register. */
	static MockHttpServletRequestBuilder credentials(String action, String email, String password, String deviceId,
			String platform) {
		return post("/api/v1/auth/" + action)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email": "%s", "password": "%s", "device":
						 {"deviceId": "%s", "platform": "%s", "appVersion": "1.0.0"}}
						""".formatted(email, password, deviceId, platform));
	}

	static MockHttpServletRequestBuilder tokenInBody(String action, String refreshToken) {
		return post("/api/v1/auth/" + action)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"refreshToken\": \"" + refreshToken + "\"}");
	}

	static String tokenIn(ResultActions result) throws Exception {
		return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.refreshToken");
	}
}
