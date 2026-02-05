package com.skillmanagement.service;

import com.skillmanagement.model.*;
import com.skillmanagement.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
public class ExcelImportService {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final TeamRepository teamRepository;
    private final SkillScoreRepository skillScoreRepository;
    private final AssessmentSessionRepository sessionRepository;
    private final AssessmentCampaignRepository campaignRepository;

    public ExcelImportService(
            UserRepository userRepository,
            SkillRepository skillRepository,
            TeamRepository teamRepository,
            SkillScoreRepository skillScoreRepository,
            AssessmentSessionRepository sessionRepository,
            AssessmentCampaignRepository campaignRepository) {
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.teamRepository = teamRepository;
        this.skillScoreRepository = skillScoreRepository;
        this.sessionRepository = sessionRepository;
        this.campaignRepository = campaignRepository;
    }

    public Map<String, Object> importExcel(MultipartFile file) throws IOException {
        Map<String, Object> result = new HashMap<>();
        
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            
            // 1. Import Skills from "Skill domain" sheet
            int skillsImported = importSkills(workbook);
            result.put("skillsImported", skillsImported);
            
            // 2. Import Users from "Clustering" sheet
            int usersImported = importUsers(workbook);
            result.put("usersImported", usersImported);
            
            // 3. Import Skill Assessments from "ALL_Survey results" sheet
            int assessmentsImported = importAssessments(workbook);
            result.put("assessmentsImported", assessmentsImported);
            
            result.put("success", true);
            result.put("message", "Import erfolgreich abgeschlossen!");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Fehler beim Import: " + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    private int importSkills(Workbook workbook) {
        Sheet sheet = workbook.getSheet("Skill domain");
        if (sheet == null) return 0;
        
        int count = 0;
        Map<String, Skill> skillCache = new HashMap<>();
        
        // Skip header row
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            String domain = getCellValueAsString(row.getCell(0)); // Skill domain
            String skillName = getCellValueAsString(row.getCell(1)); // Skill name
            
            if (skillName == null || skillName.trim().isEmpty()) continue;
            
            // Check if skill already exists
            if (skillCache.containsKey(skillName)) continue;
            if (skillRepository.findByName(skillName).isPresent()) continue;
            
            // Map domain to SkillCategory
            SkillCategory category = mapDomainToCategory(domain);
            
            Skill skill = new Skill();
            skill.setName(skillName);
            skill.setDescription(domain != null ? domain : "Imported from Excel");
            skill.setCategory(category);
            
            skillRepository.save(skill);
            skillCache.put(skillName, skill);
            count++;
        }
        
        return count;
    }

    private int importUsers(Workbook workbook) {
        Sheet sheet = workbook.getSheet("Clustering");
        if (sheet == null) return 0;
        
        int count = 0;
        
        // Skip header row
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            String userId = getCellValueAsString(row.getCell(0)); // ID
            String department = getCellValueAsString(row.getCell(3)); // Department
            String country = getCellValueAsString(row.getCell(4)); // Country
            String jobRole = getCellValueAsString(row.getCell(11)); // Job role
            String jobTitle = getCellValueAsString(row.getCell(12)); // Job title
            
            if (userId == null || userId.trim().isEmpty()) continue;
            
            String email = "user" + userId + "@company.com";
            
            // Check if user exists
            if (userRepository.findByEmail(email).isPresent()) continue;
            
            // Find or create team
            Team team = findOrCreateTeam(department);
            
            User user = new User();
            user.setEmail(email);
            user.setName(jobTitle != null ? jobTitle : "User " + userId);
            user.setPassword("$2a$10$XYZ..."); // Encrypted "password"
            user.setRole(UserRole.EMPLOYEE);
            user.setTeam(team);
            
            userRepository.save(user);
            count++;
        }
        
        return count;
    }

    private int importAssessments(Workbook workbook) {
        Sheet sheet = workbook.getSheet("ALL_Survey results");
        if (sheet == null) return 0;
        
        int count = 0;
        
        // Get or create campaign
        AssessmentCampaign campaign = campaignRepository.findAll().stream()
                .findFirst()
                .orElseGet(() -> {
                    AssessmentCampaign c = new AssessmentCampaign();
                    c.setName("Excel Import 2025");
                    c.setDescription("Imported from Excel");
                    c.setStatus(CampaignStatus.ACTIVE);
                    return campaignRepository.save(c);
                });
        
        Map<String, AssessmentSession> sessionCache = new HashMap<>();
        
        // Skip header row
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            String userId = getCellValueAsString(row.getCell(0)); // ID
            String skillName = getCellValueAsString(row.getCell(2)); // Skill
            Double proficiency = getCellValueAsDouble(row.getCell(3)); // Proficiency (1-5)
            
            if (userId == null || skillName == null || proficiency == null) continue;
            
            String email = "user" + userId + "@company.com";
            
            // Find user and skill
            Optional<User> userOpt = userRepository.findByEmail(email);
            Optional<Skill> skillOpt = skillRepository.findByName(skillName);
            
            if (userOpt.isEmpty() || skillOpt.isEmpty()) continue;
            
            User user = userOpt.get();
            Skill skill = skillOpt.get();
            
            // Get or create session for this user
            String sessionKey = userId;
            AssessmentSession session = sessionCache.get(sessionKey);
            
            if (session == null) {
                session = new AssessmentSession();
                session.setUser(user);
                session.setCampaign(campaign);
                session.setStatus(SessionStatus.COMPLETED);
                session.setCurrentStep(3);
                session = sessionRepository.save(session);
                sessionCache.put(sessionKey, session);
            }
            
            // Create SkillScore
            SkillScore score = new SkillScore();
            score.setSession(session);
            score.setSkill(skill);
            score.setRawScore(proficiency);
            score.setCalibratedLevel(proficiency);
            score.setUncertaintyLower(Math.max(1.0, proficiency - 0.5));
            score.setUncertaintyUpper(Math.min(5.0, proficiency + 0.5));
            score.setConfidenceIndex(0.8);
            score.setExplanation("Imported from Excel survey data");
            
            skillScoreRepository.save(score);
            count++;
        }
        
        return count;
    }

    private Team findOrCreateTeam(String teamName) {
        if (teamName == null || teamName.trim().isEmpty()) {
            teamName = "General";
        }
        
        Optional<Team> existing = teamRepository.findByName(teamName);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        Team team = new Team();
        team.setName(teamName);
        team.setDescription("Team " + teamName);
        return teamRepository.save(team);
    }

    private SkillCategory mapDomainToCategory(String domain) {
        if (domain == null) return SkillCategory.TECHNICAL;
        
        domain = domain.toLowerCase();
        
        if (domain.contains("creative") || domain.contains("content")) {
            return SkillCategory.CREATIVE;
        } else if (domain.contains("client") || domain.contains("commercial") || domain.contains("leadership")) {
            return SkillCategory.LEADERSHIP;
        } else if (domain.contains("data") || domain.contains("analytics") || domain.contains("technical")) {
            return SkillCategory.TECHNICAL;
        } else if (domain.contains("communication") || domain.contains("collaboration")) {
            return SkillCategory.COMMUNICATION;
        } else if (domain.contains("project") || domain.contains("process")) {
            return SkillCategory.PROJECT_MANAGEMENT;
        }
        
        return SkillCategory.TECHNICAL;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            default:
                return null;
        }
    }

    private Double getCellValueAsDouble(Cell cell) {
        if (cell == null) return null;
        
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return cell.getNumericCellValue();
                case STRING:
                    return Double.parseDouble(cell.getStringCellValue());
                case FORMULA:
                    return cell.getNumericCellValue();
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
}