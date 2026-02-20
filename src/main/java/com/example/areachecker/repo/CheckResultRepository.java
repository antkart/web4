package com.example.areachecker.repo;

import com.example.areachecker.domain.CheckResult;
import com.example.areachecker.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CheckResultRepository extends JpaRepository<CheckResult, Long> {
    List<CheckResult> findAllByUserOrderByCreatedAtDesc(AppUser user);
}
