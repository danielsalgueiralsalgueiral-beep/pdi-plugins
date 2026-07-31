package com.hitachivantara.pool;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Design Pool pattern to implement a pool of Objects.
 * Thread-safe implementation using ConcurrentHashMap for improved performance over Hashtable.
 *
 * @param <T> The type of objects to pool
 * @author <a href="mailto:danielsalgueiral.salgueiral@hitachivantara.com">dsalgueiral</a>
 * @since 1.0.0
 */
public abstract class ReusablePool<T> {
    private static final Logger LOGGER = Logger.getLogger(ReusablePool.class.getName());

    private final long expirationTime;
    private final ConcurrentHashMap<T, Long> locked;
    private final ConcurrentHashMap<T, Long> unlocked;
    private final Object lock = new Object();

    /**
     * Main constructor with default expiration time of 60 seconds
     */
    public ReusablePool() {
        this(60000); // 60 seconds
    }

    /**
     * Constructor with configurable expiration time
     * @param expirationTime the expiration time in milliseconds
     */
    public ReusablePool(long expirationTime) {
        if (expirationTime <= 0) {
            throw new IllegalArgumentException("Expiration time must be greater than 0");
        }
        this.expirationTime = expirationTime;
        this.locked = new ConcurrentHashMap<>();
        this.unlocked = new ConcurrentHashMap<>();
    }

    /**
     * Factory method to create new pool objects
     * @return a new instance of T
     */
    protected abstract T createObject();

    /**
     * Validates if a pooled object is still valid for use
     * @param object the object to validate
     * @return true if valid, false otherwise
     */
    public abstract boolean validateObject(T object);

    /**
     * Handles cleanup of expired or invalid objects
     * @param object the object to expire and cleanup
     */
    public abstract void expiredObject(T object);

    /**
     * Gets an instance from the pool. Either returns a valid unlocked object
     * or creates a new one if none are available.
     *
     * @return a valid instance of T
     */
    public T getInstance() {
        synchronized (lock) {
            long now = System.currentTimeMillis();
            T object;

            // Try to find a valid unlocked object
            Iterator<Map.Entry<T, Long>> iterator = unlocked.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<T, Long> entry = iterator.next();
                object = entry.getKey();
                long lastUsed = entry.getValue();

                // Check if object has expired
                if ((now - lastUsed) > expirationTime) {
                    iterator.remove();
                    try {
                        expiredObject(object);
                    } catch (Exception e) {
                        LOGGER.log(Level.WARNING, "Error expiring object: " + e.getMessage(), e);
                    }
                } else if (validateObject(object)) {
                    // Found a valid object, move it to locked
                    iterator.remove();
                    locked.put(object, now);
                    return object;
                } else {
                    // Object failed validation, remove and expire it
                    iterator.remove();
                    try {
                        expiredObject(object);
                    } catch (Exception e) {
                        LOGGER.log(Level.WARNING, "Error expiring invalid object: " + e.getMessage(), e);
                    }
                }
            }

            // No valid objects available, create a new one
            object = createObject();
            if (object != null) {
                locked.put(object, now);
                return object;
            } else {
                LOGGER.log(Level.SEVERE, "Failed to create a new pool object");
                return null;
            }
        }
    }

    /**
     * Releases an object back to the pool for reuse
     * @param object the object to release
     */
    public void releaseObject(T object) {
        if (object == null) {
            LOGGER.log(Level.WARNING, "Attempted to release null object");
            return;
        }

        synchronized (lock) {
            locked.remove(object);
            unlocked.put(object, System.currentTimeMillis());
        }
    }

    /**
     * Closes and cleanup all objects in the pool (both locked and unlocked)
     */
    public void closeAllObjects() {
        synchronized (lock) {
            // Close unlocked objects
            unlocked.forEach((object, timestamp) -> {
                try {
                    expiredObject(object);
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Error closing unlocked object: " + e.getMessage(), e);
                }
            });
            unlocked.clear();

            // Close locked objects
            locked.forEach((object, timestamp) -> {
                try {
                    expiredObject(object);
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Error closing locked object: " + e.getMessage(), e);
                }
            });
            locked.clear();
        }
    }

    /**
     * Gets the current size of the pool (both locked and unlocked objects)
     * @return total number of objects in the pool
     */
    public int getPoolSize() {
        return locked.size() + unlocked.size();
    }

    /**
     * Gets the number of locked objects currently in use
     * @return number of locked objects
     */
    public int getLockedCount() {
        return locked.size();
    }

    /**
     * Gets the number of unlocked objects available for reuse
     * @return number of unlocked objects
     */
    public int getUnlockedCount() {
        return unlocked.size();
    }
}