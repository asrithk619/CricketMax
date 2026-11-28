package com.cricmax.analyzer;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
public class SessionReportController {
    private final SessionReportRepository repository;

    public SessionReportController(SessionReportRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<SessionReport> listReports() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionReport> getReport(@PathVariable UUID id) {
        SessionReport report = repository.findById(id);
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(report);
    }

    @PostMapping
    public ResponseEntity<SessionReport> createReport(@RequestBody SessionReport report) {
        SessionReport stored = repository.save(report);
        return ResponseEntity.status(HttpStatus.CREATED).body(stored);
    }
}
