package com.cricmax.analyzer;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SessionReportRepository {
    private final ConcurrentHashMap<UUID, SessionReport> reports = new ConcurrentHashMap<>();

    public SessionReport save(SessionReport report) {
        UUID id = report.getId() == null ? UUID.randomUUID() : report.getId();
        SessionReport stored = new SessionReport(
                id,
                report.getPlayerName(),
                report.getSwingPlane(),
                report.getBackliftAngle(),
                report.getHeadStability(),
                report.getCreatedAt() == null ? Instant.now() : report.getCreatedAt()
        );
        reports.put(id, stored);
        return stored;
    }

    public List<SessionReport> findAll() {
        return new ArrayList<>(reports.values());
    }

    public SessionReport findById(UUID id) {
        return reports.get(id);
    }
}
