package com.skillmanagement.controller;

import com.skillmanagement.service.ExcelImportService;
import com.skillmanagement.service.SkillsOverviewService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/app/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ExcelImportService excelImportService;
    private final SkillsOverviewService skillsOverviewService;

    public AdminController(ExcelImportService excelImportService, 
                          SkillsOverviewService skillsOverviewService) {
        this.excelImportService = excelImportService;
        this.skillsOverviewService = skillsOverviewService;
    }

    @GetMapping
    public String adminDashboard(Model model) {
        return "app/admin/dashboard";
    }

    @GetMapping("/import")
    public String importPage(Model model) {
        return "app/admin/import";
    }

    @PostMapping("/import/excel")
    public String uploadExcel(
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {
        
        System.out.println("=== EXCEL IMPORT GESTARTET ===");
        System.out.println("Dateiname: " + file.getOriginalFilename());
        System.out.println("Dateigröße: " + file.getSize() + " bytes");
        
        if (file.isEmpty()) {
            System.out.println("❌ Fehler: Datei ist leer");
            redirectAttributes.addFlashAttribute("error", "Bitte wählen Sie eine Datei aus");
            return "redirect:/app/admin/import";
        }
        
        if (!file.getOriginalFilename().endsWith(".xlsx")) {
            System.out.println("❌ Fehler: Falsches Dateiformat");
            redirectAttributes.addFlashAttribute("error", "Nur .xlsx Dateien werden unterstützt");
            return "redirect:/app/admin/import";
        }
        
        if (file.getSize() > 10 * 1024 * 1024) {
            System.out.println("❌ Fehler: Datei zu groß");
            redirectAttributes.addFlashAttribute("error", "Datei ist zu groß (max 10MB)");
            return "redirect:/app/admin/import";
        }
        
        try {
            System.out.println("⏳ Starte Import-Verarbeitung...");
            long startTime = System.currentTimeMillis();
            
            Map<String, Object> result = excelImportService.importExcel(file);
            
            long duration = System.currentTimeMillis() - startTime;
            System.out.println("✅ Import abgeschlossen in " + duration + "ms");
            
            if ((Boolean) result.get("success")) {
                System.out.println("✅ " + result.get("message"));
                System.out.println("   Skills: " + result.get("skillsImported"));
                System.out.println("   Users: " + result.get("usersImported"));
                System.out.println("   Assessments: " + result.get("assessmentsImported"));
                
                redirectAttributes.addFlashAttribute("success", result.get("message"));
                redirectAttributes.addFlashAttribute("stats", result);
            } else {
                System.out.println("⚠️ Import mit Warnung: " + result.get("message"));
                redirectAttributes.addFlashAttribute("error", result.get("message"));
            }
            
        } catch (Exception e) {
            System.out.println("❌ FEHLER beim Import:");
            e.printStackTrace();
            
            String errorMsg = "Import fehlgeschlagen: " + e.getMessage();
            System.out.println("❌ " + errorMsg);
            
            redirectAttributes.addFlashAttribute("error", errorMsg);
        }
        
        System.out.println("=== EXCEL IMPORT BEENDET ===\n");
        return "redirect:/app/admin/import";
    }

    /**
     * NEU: Skills Overview Seite
     */
    @GetMapping("/skills")
    public String skillsOverview(
            @RequestParam(required = false, defaultValue = "all") String jobSubfamily,
            @RequestParam(required = false, defaultValue = "all") String jobRole,
            @RequestParam(required = false, defaultValue = "all") String skillCluster,
            Model model) {
        
        System.out.println("📊 Skills Overview aufgerufen");
        System.out.println("   Filters: " + jobSubfamily + " / " + jobRole + " / " + skillCluster);
        
        // Hole Filter-Optionen
        List<String> jobSubfamilies = skillsOverviewService.getAllJobSubfamilies();
        List<String> jobRoles = skillsOverviewService.getAllJobRoles();
        List<String> skillClusters = skillsOverviewService.getAllSkillClusters();
        
        // Hole gefilterte Skills
        String subfamily = "all".equals(jobSubfamily) ? null : jobSubfamily;
        String role = "all".equals(jobRole) ? null : jobRole;
        String cluster = "all".equals(skillCluster) ? null : skillCluster;
        
        List<com.skillmanagement.dto.SkillOverviewDTO> skills = 
            skillsOverviewService.getSkillsOverview(subfamily, role, cluster);
        
        // Hole Chart Data
        Map<String, Object> chartData = 
            skillsOverviewService.getAggregatedSkillsForChart(subfamily, role, cluster);
        
        model.addAttribute("jobSubfamilies", jobSubfamilies);
        model.addAttribute("jobRoles", jobRoles);
        model.addAttribute("skillClusters", skillClusters);
        model.addAttribute("selectedJobSubfamily", jobSubfamily);
        model.addAttribute("selectedJobRole", jobRole);
        model.addAttribute("selectedSkillCluster", skillCluster);
        model.addAttribute("skills", skills);
        model.addAttribute("chartData", chartData);
        model.addAttribute("hasData", !skills.isEmpty());
        
        System.out.println("✅ Skills Overview: " + skills.size() + " Skills gefunden");
        
        return "app/admin/skills";
    }
}