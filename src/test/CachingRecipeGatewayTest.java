package test;

import data_access.CachingRecipeGateway;
import entity.Recipe;
import use_case.recipe.RecipeGateway;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Offline checks: no network, real pantry file, or sleeps are needed. */
public final class CachingRecipeGatewayTest {

    private static int checks;

    public static void main(String[] args) throws Exception {
        MutableClock clock = new MutableClock();
        AtomicInteger calls = new AtomicInteger();
        RecipeGateway source = id -> {
            calls.incrementAndGet();
            return new Recipe(id, "Recipe " + id, List.of());
        };
        CachingRecipeGateway cache = new CachingRecipeGateway(
                source, 2, Duration.ofMinutes(10), clock);

        Recipe first = cache.findById(" 1 ");
        expect(cache.findById("1") == first && calls.get() == 1,
                "Repeated and trimmed IDs share a cached recipe");
        clock.advance(Duration.ofMinutes(9));
        expect(cache.findById("1") == first && calls.get() == 1,
                "Entry remains valid before expiry");
        clock.advance(Duration.ofMinutes(1));
        expect(cache.findById("1") != first && calls.get() == 2,
                "Entry reloads exactly at expiry");

        cache.findById("2");
        cache.findById("1");
        cache.findById("3");
        int before = calls.get();
        cache.findById("1");
        expect(calls.get() == before, "Recently used entry is retained");
        cache.findById("2");
        expect(calls.get() == before + 1, "Least recently used entry is evicted");

        AtomicInteger missingCalls = new AtomicInteger();
        CachingRecipeGateway missing = new CachingRecipeGateway(id -> {
            missingCalls.incrementAndGet();
            return null;
        });
        expect(missing.findById("missing") == null
                && missing.findById("missing") == null
                && missingCalls.get() == 2, "Missing recipes are not cached");

        AtomicInteger attempts = new AtomicInteger();
        IllegalStateException failure = new IllegalStateException("API unavailable");
        CachingRecipeGateway recovering = new CachingRecipeGateway(id -> {
            if (attempts.incrementAndGet() == 1) {
                throw failure;
            }
            return first;
        });
        try {
            recovering.findById("1");
            throw new AssertionError("Expected API failure");
        } catch (IllegalStateException exception) {
            expect(exception == failure, "Original failure propagates unchanged");
        }
        expect(recovering.findById("1") == first && attempts.get() == 2,
                "Failed request is retried");
        recovering.findById("1");
        expect(attempts.get() == 2, "Successful retry is cached");

        for (String id : new String[] {null, "", "  "}) {
            expectInvalid(() -> cache.findById(id));
        }
        expectInvalid(() -> new CachingRecipeGateway(source, 0,
                Duration.ofMinutes(1), clock));
        expectInvalid(() -> new CachingRecipeGateway(source, 1,
                Duration.ZERO, clock));
        expectInvalid(() -> new CachingRecipeGateway(source, 1,
                Duration.ofSeconds(-1), clock));
        concurrentRequestsShareOneLoad(first);
        System.out.println("PASS: " + checks + " caching proxy checks");
    }

    private static void concurrentRequestsShareOneLoad(Recipe recipe)
            throws Exception {
        AtomicInteger calls = new AtomicInteger();
        CountDownLatch ready = new CountDownLatch(4);
        CountDownLatch start = new CountDownLatch(1);
        CachingRecipeGateway cache = new CachingRecipeGateway(id -> {
            calls.incrementAndGet();
            return recipe;
        });
        ExecutorService workers = Executors.newFixedThreadPool(4);
        try {
            List<Future<Recipe>> results = new ArrayList<>();
            for (int index = 0; index < 4; index++) {
                results.add(workers.submit(() -> {
                    ready.countDown();
                    if (!start.await(5, TimeUnit.SECONDS)) {
                        throw new AssertionError("Concurrent start timed out");
                    }
                    return cache.findById("1");
                }));
            }
            if (!ready.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("Workers did not become ready");
            }
            start.countDown();
            for (Future<Recipe> result : results) {
                expect(result.get(5, TimeUnit.SECONDS) == recipe,
                        "Concurrent caller receives the recipe");
            }
            expect(calls.get() == 1, "Concurrent callers share one load");
        } finally {
            start.countDown();
            workers.shutdownNow();
        }
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected invalid argument rejection");
        } catch (IllegalArgumentException expected) {
            checks++;
        }
    }

    private static void expect(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        checks++;
    }

    private static final class MutableClock extends Clock {
        private Instant current = Instant.parse("2026-01-01T00:00:00Z");

        private void advance(Duration duration) {
            current = current.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(current, zone);
        }

        @Override
        public Instant instant() {
            return current;
        }
    }
}
