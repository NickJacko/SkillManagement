package com.skillmanagement.service;

import com.skillmanagement.dto.SkillOverviewDTO;
import com.skillmanagement.model.*;
import com.skillmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillsOverviewService {

    private final UserRepository userRepository;
    private final SkillScoreRepository scoreRepository;
    private final TeamRepository teamRepository;

    /**
     * Hole alle Job Subfamilies (= Team Names)
     */
    public List<String> getAllJobSubfamilies() {
        return teamRepository.findAll().stream()
                .map(Team::getName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Hole alle Job Roles (= User Names)
     */
    public List<String> getAllJobRoles() {
        return userRepository.findAll().stream()
                .map(User::getName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Hole alle Skill Clusters (= Skill Descriptions, da wir dort den Cluster speichern)
     */
    public List<String> getAllSkillClusters() {
        return scoreRepository.findAll().stream()
                .map(score -> score.getSkill().getDescription())
                .filter(desc -> desc != null && !desc.equals("Imported from Excel"))
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Hole Skills für ein bestimmtes Filter
     */
    public List<SkillOverviewDTO> getSkillsOverview(String jobSubfamily, String jobRole, String skillCluster) {
        System.out.println("🔍 Filter: JobSubfamily=" + jobSubfamily + ", JobRole=" + jobRole + ", SkillCluster=" + skillCluster);
        
        List<SkillOverviewDTO> results = new ArrayList<>();
        
        // Hole alle User die zum Filter passen
        List<User> users = userRepository.findAll().stream()
                .filter(u -> jobSubfamily == null || jobSubfamily.equals("all") || 
                            (u.getTeam() != null && jobSubfamily.equals(u.getTeam().getName())))
                .filter(u -> jobRole == null || jobRole.equals("all") || jobRole.equals(u.getName()))
                .collect(Collectors.toList());
        
        System.out.println("👥 Gefundene Users: " + users.size());
        
        // Für jeden User, hole deren Skills
        for (User user : users) {
            List<SkillScore> scores = scoreRepository.findLatestByUserId(user.getId());
            
            for (SkillScore score : scores) {
                String cluster = score.getSkill().getDescription();
                
                // Filter nach Skill Cluster
                if (skillCluster != null && !skillCluster.equals("all") && 
                    !skillCluster.equals(cluster)) {
                    continue;
                }
                
                // Parse Target aus Explanation
                Double target = parseTargetFromExplanation(score.getExplanation());
                
                SkillOverviewDTO dto = new SkillOverviewDTO(
                    user.getTeam() != null ? user.getTeam().getName() : "N/A",
                    user.getName(),
                    cluster,
                    score.getSkill().getName(),
                    score.getCalibratedLevel(),
                    target,
                    target != null ? (score.getCalibratedLevel() - target) : null
                );
                
                results.add(dto);
            }
        }
        
        System.out.println("📊 Skills gefunden: " + results.size());
        return results;
    }

    /**
     * Aggregiere Skills nach Job Role für Spider Chart
     */
    public Map<String, Object> getAggregatedSkillsForChart(String jobSubfamily, String jobRole, String skillCluster) {
        List<SkillOverviewDTO> allSkills = getSkillsOverview(jobSubfamily, jobRole, skillCluster);
        
        // Gruppiere nach Skill Name und berechne Durchschnitte
        Map<String, List<SkillOverviewDTO>> groupedBySkill = allSkills.stream()
                .collect(Collectors.groupingBy(SkillOverviewDTO::getSkillName));
        
        List<String> labels = new ArrayList<>();
        List<Double> currentLevels = new ArrayList<>();
        List<Double> targetLevels = new ArrayList<>();
        
        for (Map.Entry<String, List<SkillOverviewDTO>> entry : groupedBySkill.entrySet()) {
            String skillName = entry.getKey();
            List<SkillOverviewDTO> skillData = entry.getValue();
            
            double avgCurrent = skillData.stream()
                    .mapToDouble(SkillOverviewDTO::getCurrentProficiency)
                    .average()
                    .orElse(0.0);
            
            double avgTarget = skillData.stream()
                    .filter(s -> s.getTargetProficiency() != null)
                    .mapToDouble(SkillOverviewDTO::getTargetProficiency)
                    .average()
                    .orElse(0.0);
            
            labels.add(skillName);
            currentLevels.add(avgCurrent);
            targetLevels.add(avgTarget);
        }
        
        Map<String, Object> chartData = new HashMap<>();
        chartData.put("labels", labels);
        chartData.put("currentLevels", currentLevels);
        chartData.put("targetLevels", targetLevels);
        chartData.put("count", allSkills.size());
        
        return chartData;
    }

    /**
     * Parse Target Level aus der Explanation
     * Format: "• Target Level: 4.0"
     */
    private Double parseTargetFromExplanation(String explanation) {
        if (explanation == null) return null;
        
        try {
            String[] lines = explanation.split("\n");
            for (String line : lines) {
                if (line.contains("Target Level:")) {
                    String targetStr = line.split("Target Level:")[1].trim();
                    return Double.parseDouble(targetStr);
                }
            }
        } catch (Exception e) {
            // Ignore parsing errors
        }
        
        return null;
    }
}