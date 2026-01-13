package com.skillmanagement.controller;

import com.skillmanagement.dto.TeamSkillAggregationDTO;
import com.skillmanagement.model.Team;
import com.skillmanagement.model.User;
import com.skillmanagement.repository.UserRepository;
import com.skillmanagement.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/app/team")
@PreAuthorize("hasRole('MANAGER')")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;
    private final UserRepository userRepository;

    @GetMapping
    public String teamOverview(Model model, Authentication auth) {
        User manager = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        Team team = manager.getTeam();

        if (team == null) {
            model.addAttribute("hasTeam", false);
            return "app/team";
        }

        List<TeamSkillAggregationDTO> skillAggregations = teamService.getTeamSkillAggregation(team.getId());
        Map<String, Object> statistics = teamService.getTeamStatistics(team.getId());
        int teamSize = teamService.getTeamSize(team.getId());

        model.addAttribute("hasTeam", true);
        model.addAttribute("team", team);
        model.addAttribute("teamSize", teamSize);
        model.addAttribute("skillAggregations", skillAggregations);
        model.addAttribute("statistics", statistics);
        model.addAttribute("managerName", manager.getName());

        return "app/team";
    }
}