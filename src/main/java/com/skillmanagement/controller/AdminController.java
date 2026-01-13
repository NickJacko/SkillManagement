package com.skillmanagement.controller;

import com.skillmanagement.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/app/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final SkillRepository skillRepository;

    @GetMapping
    public String adminDashboard(Model model) {
        return "app/admin/dashboard";
    }

    @GetMapping("/skills")
    public String skills(Model model) {
        model.addAttribute("skills", skillRepository.findAll());
        return "app/admin/skills";
    }
}
