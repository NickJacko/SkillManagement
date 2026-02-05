package com.skillmanagement.controller;

import com.skillmanagement.service.ExcelImportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/app/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ExcelImportService excelImportService;

    public AdminController(ExcelImportService excelImportService) {
        this.excelImportService = excelImportService;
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
        
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Bitte wählen Sie eine Datei aus");
            return "redirect:/app/admin/import";
        }
        
        if (!file.getOriginalFilename().endsWith(".xlsx")) {
            redirectAttributes.addFlashAttribute("error", "Nur .xlsx Dateien werden unterstützt");
            return "redirect:/app/admin/import";
        }
        
        try {
            Map<String, Object> result = excelImportService.importExcel(file);
            
            if ((Boolean) result.get("success")) {
                redirectAttributes.addFlashAttribute("success", result.get("message"));
                redirectAttributes.addFlashAttribute("stats", result);
            } else {
                redirectAttributes.addFlashAttribute("error", result.get("message"));
            }
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Import fehlgeschlagen: " + e.getMessage());
            e.printStackTrace();
        }
        
        return "redirect:/app/admin/import";
    }
}