package com.skillmanagement.controller;

import com.skillmanagement.dto.SJTResponseForm;
import com.skillmanagement.dto.ForcedChoiceResponseForm;
import com.skillmanagement.model.*;
import com.skillmanagement.repository.UserRepository;
import com.skillmanagement.service.*;
import com.skillmanagement.service.SJTContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/app/assessment")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final SJTContentService sjtContentService;
    private final ForcedChoiceContentService forcedChoiceContentService;
    private final MicroTaskContentService microTaskContentService;
    private final ScoringService scoringService;
    private final UserRepository userRepository;

    @GetMapping
    public String assessmentOverview(Model model, Authentication auth) {
        List<AssessmentCampaign> campaigns = assessmentService.getActiveCampaigns();
        model.addAttribute("campaigns", campaigns);

        User user = getCurrentUser(auth);
        model.addAttribute("user", user);

        return "app/assessment/overview";
    }

    @PostMapping("/start/{campaignId}")
    public String startAssessment(@PathVariable Long campaignId, Authentication auth) {

        User user = getCurrentUser(auth);

        AssessmentSession session = assessmentService.startSession(user.getId(), campaignId);

        // WICHTIG: Session nochmal laden um sicherzustellen, dass ID gesetzt ist
        session = assessmentService.getSession(session.getId());


        return "redirect:/app/assessment/sjt/" + session.getId();
    }

    @GetMapping("/sjt/{sessionId}")
    public String sjtModule(@PathVariable Long sessionId, Model model) {


        AssessmentSession session = assessmentService.getSession(sessionId);



        model.addAttribute("session", session);
        model.addAttribute("items", sjtContentService.getSJTItems());

        return "app/assessment/sjt";
    }

    @PostMapping("/sjt/submit")
    public String submitSJT(@ModelAttribute SJTResponseForm form) {
        System.out.println("=== SJT SUBMIT DEBUG ===");
        System.out.println("SessionId received: " + form.getSessionId());
        System.out.println("Answers: " + form.getAnswers());
        System.out.println("Confidences: " + form.getConfidences());

        if (form.getSessionId() == null) {
            throw new RuntimeException("SessionId is NULL! Form data not bound correctly.");
        }

        // Speichere alle Antworten
        form.getAnswers().forEach((itemId, answer) -> {
            Integer confidence = form.getConfidences().get(itemId);
            System.out.println("Saving: ItemId=" + itemId + ", Answer=" + answer + ", Confidence=" + confidence);
            assessmentService.saveResponse(
                    form.getSessionId(),
                    ModuleType.SJT,
                    itemId,
                    answer,
                    confidence
            );
        });

        // ERSTMAL DIREKT ZU PROCESSING (ohne Forced Choice)
        return "redirect:/app/assessment/processing/" + form.getSessionId();
    }

    @GetMapping("/forcedchoice/{sessionId}")
    public String forcedChoiceModule(@PathVariable Long sessionId, Model model) {
        AssessmentSession session = assessmentService.getSession(sessionId);
        model.addAttribute("session", session);
        model.addAttribute("items", forcedChoiceContentService.getForcedChoiceItems());
        model.addAttribute("currentStep", 2);
        model.addAttribute("totalSteps", 3);
        return "app/assessment/forcedchoice";
    }

    @PostMapping("/forcedchoice/submit")
    public String submitForcedChoice(@ModelAttribute ForcedChoiceResponseForm form) {
        // Speichere "MOST" Antworten
        form.getMostAnswers().forEach((itemId, answer) -> {
            assessmentService.saveResponse(
                    form.getSessionId(),
                    ModuleType.FORCED_CHOICE,
                    itemId,
                    "MOST:" + answer,
                    null
            );
        });

        // Speichere "LEAST" Antworten
        form.getLeastAnswers().forEach((itemId, answer) -> {
            assessmentService.saveResponse(
                    form.getSessionId(),
                    ModuleType.FORCED_CHOICE,
                    itemId,
                    "LEAST:" + answer,
                    null
            );
        });

        return "redirect:/app/assessment/microtask/" + form.getSessionId();
    }

    @GetMapping("/microtask/{sessionId}")
    public String microTaskModule(@PathVariable Long sessionId, Model model) {
        AssessmentSession session = assessmentService.getSession(sessionId);
        model.addAttribute("session", session);
        model.addAttribute("items", microTaskContentService.getMicroTaskItems());
        model.addAttribute("currentStep", 3);
        model.addAttribute("totalSteps", 3);
        return "app/assessment/microtask";
    }

    @PostMapping("/microtask/submit")
    public String submitMicroTask(@ModelAttribute SJTResponseForm form) {
        form.getAnswers().forEach((itemId, answer) -> {
            assessmentService.saveResponse(
                    form.getSessionId(),
                    ModuleType.MICRO_TASK,
                    itemId,
                    answer,
                    null
            );
        });

        return "redirect:/app/assessment/processing/" + form.getSessionId();
    }

    @GetMapping("/processing/{sessionId}")
    public String processing(@PathVariable Long sessionId, Model model) {
        AssessmentSession session = assessmentService.getSession(sessionId);
        model.addAttribute("session", session);

        // Scoring durchführen
        scoringService.processSessionScores(sessionId);

        // Session als abgeschlossen markieren
        assessmentService.completeSession(sessionId);

        return "app/assessment/processing";
    }

    @GetMapping("/complete/{sessionId}")
    public String complete(@PathVariable Long sessionId) {
        return "redirect:/app/profile?completed=true";
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found: " + auth.getName()));
    }
}