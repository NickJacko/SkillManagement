package com.skillmanagement.service;

import com.skillmanagement.model.*;
import com.skillmanagement.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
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

    @Transactional
    public Map<String, Object> importExcel(MultipartFile file) throws IOException {
        System.out.println("📊 Excel Import gestartet");
        System.out.println("📄 Datei: " + file.getOriginalFilename());
        System.out.println("📏 Größe: " + file.getSize() + " bytes");
        
        Map<String, Object> result = new HashMap<>();
        
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            System.out.println("✅ Excel erfolgreich geöffnet");
            System.out.println("📄 Anzahl Sheets: " + workbook.getNumberOfSheets());
            
            // Liste alle Sheets auf
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                System.out.println("  Sheet " + i + ": '" + workbook.getSheetName(i) + "'");
            }
            
            // Nehme das ERSTE Sheet (egal wie es heißt)
            Sheet sheet = workbook.getSheetAt(0);
            System.out.println("\n📊 Verarbeite Sheet: " + sheet.getSheetName());
            System.out.println("📊 Anzahl Zeilen: " + sheet.getLastRowNum());
            
            int skillsImported = 0;
            int rolesImported = 0;
            int assessmentsImported = 0;
            
            // Cache für bereits erstellte Objekte
            Map<String, Skill> skillCache = new HashMap<>();
            Map<String, User> userCache = new HashMap<>();
            Map<String, AssessmentSession> sessionCache = new HashMap<>();
            
            // Get or create campaign
            AssessmentCampaign campaign = getCampaign();
            
            // Skip Header Row (Zeile 0)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    // Lese Daten aus deiner Excel-Struktur
                    String jobSubfamily = getCellValue(row, 0);
                    String jobRole = getCellValue(row, 1);
                    String skillCluster = getCellValue(row, 2);
                    String skillName = getCellValue(row, 3);
                    Double currentProf = getCellValueAsDouble(row, 4);
                    Double targetProf = getCellValueAsDouble(row, 5);
                    
                    // Validierung
                    if (skillName == null || skillName.trim().isEmpty()) {
                        System.out.println("⚠️ Zeile " + (i+1) + ": Kein Skill-Name, überspringe");
                        continue;
                    }
                    
                    if (jobRole == null || jobRole.trim().isEmpty()) {
                        System.out.println("⚠️ Zeile " + (i+1) + ": Keine Job Role, überspringe");
                        continue;
                    }
                    
                    // 1. SKILL ERSTELLEN (falls neu)
                    Skill skill = getOrCreateSkill(skillName, skillCluster, skillCache);
                    if (!skillCache.containsKey(skillName)) {
                        skillsImported++;
                        skillCache.put(skillName, skill);
                    }
                    
                    // 2. USER ERSTELLEN (für diese Job Role)
                    String userKey = jobRole;
                    User user = userCache.get(userKey);
                    if (user == null) {
                        user = getOrCreateUser(jobRole, jobSubfamily);
                        userCache.put(userKey, user);
                        rolesImported++;
                    }
                    
                    // 3. SESSION ERSTELLEN (falls noch nicht vorhanden)
                    String sessionKey = userKey;
                    AssessmentSession session = sessionCache.get(sessionKey);
                    if (session == null) {
                        session = createSession(user, campaign);
                        sessionCache.put(sessionKey, session);
                    }
                    
                    // 4. SKILL SCORE ERSTELLEN (nur wenn Current Proficiency vorhanden)
                    if (currentProf != null && currentProf > 0) {
                        boolean created = createSkillScore(session, skill, currentProf, targetProf, skillName, jobRole);
                        if (created) {
                            assessmentsImported++;
                        }
                    }
                    
                } catch (Exception e) {
                    System.err.println("❌ Fehler in Zeile " + (i+1) + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            System.out.println("\n=== IMPORT ABGESCHLOSSEN ===");
            System.out.println("✅ Skills: " + skillsImported);
            System.out.println("✅ Job Roles: " + rolesImported);
            System.out.println("✅ Skill Scores: " + assessmentsImported);
            
            result.put("success", true);
            result.put("message", "Import erfolgreich!");
            result.put("skillsImported", skillsImported);
            result.put("usersImported", rolesImported);
            result.put("assessmentsImported", assessmentsImported);
            
        } catch (Exception e) {
            System.err.println("❌ KRITISCHER FEHLER:");
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "Fehler: " + e.getMessage());
        }
        
        return result;
    }
    
    private Skill getOrCreateSkill(String skillName, String skillCluster, Map<String, Skill> cache) {
        Skill skill = cache.get(skillName);
        if (skill != null) {
            return skill;
        }
        
        // Suche in DB
        Optional<Skill> existing = skillRepository.findByName(skillName);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        // Erstelle neu
        Skill newSkill = new Skill();
        newSkill.setName(skillName);
        newSkill.setDescription(skillCluster != null ? skillCluster : "Imported from Excel");
        newSkill.setCategory(mapClusterToCategory(skillCluster));
        Skill saved = skillRepository.save(newSkill);
        System.out.println("✅ Skill erstellt: " + skillName);
        return saved;
    }
    
    private User getOrCreateUser(String jobRole, String jobSubfamily) {
        String email = jobRole.toLowerCase().replace(" ", "").replace("-", "") + "@company.com";
        
        Optional<User> existing = userRepository.findByEmail(email);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        Team team = findOrCreateTeam(jobSubfamily);
        
        User user = new User();
        user.setEmail(email);
        user.setName(jobRole);
        user.setPassword("$2a$10$dummypassword");
        user.setRole(UserRole.EMPLOYEE);
        user.setTeam(team);
        User saved = userRepository.save(user);
        System.out.println("✅ User erstellt: " + jobRole + " (" + email + ")");
        return saved;
    }
    
    private AssessmentSession createSession(User user, AssessmentCampaign campaign) {
        AssessmentSession session = new AssessmentSession();
        session.setUser(user);
        session.setCampaign(campaign);
        session.setStatus(SessionStatus.COMPLETED);
        session.setCurrentStep(3);
        session.setStartedAt(LocalDateTime.now().minusDays(1));
        session.setSubmittedAt(LocalDateTime.now());
        AssessmentSession saved = sessionRepository.save(session);
        System.out.println("✅ Session erstellt für: " + user.getName());
        return saved;
    }
    
    private boolean createSkillScore(AssessmentSession session, Skill skill, Double currentProf, 
                                    Double targetProf, String skillName, String jobRole) {
        // Prüfe ob Score schon existiert
        List<SkillScore> existingScores = skillScoreRepository.findBySessionId(session.getId());
        for (SkillScore existing : existingScores) {
            if (existing.getSkill().getId().equals(skill.getId())) {
                return false; // Schon vorhanden
            }
        }
        
        SkillScore score = new SkillScore();
        score.setSession(session);
        score.setSkill(skill);
        score.setRawScore(currentProf / 5.0);
        score.setCalibratedLevel(currentProf);
        score.setUncertaintyLower(Math.max(1.0, currentProf - 0.3));
        score.setUncertaintyUpper(Math.min(5.0, currentProf + 0.3));
        score.setConfidenceIndex(0.8);
        
        String explanation = String.format(
            "Level %.1f für %s\n" +
            "• Importiert aus Excel\n" +
            "• Target Level: %.1f\n" +
            "• Job Role: %s",
            currentProf, skillName,
            targetProf != null ? targetProf : 0.0,
            jobRole
        );
        score.setExplanation(explanation);
        
        skillScoreRepository.save(score);
        return true;
    }
    
    private AssessmentCampaign getCampaign() {
        List<AssessmentCampaign> campaigns = campaignRepository.findAll();
        for (AssessmentCampaign c : campaigns) {
            if (c.getStatus() == CampaignStatus.ACTIVE) {
                return c;
            }
        }
        
        // Erstelle neue Campaign
        AssessmentCampaign c = new AssessmentCampaign();
        c.setName("Excel Import 2026");
        c.setDescription("Imported from Excel");
        c.setStatus(CampaignStatus.ACTIVE);
        c.setStartDate(LocalDateTime.now());
        c.setEndDate(LocalDateTime.now().plusMonths(3));
        return campaignRepository.save(c);
    }
    
    private Team findOrCreateTeam(String teamName) {
        final String finalTeamName = (teamName == null || teamName.trim().isEmpty()) ? "General" : teamName;
        
        Optional<Team> existing = teamRepository.findByName(finalTeamName);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        Team team = new Team();
        team.setName(finalTeamName);
        team.setDescription("Team " + finalTeamName);
        return teamRepository.save(team);
    }
    
    private SkillCategory mapClusterToCategory(String cluster) {
        if (cluster == null) return SkillCategory.TECHNICAL;
        
        String lowerCluster = cluster.toLowerCase();
        
        if (lowerCluster.contains("data") || lowerCluster.contains("analytic")) {
            return SkillCategory.ANALYTICAL;
        } else if (lowerCluster.contains("business") || lowerCluster.contains("operation")) {
            return SkillCategory.BUSINESS;
        } else if (lowerCluster.contains("interpersonal") || lowerCluster.contains("communication")) {
            return SkillCategory.COMMUNICATION;
        } else if (lowerCluster.contains("leadership") || lowerCluster.contains("management")) {
            return SkillCategory.LEADERSHIP;
        } else if (lowerCluster.contains("creative")) {
            return SkillCategory.CREATIVE;
        } else if (lowerCluster.contains("project")) {
            return SkillCategory.PROJECT_MANAGEMENT;
        }
        
        return SkillCategory.TECHNICAL;
    }
    
    private String getCellValue(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex);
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
    
    private Double getCellValueAsDouble(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex);
        if (cell == null) return null;
        
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return cell.getNumericCellValue();
                case STRING:
                    String value = cell.getStringCellValue();
                    if (value == null || value.trim().isEmpty()) return null;
                    return Double.parseDouble(value.trim());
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