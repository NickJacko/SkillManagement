package com.skillmanagement.repository;

import com.skillmanagement.model.SkillScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillScoreRepository extends JpaRepository<SkillScore, Long> {
    List<SkillScore> findBySessionId(Long sessionId);

    @Query("SELECT s FROM SkillScore s WHERE s.session.user.id = :userId ORDER BY s.createdAt DESC")
    List<SkillScore> findLatestByUserId(Long userId);
}