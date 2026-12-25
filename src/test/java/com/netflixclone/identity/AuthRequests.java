package com.netflixclone.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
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

	/** Runs every task in its own thread and lets them all go at the same moment. */
	static <T> List<T> atOnce(List<Callable<T>> tasks) throws Exception {
		CountDownLatch ready = new CountDownLatch(tasks.size());
		CountDownLatch go = new CountDownLatch(1);
		try (ExecutorService threads = Executors.newFixedThreadPool(tasks.size())) {
			List<Future<T>> results = new ArrayList<>();
			for (Callable<T> task : tasks) {
				results.add(threads.submit(() -> {
					ready.countDown();
					go.await();
					return task.call();
				}));
			}
			ready.await();
			go.countDown();
			List<T> answers = new ArrayList<>();
			for (Future<T> result : results) {
				answers.add(result.get(30, TimeUnit.SECONDS));
			}
			return answers;
		}
	}
}
