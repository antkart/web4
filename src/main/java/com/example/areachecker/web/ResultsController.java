package com.example.areachecker.web;

import com.example.areachecker.domain.*;
import com.example.areachecker.repo.*;
import com.example.areachecker.service.HitService;
import com.example.areachecker.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/results")
public class ResultsController {

    private final UserRepository users;
    private final CheckResultRepository results;
    private final HitService hitService;

    public ResultsController(UserRepository users, CheckResultRepository results, HitService hitService) {
        this.users = users;
        this.results = results;
        this.hitService = hitService;
    }

    @GetMapping
    public List<CheckResultDto> history(Authentication auth) {
        AppUser user = users.findByUsername(auth.getName()).orElseThrow();
        return results.findAllByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toDto)
                .toList();
    }


    @PostMapping
    public CheckResultDto checkFromForm(@RequestBody @Valid PointRequest req, Authentication auth) {
        return doCheck(req, auth, true);
    }


    @PostMapping("/graph")
    public CheckResultDto checkFromGraph(@RequestBody @Valid PointRequest req, Authentication auth) {
        return doCheck(req, auth, false);
    }

    private CheckResultDto doCheck(PointRequest req, Authentication auth, boolean strictXY) {
        double x = req.x();
        double y = req.y();
        double r = req.r();

        if (strictXY) hitService.validateForm(x, y, r);
        else hitService.validateGraph(x, y, r);

        long t0 = System.nanoTime();
        boolean hit = hitService.isHit(x, y, r);
        long t1 = System.nanoTime();
        long micros = (t1 - t0) / 1000;

        AppUser user = users.findByUsername(auth.getName()).orElseThrow();
        CheckResult saved = results.save(new CheckResult(user, x, y, r, hit, Instant.now(), micros));

        return toDto(saved);
    }

    private CheckResultDto toDto(CheckResult r) {
        return new CheckResultDto(
                r.getId(), r.getX(), r.getY(), r.getR(), r.isHit(), r.getCreatedAt(), r.getExecTimeMicros()
        );
    }
}
