package com.footballclub.repository;

import com.footballclub.entity.Coach;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CoachRepository extends JpaRepository<Coach, Long> {

    List<Coach> findAllByOrderByFullNameAsc();

    /** Coaches that do not manage any team yet. */
    @Query("SELECT c FROM Coach c WHERE NOT EXISTS (SELECT t FROM Team t WHERE t.coach = c) ORDER BY c.fullName")
    List<Coach> findUnassigned();

    List<Coach> findByFullNameContainingIgnoreCaseOrderByFullNameAsc(String name);
}
