package com.netflixclone;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Starts requests together, for tests of race conditions. */
public final class Race {

	private Race() {
	}

	/** Runs every task in its own thread and lets them all go at the same moment. */
	public static <T> List<T> atOnce(List<Callable<T>> tasks) throws Exception {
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
