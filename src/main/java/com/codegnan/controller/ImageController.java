package com.codegnan.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.codegnan.service.TextToImageService;

@Controller
public class ImageController {
    
    private final TextToImageService service;

    public ImageController(TextToImageService service) {
        this.service = service;
    }
    
    @GetMapping("/")
    public String home() {
        return "index";
    }
    
    @PostMapping("/generate")
    public String generate(
            @RequestParam("prompt") String prompt,
            @RequestParam("orientation") String orientation,
            Model model) {
        
        String imageBase64 = service.generateImage(prompt, orientation);

        model.addAttribute("prompt", prompt);
        model.addAttribute("orientation", orientation);
        model.addAttribute("baseImage64", imageBase64); // FIXED

        return "index";
    }
}
