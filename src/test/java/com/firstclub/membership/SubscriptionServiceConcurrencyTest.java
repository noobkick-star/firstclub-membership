package com.firstclub.membership;

import com.firstclub.membership.domain.User;
import com.firstclub.membership.domain.enums.PlanType;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.dto.SubscriptionDtos.SubscribeRequest;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.service.SubscriptionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Hammers {@link SubscriptionService#subscribe} with concurrent requests for
 * the same user. Exactly one should succeed; the rest must fail. The invariant
 * verified is "at most one ACTIVE subscription per user", which the per-user
 * lock + transaction boundary is designed to guarantee.
 */
@SpringBootTest
class SubscriptionServiceConcurrencyTest {

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    void onlyOneSubscriptionSucceedsUnderConcurrency() throws InterruptedException {
        User user = userRepository.save(
                new User("Race Condition", "race@example.com", null));
        Long userId = user.getId();

        int threads = 16;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger failures = new AtomicInteger();

        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            tasks.add(() -> {
                startGate.await();
                try {
                    subscriptionService.subscribe(
                            new SubscribeRequest(userId, PlanType.MONTHLY, TierLevel.SILVER, false));
                    successes.incrementAndGet();
                } catch (RuntimeException ex) {
                    failures.incrementAndGet();
                }
                return null;
            });
        }

        List<Future<Void>> futures = new ArrayList<>();
        for (Callable<Void> task : tasks) {
            futures.add(pool.submit(task));
        }
        startGate.countDown(); // release all threads at once
        pool.shutdown();
        for (Future<Void> f : futures) {
            try {
                f.get();
            } catch (Exception ignored) {
                // assertions below cover the outcome
            }
        }

        assertThat(successes.get()).isEqualTo(1);
        assertThat(failures.get()).isEqualTo(threads - 1);

        long active = subscriptionRepository
                .findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(s -> s.getStatus() == SubscriptionStatus.ACTIVE)
                .count();
        assertThat(active).isEqualTo(1);
    }
}
