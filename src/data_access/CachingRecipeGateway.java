package data_access;

import entity.Recipe;
import use_case.recipe.RecipeGateway;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Caching Proxy for recipe details. Clients use the same RecipeGateway contract
 * as the real API gateway; only successful, non-null recipes are cached.
 */
public final class CachingRecipeGateway implements RecipeGateway {

    private static final int DEFAULT_CAPACITY = 100;
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);

    private final RecipeGateway delegate;
    private final int capacity;
    private final Duration timeToLive;
    private final Clock clock;
    private final Map<String, CacheEntry> cache =
            new LinkedHashMap<>(16, 0.75f, true);

    public CachingRecipeGateway(RecipeGateway delegate) {
        this(delegate, DEFAULT_CAPACITY, DEFAULT_TTL, Clock.systemUTC());
    }

    /** Allows deterministic expiry checks and configurable cache limits. */
    public CachingRecipeGateway(RecipeGateway delegate, int capacity,
                                Duration timeToLive, Clock clock) {
        this.delegate = Objects.requireNonNull(delegate, "Gateway is required.");
        this.timeToLive = Objects.requireNonNull(timeToLive, "TTL is required.");
        this.clock = Objects.requireNonNull(clock, "Clock is required.");
        if (capacity <= 0 || timeToLive.isNegative() || timeToLive.isZero()) {
            throw new IllegalArgumentException("Capacity and TTL must be positive.");
        }
        this.capacity = capacity;
    }

    /**
     * Serializes lookups so concurrent callers cannot duplicate an API request.
     * Call from a background task, as with the underlying network gateway.
     * Failures propagate unchanged and are never stored in the cache.
     */
    @Override
    public synchronized Recipe findById(String recipeId) {
        if (recipeId == null || recipeId.isBlank()) {
            throw new IllegalArgumentException("Recipe ID is required.");
        }
        String key = recipeId.trim();
        Instant now = clock.instant();
        cache.entrySet().removeIf(entry ->
                !now.isBefore(entry.getValue().expiresAt));

        CacheEntry cached = cache.get(key);
        if (cached != null) {
            return cached.recipe;
        }

        Recipe recipe = delegate.findById(key);
        if (recipe != null) {
            cache.put(key, new CacheEntry(
                    recipe, clock.instant().plus(timeToLive)));
            if (cache.size() > capacity) {
                String oldestKey = cache.keySet().iterator().next();
                cache.remove(oldestKey);
            }
        }
        return recipe;
    }

    private static final class CacheEntry {
        private final Recipe recipe;
        private final Instant expiresAt;

        private CacheEntry(Recipe recipe, Instant expiresAt) {
            this.recipe = recipe;
            this.expiresAt = expiresAt;
        }
    }
}
