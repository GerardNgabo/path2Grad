package rw.ac.auca.path2Grad.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Web controller for serving HTML pages
 */
@Controller
public class WebController {
    
    /**
     * Home page
     */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("title", "AUCA Path2Grad");
        model.addAttribute("description", "Track your academic progress and graduation readiness");
        return "index";
    }
    
    /**
     * Student lookup page
     */
    @GetMapping("/student")
    public String studentLookup(Model model) {
        model.addAttribute("title", "Student Transcript Lookup");
        return "student";
    }
    
    /**
     * Transcript analysis page
     */
    @GetMapping("/transcript/{studentId}")
    public String transcriptAnalysis(@PathVariable String studentId, Model model) {
        model.addAttribute("title", "Transcript Analysis");
        model.addAttribute("studentId", studentId);
        return "transcript";
    }
    
    /**
     * About page
     */
    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("title", "About AUCA Path2Grad");
        return "about";
    }
    
    /**
     * Help page
     */
    @GetMapping("/help")
    public String help(Model model) {
        model.addAttribute("title", "Help & FAQ");
        return "help";
    }
}
