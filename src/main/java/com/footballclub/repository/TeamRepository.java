package com.footballclub.repository;

import com.footballclub.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findAllByOrderByNameAsc();

    Optional<Team> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    Optional<Team> findByCoachId(Long coachId);

    Optional<Team> findByStadiumId(Long stadiumId);

    List<Team> findByNameContainingIgnoreCaseOrCountryContainingIgnoreCaseOrderByNameAsc(String name, String country);
}
