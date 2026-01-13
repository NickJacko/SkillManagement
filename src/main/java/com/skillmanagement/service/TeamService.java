package com.skillmanagement.service;

import com.skillmanagement.dto.TeamSkillAggregationDTO;
import com.skillmanagement.model.Skill;
import com.skillmanagement.model.Team;
import com.skillmanagement.model.User;
import com.skillmanagement.repository.SkillRepository;
import com.skillmanagement.repository.SkillScoreRepository;
import com.skillmanagement.repository.TeamRepository;
import com.skillmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final SkillScoreRepository scoreRepository;
    private final SkillRepository skillRepository;

    public List<TeamSkillAggregationDTO> getTeamSkillAggregation(Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        List<User> teamMembers = userRepository.findByTeamId(teamId);
        List<Skill> allSkills = skillRepository.findAll();

        List<TeamSkillAggregationDTO> aggregations = new ArrayList<>();

        for (Skill skill : allSkills) {
            List<Double> levels = new ArrayList<>();

            // Sammle alle Skill-Levels der Team-Mitglieder
            for (User member : teamMembers) {
                var scores = scoreRepository.findLatestByUserId(member.getId());
                scores.stream()
                        .filter(score -> score.getSkill().getId().equals(skill.getId()))
                        .findFirst()
                        .ifPresent(score -> levels.add(score.getCalibratedLevel()));
            }

            if (!levels.isEmpty()) {
                double avg = levels.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                double min = levels.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
                double max = levels.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);

                TeamSkillAggregationDTO dto = new TeamSkillAggregationDTO(
                        skill.getId(),
                        skill.getName(),
                        skill.getCategory().toString(),
                        avg,
                        min,
                        max,
                        levels.size(),
                        4.0 // Target Level (später aus RoleProfile)
                );

                aggregations.add(dto);
            }
        }

        return aggregations;
    }

    public Team getTeamByManagerId(Long managerId) {
        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
        return manager.getTeam();
    }

    public int getTeamSize(Long teamId) {
        return userRepository.findByTeamId(teamId).size();
    }

    public Map<String, Object> getTeamStatistics(Long teamId) {
        List<TeamSkillAggregationDTO> aggregations = getTeamSkillAggregation(teamId);

        Map<String, Object> stats = new HashMap<>();

        if (!aggregations.isEmpty()) {
            double overallAvg = aggregations.stream()
                    .mapToDouble(TeamSkillAggregationDTO::getAvgLevel)
                    .average()
                    .orElse(0.0);

            long gapsCount = aggregations.stream()
                    .filter(agg -> agg.getAvgLevel() < agg.getTargetLevel())
                    .count();

            stats.put("overallAvg", overallAvg);
            stats.put("skillsAssessed", aggregations.size());
            stats.put("skillGaps", gapsCount);
        } else {
            stats.put("overallAvg", 0.0);
            stats.put("skillsAssessed", 0);
            stats.put("skillGaps", 0);
        }

        return stats;
    }
}