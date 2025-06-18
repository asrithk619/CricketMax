package com.cricmax.analyzer.strategy;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api")
public class StrategyController {
    private final JdbcTemplate db;

    public StrategyController(JdbcTemplate db) {
        this.db = db;
    }

    public record Candidate(@NotBlank String bowler, @NotNull @Min(0) @Max(4) Integer oversRemaining) {}
    public record Context(@NotBlank String batter, @Min(1) @Max(20) int over, String previousBowler,
                          @NotNull @Size(max = 11) List<@NotNull @Valid Candidate> candidates) {}
    public record Matchup(String batter, String bowler, int ballsFaced, int runs, int dismissals,
                          int legalBalls, Double dotBallRate) {}
    public record Pick(String bowler, int oversRemaining, Double economy, int sampleBalls, String reason) {}

    @GetMapping("/matchups")
    public Matchup matchup(@RequestParam @NotBlank String batter, @RequestParam @NotBlank String bowler) {
        return db.queryForObject("""
            SELECT count(*) FILTER (WHERE ball_faced) AS faced, coalesce(sum(bat_runs), 0) AS runs,
                   count(*) FILTER (WHERE dismissal) AS outs, count(*) FILTER (WHERE legal) AS balls,
                   (avg(dot::int) FILTER (WHERE legal))::float8 AS dot_rate
            FROM deliveries WHERE batter = ? AND bowler = ?
            """, (rs, row) -> new Matchup(batter, bowler, rs.getInt("faced"), rs.getInt("runs"),
                    rs.getInt("outs"), rs.getInt("balls"), rs.getObject("dot_rate", Double.class)),
                batter, bowler);
    }

    @PostMapping("/strategy/next-bowler")
    public List<Pick> recommend(@Valid @RequestBody Context context) {
        int start = context.over <= 6 ? 1 : context.over <= 15 ? 7 : 16;
        int end = start == 1 ? 6 : start == 7 ? 15 : 20;
        String phase = start == 1 ? "powerplay" : start == 7 ? "middle overs" : "death overs";
        record Stats(int balls, double economy) {}
        Map<String, Stats> stats = new HashMap<>();
        db.query("""
            SELECT bowler, count(*) FILTER (WHERE legal) AS balls,
                   sum(charged_runs) * 6.0 / count(*) FILTER (WHERE legal) AS economy
            FROM deliveries WHERE over_number BETWEEN ? AND ? GROUP BY bowler
            HAVING count(*) FILTER (WHERE legal) > 0
            """, rs -> { stats.put(rs.getString("bowler"), new Stats(rs.getInt("balls"), rs.getDouble("economy"))); },
                start, end);

        var seen = new HashSet<String>();
        var picks = new ArrayList<Pick>();
        for (Candidate c : context.candidates) {
            if (!seen.add(c.bowler)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate bowler");
            }
            if (c.oversRemaining == 0 || c.bowler.equals(context.previousBowler)) continue;
            Stats s = stats.get(c.bowler);
            String reason = s == null ? "No recorded deliveries in the " + phase :
                    String.format(Locale.ROOT, "%.2f runs per over across %d legal balls in the %s",
                            s.economy, s.balls, phase);
            picks.add(new Pick(c.bowler, c.oversRemaining, s == null ? null : s.economy,
                    s == null ? 0 : s.balls, reason));
        }
        picks.sort(Comparator.comparing(Pick::economy, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Comparator.comparingInt(Pick::sampleBalls).reversed()).thenComparing(Pick::bowler));
        return picks.stream().limit(3).toList();
    }
}
