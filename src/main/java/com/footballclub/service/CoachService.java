package com.footballclub.service;

import com.footballclub.dto.CoachForm;
import com.footballclub.entity.Coach;
import com.footballclub.exception.EntityNotFoundException;
import com.footballclub.repository.CoachRepository;
import com.footballclub.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Business logic for coaches. Assigning to a team is delegated to TeamService (one place for the rule). */
@Service
@Transactional(readOnly = true)
public class CoachService {

    private final CoachRepository coachRepository;
    private final TeamRepository teamRepository;
    private final TeamService teamService;

    public CoachService(CoachRepository coachRepository, TeamRepository teamRepository, TeamService teamService) {
        this.coachRepository = coachRepository;
        this.teamRepository = teamRepository;
        this.teamService = teamService;
    }

    public List<Coach> findAll() {
        return coachRepository.findAllByOrderByFullNameAsc();
    }

    public List<Coach> search(String name) {
        if (name == null || name.isBlank()) {
            return findAll();
        }
        return coachRepository.findByFullNameContainingIgnoreCaseOrderByFullNameAsc(name.trim());
    }

    public List<Coach> findUnassigned() {
        return coachRepository.findUnassigned();
    }

    public Coach findById(Long id) {
        return coachRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Coach", id));
    }

    @Transactional
    public Coach create(CoachForm form) {
        Coach coach = coachRepository.save(new Coach(form.getFullName(), form.getNationality(),
                form.getExperienceYears(), form.getPreferredFormation()));
        if (form.getTeamId() != null) {
            teamService.assignCoach(form.getTeamId(), coach.getId());
        }
        return coach;
    }

    @Transactional
    public Coach update(Long id, CoachForm form) {
        Coach coach = findById(id);
        coach.update(form.getFullName(), form.getNationality(), form.getExperienceYears(),
                form.getPreferredFormation());
        Long currentTeamId = coach.getTeam() != null ? coach.getTeam().getId() : null;
        if (form.getTeamId() == null) {
            if (currentTeamId != null) {
                teamService.assignCoach(currentTeamId, null);
            }
        } else if (!form.getTeamId().equals(currentTeamId)) {
            if (currentTeamId != null) {
                teamService.assignCoach(currentTeamId, null);
                teamRepository.flush(); // free the unique coach_id before giving it to the new team
            }
            teamService.assignCoach(form.getTeamId(), id);
        }
        return coach;
    }

    /** Removes the coach from his team; the coach stays in the database. */
    @Transactional
    public void unassign(Long coachId) {
        findById(coachId);
        teamRepository.findByCoachId(coachId).ifPresent(team -> team.setCoach(null));
    }

    @Transactional
    public void delete(Long id) {
        Coach coach = findById(id);
        teamRepository.findByCoachId(id).ifPresent(team -> team.setCoach(null));
        coachRepository.delete(coach);
    }
}
