package com.firstclub.membership.config;

import com.firstclub.membership.domain.MembershipPlan;
import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.domain.Order;
import com.firstclub.membership.domain.User;
import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.enums.PlanType;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.repository.MembershipPlanRepository;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.OrderRepository;
import com.firstclub.membership.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Configuration
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public DataInitializer(MembershipPlanRepository planRepository,
                           MembershipTierRepository tierRepository,
                           UserRepository userRepository,
                           OrderRepository orderRepository) {
        this.planRepository = planRepository;
        this.tierRepository = tierRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (planRepository.count() > 0) {
            log.info("Seed data already present; skipping initialization");
            return;
        }
        seedPlans();
        seedTiers();
        seedUsersAndOrders();
        log.info("Seed data initialized: {} plans, {} tiers, {} users",
                planRepository.count(), tierRepository.count(), userRepository.count());
    }

    private void seedPlans() {
        planRepository.saveAll(List.of(
                new MembershipPlan(PlanType.MONTHLY, "Monthly Membership", new BigDecimal("199.00")),
                new MembershipPlan(PlanType.QUARTERLY, "Quarterly Membership", new BigDecimal("499.00")),
                new MembershipPlan(PlanType.YEARLY, "Yearly Membership", new BigDecimal("1499.00"))
        ));
    }

    private void seedTiers() {
        // SILVER: baseline, everyone qualifies.
        MembershipTier silver = new MembershipTier(
                TierLevel.SILVER, "Silver", 0, BigDecimal.ZERO, null);
        silver.addBenefit(BenefitType.EXTRA_DISCOUNT_PERCENT, new BigDecimal("5"),
                "5% extra discount on selected categories");

        // GOLD: 3+ orders and 5000+ spend in the evaluation window.
        MembershipTier gold = new MembershipTier(
                TierLevel.GOLD, "Gold", 3, new BigDecimal("5000.00"), null);
        gold.addBenefit(BenefitType.FREE_DELIVERY, null, "Free delivery on eligible orders");
        gold.addBenefit(BenefitType.EXTRA_DISCOUNT_PERCENT, new BigDecimal("10"),
                "10% extra discount on selected categories");
        gold.addBenefit(BenefitType.EARLY_ACCESS_TO_SALES, null, "Early access to sales");

        // PLATINUM: 6+ orders and 15000+ spend in the evaluation window.
        MembershipTier platinum = new MembershipTier(
                TierLevel.PLATINUM, "Platinum", 6, new BigDecimal("15000.00"), null);
        platinum.addBenefit(BenefitType.FREE_DELIVERY, null, "Free delivery on all orders");
        platinum.addBenefit(BenefitType.EXTRA_DISCOUNT_PERCENT, new BigDecimal("15"),
                "15% extra discount on all items");
        platinum.addBenefit(BenefitType.EARLY_ACCESS_TO_SALES, null, "Early access to sales");
        platinum.addBenefit(BenefitType.EXCLUSIVE_DEALS, null, "Access to exclusive deals");
        platinum.addBenefit(BenefitType.PRIORITY_SUPPORT, null, "Priority customer support");

        tierRepository.saveAll(List.of(silver, gold, platinum));
    }

    private void seedUsersAndOrders() {
        // Alice: no orders -> qualifies for Silver only.
        userRepository.save(new User("Alice Baseline", "alice@example.com", null));

        // Bob: 3 orders totalling 6,000 -> qualifies for Gold.
        User bob = userRepository.save(new User("Bob Gold", "bob@example.com", null));
        placeOrders(bob, 3, new BigDecimal("2000.00"));

        // Carol: 6 orders totalling 18,000 -> qualifies for Platinum.
        User carol = userRepository.save(new User("Carol Platinum", "carol@example.com", null));
        placeOrders(carol, 6, new BigDecimal("3000.00"));

        // Dave: an EMPLOYEE-cohort user, useful for demoing cohort-gated tiers.
        userRepository.save(new User("Dave Employee", "dave@example.com", "EMPLOYEE"));
    }

    private void placeOrders(User user, int count, BigDecimal amount) {
        Instant now = Instant.now();
        for (int i = 0; i < count; i++) {
            orderRepository.save(new Order(user, amount, now));
        }
    }
}
