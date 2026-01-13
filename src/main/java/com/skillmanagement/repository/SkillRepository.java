package com.skillmanagement.repository;

import com.skillmanagement.model.Skill;
import com.skillmanagement.model.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByCategory(SkillCategory category);
}