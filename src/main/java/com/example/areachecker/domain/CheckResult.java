package com.example.areachecker.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "check_results")
public class CheckResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser user;

    @Column(nullable = false)
    private double x;

    @Column(nullable = false)
    private double y;

    @Column(nullable = false)
    private double r;

    @Column(nullable = false)
    private boolean hit;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private long execTimeMicros;

    protected CheckResult() {}

    public CheckResult(AppUser user, double x, double y, double r, boolean hit, Instant createdAt, long execTimeMicros) {
        this.user = user;
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.createdAt = createdAt;
        this.execTimeMicros = execTimeMicros;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getR() { return r; }
    public boolean isHit() { return hit; }
    public Instant getCreatedAt() { return createdAt; }
    public long getExecTimeMicros() { return execTimeMicros; }
}
