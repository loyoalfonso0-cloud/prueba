package com.de.escritorio.escritorio.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/caja/panel")
public class CajaPanelController {

    @GetMapping
    public ResponseEntity<?> get() {
        return ResponseEntity.ok().body(new Message("Panel caja OK"));
    }

    static class Message { public final String message; Message(String m){ this.message = m; } }
}
