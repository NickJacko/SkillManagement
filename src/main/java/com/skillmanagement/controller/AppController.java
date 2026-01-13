package com.skillmanagement.controller;

import com.skillmanagement.repository.UserRepository;
import com.skillmanagement.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/app")
@RequiredArgsConstructor
public class AppController {

    private final ProfileService profileService;
    private final UserRepository userRepository;

    @GetMapping
    public String dashboard(Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        boolean isManager = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_MANAGER"));

        if (isAdmin) {
            return "redirect:/app/admin";
        } else if (isManager) {
            return "redirect:/app/team";
        } else {
            return "redirect:/app/profile";
        }
    }

    @GetMapping("/profile")
    public String profile(Model model, Authentication authentication) {
        var user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        var skillProfile = profileService.getUserProfile(user.getId());

        model.addAttribute("username", user.getName());
        model.addAttribute("skillProfiles", skillProfile); // Geändert!
        model.addAttribute("hasData", !skillProfile.isEmpty());

        return "app/profile";
    }
}