package com.skillmanagement.repository;

import com.skillmanagement.model.AssessmentSession;
import com.skillmanagement.model.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssessmentSessionRepository extends JpaRepository<AssessmentSession, Long> {
    Optional<AssessmentSession> findByUserIdAndCampaignIdAndStatus(
            Long userId,
            Long campaignId,
            SessionStatus status
    );

    // saveAndFlush ist bereits von JpaRepository geerbt
}