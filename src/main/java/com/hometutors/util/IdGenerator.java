package com.hometutors.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe source of increasing numeric ids, starting at 1.
 */
public final class IdGenerator {

    private final AtomicLong lastIssued = new AtomicLong();

    public long next() {
        return lastIssued.incrementAndGet();
    }

    /**
     * Makes sure future ids are greater than an id that was already used,
     * so an entity saved with an explicit id is never overwritten by a new one.
     */
    public void advancePast(long usedId) {
        lastIssued.accumulateAndGet(usedId, Math::max);
    }
}
