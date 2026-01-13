package com.skillmanagement.service;

import com.skillmanagement.model.*;
import com.skillmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AssessmentService {

    private final AssessmentCampaignRepository campaignRepository;
    private final AssessmentSessionRepository sessionRepository;
    private final ResponseItemRepository responseRepository;
    private final UserRepository userRepository;

    public List<AssessmentCampaign> getActiveCampaigns() {
        return campaignRepository.findByStatus(CampaignStatus.ACTIVE);
    }

    @Transactional
    public AssessmentSession startSession(Long userId, Long campaignId) {

        // Prüfe ob bereits eine Session existiert
        Optional<AssessmentSession> existing = sessionRepository
                .findByUserIdAndCampaignIdAndStatus(userId, campaignId, SessionStatus.IN_PROGRESS);

        if (existing.isPresent()) {
            AssessmentSession existingSession = existing.get();
            return existingSession;
        }

        // Lade User und Campaign
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        AssessmentCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found: " + campaignId));


        // Neue Session erstellen
        AssessmentSession session = new AssessmentSession();
        session.setUser(user);
        session.setCampaign(campaign);
        session.setStatus(SessionStatus.IN_PROGRESS);
        session.setCurrentStep(1);
        session.setStartedAt(LocalDateTime.now());

        // Speichern und FLUSH (wichtig für ID-Generierung!)
        AssessmentSession saved = sessionRepository.saveAndFlush(session);


        return saved;
    }

    @Transactional
    public void saveResponse(Long sessionId, ModuleType moduleType, Integer itemId,
                             String answer, Integer confidence) {
        AssessmentSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        ResponseItem response = new ResponseItem();
        response.setSession(session);
        response.setModuleType(moduleType);
        response.setItemId(itemId);
        response.setAnswer(answer);
        response.setConfidence(confidence);

        responseRepository.save(response);
    }

    @Transactional
    public void completeSession(Long sessionId) {
        AssessmentSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        session.setStatus(SessionStatus.COMPLETED);
        session.setSubmittedAt(java.time.LocalDateTime.now());
        sessionRepository.save(session);
    }

    public List<ResponseItem> getResponses(Long sessionId, ModuleType moduleType) {
        return responseRepository.findBySessionIdAndModuleType(sessionId, moduleType);
    }

    public AssessmentSession getSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
    }
}