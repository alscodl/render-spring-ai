package com.example.renderspringai;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
public class HomeController {

    private final GroqMenuService groqMenuService;

    public HomeController(GroqMenuService groqMenuService) {
        this.groqMenuService = groqMenuService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping(value = "/api/menu/recommend", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, String>> recommend(@RequestBody Map<String, String> preferences) {
        String recommendation = groqMenuService.recommend(preferences);
        return ResponseEntity.ok(Map.of("recommendation", recommendation));
    }
}
