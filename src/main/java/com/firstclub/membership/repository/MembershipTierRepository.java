package com.firstclub.membership.repository;

import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.domain.enums.TierLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MembershipTierRepository extends JpaRepository<MembershipTier, Long> {

    Optional<MembershipTier> findByLevel(TierLevel level);

    /** Fetch tiers with their benefits eagerly to map outside the session safely. */
    @Query("select distinct t from MembershipTier t left join fetch t.benefits order by t.level")
    List<MembershipTier> findAllWithBenefits();
}
