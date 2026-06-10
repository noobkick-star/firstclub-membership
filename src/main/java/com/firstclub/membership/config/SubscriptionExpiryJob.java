package com.firstclub.membership.config;

import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.repository.SubscriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Periodically transitions ACTIVE subscriptions whose end date has passed to
 * EXPIRED. Runs hourly; the interval is deliberately coarse since expiry is not
 * time-critical. In a multi-instance deployment this would be guarded by a
 * scheduler lock (e.g. ShedLock) so only one node runs it.
 */
@Component
public class SubscriptionExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionExpiryJob.class);

    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionExpiryJob(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Scheduled(fixedDelayString = "PT1H")
    @Transactional
    public void expireOverdueSubscriptions() {
        List<Subscription> overdue = subscriptionRepository
                .findByStatusAndEndDateBefore(SubscriptionStatus.ACTIVE, Instant.now());
        if (overdue.isEmpty()) {
            return;
        }
        for (Subscription sub : overdue) {
            sub.setStatus(SubscriptionStatus.EXPIRED);
            sub.touch();
        }
        subscriptionRepository.saveAll(overdue);
        log.info("Expired {} overdue subscription(s)", overdue.size());
    }
}
