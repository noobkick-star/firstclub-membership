package com.firstclub.membership.support;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Provides a per-user mutual-exclusion lock so that the "check there is no
 * active subscription, then create one" sequence is atomic across threads in
 * this JVM. Locks are interned per key, so concurrent callers for the same user
 * contend on the same {@link Lock} while different users proceed in parallel.
 *
 * <p>Scope note: this guards a single instance. In a horizontally-scaled
 * deployment the same guarantee would be enforced with a distributed lock
 * (e.g. Redisson / a DB advisory lock) plus a unique constraint as the durable
 * backstop. The application-level lock here is the in-process equivalent.
 */
@Component
public class UserLockRegistry {

    private final ConcurrentHashMap<Long, Lock> locks = new ConcurrentHashMap<>();

    public Lock lockFor(Long userId) {
        return locks.computeIfAbsent(userId, id -> new ReentrantLock());
    }
}
