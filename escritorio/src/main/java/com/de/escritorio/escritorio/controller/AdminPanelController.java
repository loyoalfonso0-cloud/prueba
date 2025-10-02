package com.de.escritorio.escritorio.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/panel")
public class AdminPanelController {

    @GetMapping
    public ResponseEntity<?> get() {
        return ResponseEntity.ok().body(new Message("Panel admin OK"));
    }

    static class Message { public final String message; Message(String m){ this.message = m; } }
}
