package com.skillmanagement.config;

import com.skillmanagement.model.*;
import com.skillmanagement.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TeamRepository teamRepository;
    private final SkillRepository skillRepository;
    private final AssessmentCampaignRepository campaignRepository;
    private final UserRepository userRepository;
    private final AssessmentSessionRepository sessionRepository;
    private final ResponseItemRepository responseRepository;
    private final SkillScoreRepository scoreRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            TeamRepository teamRepository,
            SkillRepository skillRepository,
            AssessmentCampaignRepository campaignRepository,
            UserRepository userRepository,
            AssessmentSessionRepository sessionRepository,
            ResponseItemRepository responseRepository,
            SkillScoreRepository scoreRepository,
            PasswordEncoder passwordEncoder) {
        this.teamRepository = teamRepository;
        this.skillRepository = skillRepository;
        this.campaignRepository = campaignRepository;
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.responseRepository = responseRepository;
        this.scoreRepository = scoreRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        System.out.println("🚀 Starte Daten-Initialisierung...");

        // Teams erstellen
        Team engineering = new Team(null, "Engineering Team", "Software Development");
        Team sales = new Team(null, "Sales Team", "Business Development");
        teamRepository.saveAll(Arrays.asList(engineering, sales));
        System.out.println("✅ Teams erstellt");

        // Skills erstellen - MIT KORREKTEN ENUMS!
        Skill java = new Skill(null, "Java Programming", "Object-oriented programming with Java", SkillCategory.TECHNICAL);
        skillRepository.save(java);
        
        Skill systemDesign = new Skill(null, "System Design", "Architecture and design patterns", SkillCategory.TECHNICAL);
        skillRepository.save(systemDesign);
        
        Skill cloud = new Skill(null, "Cloud (AWS)", "Cloud infrastructure and services", SkillCategory.TECHNICAL);
        skillRepository.save(cloud);
        
        Skill communication = new Skill(null, "Kommunikation", "Effective communication skills", SkillCategory.COMMUNICATION);
        skillRepository.save(communication);
        
        Skill teamwork = new Skill(null, "Teamwork", "Collaboration and team dynamics", SkillCategory.COMMUNICATION);
        skillRepository.save(teamwork);
        
        Skill leadership = new Skill(null, "Leadership", "Leading and motivating teams", SkillCategory.LEADERSHIP);
        skillRepository.save(leadership);
        
        Skill problemSolving = new Skill(null, "Problem Solving", "Analytical and creative problem solving", SkillCategory.ANALYTICAL);
        skillRepository.save(problemSolving);
        
        Skill projectManagement = new Skill(null, "Project Management", "Planning and executing projects", SkillCategory.PROJECT_MANAGEMENT);
        skillRepository.save(projectManagement);
        
        Skill dataAnalysis = new Skill(null, "Data Analysis", "Working with data and analytics", SkillCategory.ANALYTICAL);
        skillRepository.save(dataAnalysis);
        
        Skill customerOrientation = new Skill(null, "Customer Orientation", "Understanding and serving customers", SkillCategory.BUSINESS);
        skillRepository.save(customerOrientation);
        
        System.out.println("✅ Skills erstellt");

        // Demo Assessment-Kampagne erstellen
        AssessmentCampaign campaign = new AssessmentCampaign();
        campaign.setName("Q1 2026 Skill Assessment");
        campaign.setDescription("Quarterly skill assessment for all teams");
        campaign.setStatus(CampaignStatus.ACTIVE);
        campaign.setStartDate(LocalDateTime.now().minusDays(7));
        campaign.setEndDate(LocalDateTime.now().plusDays(23));
        campaignRepository.save(campaign);
        System.out.println("✅ Kampagne erstellt");

        // User erstellen - MIT KORREKTEN ROLE ENUMS!
        User employee1 = createUser("employee1", "Max Mustermann", UserRole.EMPLOYEE, engineering);
        User employee2 = createUser("employee2", "Lisa Müller", UserRole.EMPLOYEE, engineering);
        User employee3 = createUser("employee3", "Tom Schmidt", UserRole.EMPLOYEE, engineering);
        User employee4 = createUser("employee4", "Sarah Weber", UserRole.EMPLOYEE, engineering);
        User manager = createUser("manager1", "Anna Schmidt", UserRole.MANAGER, engineering);
        User admin = createUser("admin1", "Thomas Weber", UserRole.ADMIN, sales);
        System.out.println("✅ 6 Benutzer erstellt");

        // Demo-Daten: Erstelle abgeschlossene Assessments für Engineering Team
        createDemoAssessment(employee1, campaign, java, systemDesign, cloud, communication,
                teamwork, problemSolving, 3.5, 3.2, 2.8, 4.0, 4.2, 3.8);
        createDemoAssessment(employee2, campaign, java, systemDesign, cloud, communication,
                teamwork, problemSolving, 4.2, 3.8, 3.5, 4.3, 3.9, 4.0);
        createDemoAssessment(employee3, campaign, java, systemDesign, cloud, communication,
                teamwork, problemSolving, 2.8, 2.5, 2.2, 3.5, 3.8, 3.2);
        createDemoAssessment(employee4, campaign, java, systemDesign, cloud, communication,
                teamwork, problemSolving, 3.8, 3.5, 3.2, 3.8, 4.5, 3.9);

        System.out.println("✅ Demo-Assessments erstellt");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("🎉 Initialisierung abgeschlossen!");
        System.out.println("");
        System.out.println("👥 Login-Daten:");
        System.out.println("   📧 employee1 / password (Max Mustermann) - Hat Assessment");
        System.out.println("   📧 employee2 / password (Lisa Müller) - Hat Assessment");
        System.out.println("   📧 employee3 / password (Tom Schmidt) - Hat Assessment");
        System.out.println("   📧 employee4 / password (Sarah Weber) - Hat Assessment");
        System.out.println("   📧 manager1 / password (Anna Schmidt) - MANAGER");
        System.out.println("   📧 admin1 / password (Thomas Weber) - ADMIN");
        System.out.println("");
        System.out.println("📊 Engineering Team: 4 Mitglieder mit vollständigen Skill-Profilen");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private User createUser(String email, String name, UserRole role, Team team) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPassword(passwordEncoder.encode("password"));
        user.setRole(role);
        user.setTeam(team);
        return userRepository.save(user);
    }

    private void createDemoAssessment(User user, AssessmentCampaign campaign,
                                      Skill java, Skill systemDesign, Skill cloud,
                                      Skill communication, Skill teamwork, Skill problemSolving,
                                      double javaLevel, double designLevel, double cloudLevel,
                                      double commLevel, double teamLevel, double problemLevel) {

        // Session erstellen
        AssessmentSession session = new AssessmentSession();
        session.setUser(user);
        session.setCampaign(campaign);
        session.setStatus(SessionStatus.COMPLETED);
        session.setStartedAt(LocalDateTime.now().minusDays(3));
        session.setSubmittedAt(LocalDateTime.now().minusDays(3).plusMinutes(25));
        session.setCurrentStep(2);
        sessionRepository.save(session);

        // Dummy-Responses erstellen (10 SJT Items)
        Random random = new Random();
        for (int i = 1; i <= 10; i++) {
            ResponseItem response = new ResponseItem();
            response.setSession(session);
            response.setModuleType(ModuleType.SJT);
            response.setItemId(i);
            response.setAnswer(String.valueOf((char)('A' + random.nextInt(4))));
            response.setConfidence(60 + random.nextInt(40));
            responseRepository.save(response);
        }

        // Skill-Scores erstellen
        createSkillScore(session, java, javaLevel);
        createSkillScore(session, systemDesign, designLevel);
        createSkillScore(session, cloud, cloudLevel);
        createSkillScore(session, communication, commLevel);
        createSkillScore(session, teamwork, teamLevel);
        createSkillScore(session, problemSolving, problemLevel);
    }

    private void createSkillScore(AssessmentSession session, Skill skill, double level) {
        SkillScore score = new SkillScore();
        score.setSession(session);
        score.setSkill(skill);
        score.setRawScore(level / 5.0);
        score.setCalibratedLevel(level);
        score.setUncertaintyLower(Math.max(1.0, level - 0.3));
        score.setUncertaintyUpper(Math.min(5.0, level + 0.3));
        score.setConfidenceIndex(0.7 + (Math.random() * 0.2));

        String explanation = String.format(
                "Level %.1f basierend auf:\n" +
                        "• Performance: %.0f%% der Antworten korrekt\n" +
                        "• Confidence: %.0f%% durchschnittliches Selbstvertrauen\n" +
                        "• Konsistenz: Hoch\n" +
                        "• Datenbasis: 10 Antworten",
                level,
                (level / 5.0) * 100,
                score.getConfidenceIndex() * 100
        );
        score.setExplanation(explanation);

        scoreRepository.save(score);
    }
}