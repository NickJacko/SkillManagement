package com.skillmanagement.service;

import com.skillmanagement.model.*;
import com.skillmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ScoringService {

    private final ResponseItemRepository responseRepository;
    private final SkillScoreRepository scoreRepository;
    private final SkillRepository skillRepository;
    private final SJTContentService sjtContentService;

    @Transactional
    public void processSessionScores(Long sessionId) {
        // Hole alle Antworten für diese Session
        List<ResponseItem> responses = responseRepository.findBySessionId(sessionId);

        if (responses.isEmpty()) {
            return;
        }

        AssessmentSession session = responses.get(0).getSession();

        // Berechne Scores für jedes Skill
        // Für MVP: Wir mappen SJT-Fragen zu Skills
        Map<Long, List<ResponseItem>> responsesBySkill = groupResponsesBySkill(responses);

        responsesBySkill.forEach((skillId, skillResponses) -> {
            Skill skill = skillRepository.findById(skillId).orElse(null);
            if (skill != null) {
                SkillScore score = calculateSkillScore(session, skill, skillResponses);
                scoreRepository.save(score);
            }
        });
    }

    private Map<Long, List<ResponseItem>> groupResponsesBySkill(List<ResponseItem> responses) {
        Map<Long, List<ResponseItem>> grouped = new HashMap<>();

        // MVP: Simple Mapping von SJT-Items zu Skills
        // Item 1,2,3 → Teamwork (Skill ID 5)
        // Item 4,5,6 → Problem Solving (Skill ID 7)
        // Item 7,8,9 → Communication (Skill ID 4)
        // Item 10 → Leadership (Skill ID 6)

        for (ResponseItem response : responses) {
            Long skillId = mapItemToSkill(response.getItemId());
            grouped.computeIfAbsent(skillId, k -> new ArrayList<>()).add(response);
        }

        return grouped;
    }

    private Long mapItemToSkill(Integer itemId) {
        // MVP: Hardcoded Mapping (später aus DB)
        if (itemId >= 1 && itemId <= 3) return 5L; // Teamwork
        if (itemId >= 4 && itemId <= 6) return 7L; // Problem Solving
        if (itemId >= 7 && itemId <= 9) return 4L; // Communication
        if (itemId == 10) return 6L; // Leadership
        return 4L; // Default: Communication
    }

    private SkillScore calculateSkillScore(AssessmentSession session, Skill skill,
                                           List<ResponseItem> responses) {

        // 1. Raw Score berechnen (Prozent richtig)
        double rawScore = calculateRawScore(responses);

        // 2. Confidence Index
        double confidenceIndex = calculateConfidenceIndex(responses);

        // 3. Konsistenz
        double consistency = calculateConsistency(responses);

        // 4. Kalibrierung
        double calibratedLevel = calibrateLevel(rawScore, confidenceIndex, consistency);

        // 5. Unsicherheit
        double uncertainty = calculateUncertainty(consistency, responses.size());

        // 6. Erklärung generieren
        String explanation = generateExplanation(rawScore, confidenceIndex, consistency,
                responses.size(), calibratedLevel);

        SkillScore score = new SkillScore();
        score.setSession(session);
        score.setSkill(skill);
        score.setRawScore(rawScore);
        score.setCalibratedLevel(calibratedLevel);
        score.setConfidenceIndex(confidenceIndex);
        score.setUncertaintyLower(Math.max(1.0, calibratedLevel - uncertainty));
        score.setUncertaintyUpper(Math.min(5.0, calibratedLevel + uncertainty));
        score.setExplanation(explanation);

        return score;
    }

    private double calculateRawScore(List<ResponseItem> responses) {
        int correct = 0;
        for (ResponseItem response : responses) {
            String correctAnswer = sjtContentService.getCorrectAnswer(response.getItemId());
            if (correctAnswer != null && correctAnswer.equals(response.getAnswer())) {
                correct++;
            }
        }
        return responses.isEmpty() ? 0.0 : (double) correct / responses.size();
    }

    private double calculateConfidenceIndex(List<ResponseItem> responses) {
        return responses.stream()
                .filter(r -> r.getConfidence() != null)
                .mapToDouble(r -> r.getConfidence() / 100.0)
                .average()
                .orElse(0.5);
    }

    private double calculateConsistency(List<ResponseItem> responses) {
        // Vereinfachte Konsistenz: Varianz der Confidence-Werte
        if (responses.size() < 2) return 1.0;

        double avgConfidence = calculateConfidenceIndex(responses) * 100;
        double variance = responses.stream()
                .filter(r -> r.getConfidence() != null)
                .mapToDouble(r -> Math.pow(r.getConfidence() - avgConfidence, 2))
                .average()
                .orElse(0.0);

        // Niedrige Varianz = hohe Konsistenz
        double stdDev = Math.sqrt(variance);
        return Math.max(0.0, 1.0 - (stdDev / 100.0));
    }

    private double calibrateLevel(double rawScore, double confidenceIndex, double consistency) {
        // Basis: Raw Score → Level (0-1 → 1-5)
        double baseLevel = 1.0 + (rawScore * 4.0);

        // Overconfidence Penalty
        if (confidenceIndex > rawScore + 0.2) {
            baseLevel -= 0.3;
        }

        // Underconfidence Bonus (Impostor-Syndrom)
        if (confidenceIndex < rawScore - 0.2 && rawScore > 0.7) {
            baseLevel += 0.2;
        }

        // Konsistenz-Adjustierung
        if (consistency < 0.6) {
            baseLevel -= 0.2;
        }

        // Clamp zwischen 1.0 und 5.0
        return Math.max(1.0, Math.min(5.0, baseLevel));
    }

    private double calculateUncertainty(double consistency, int sampleSize) {
        double baseUncertainty = 0.5;

        // Mehr Daten = weniger Unsicherheit
        if (sampleSize > 5) baseUncertainty -= 0.1;
        if (sampleSize > 10) baseUncertainty -= 0.1;

        // Niedrige Konsistenz = mehr Unsicherheit
        if (consistency < 0.7) {
            baseUncertainty += 0.3;
        }

        return Math.max(0.1, Math.min(1.0, baseUncertainty));
    }

    private String generateExplanation(double rawScore, double confidenceIndex,
                                       double consistency, int sampleSize, double level) {
        StringBuilder explanation = new StringBuilder();

        explanation.append(String.format("Level %.1f basierend auf:\n", level));
        explanation.append(String.format("• Performance: %.0f%% der Antworten korrekt\n", rawScore * 100));
        explanation.append(String.format("• Confidence: %.0f%% durchschnittliches Selbstvertrauen\n",
                confidenceIndex * 100));
        explanation.append(String.format("• Konsistenz: %s\n",
                consistency > 0.7 ? "Hoch" : "Mittel"));
        explanation.append(String.format("• Datenbasis: %d Antworten\n", sampleSize));

        // Spezielle Hinweise
        if (confidenceIndex > rawScore + 0.2) {
            explanation.append("\n⚠️ Hinweis: Leichte Selbstüberschätzung erkannt");
        }
        if (confidenceIndex < rawScore - 0.2 && rawScore > 0.7) {
            explanation.append("\n💡 Hinweis: Verstecktes Talent - Sie unterschätzen sich!");
        }

        return explanation.toString();
    }
}