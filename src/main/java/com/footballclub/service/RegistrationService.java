package com.footballclub.service;

import com.footballclub.dto.ApprovalForm;
import com.footballclub.dto.RegistrationForm;
import com.footballclub.entity.*;
import com.footballclub.exception.DuplicateEntityException;
import com.footballclub.exception.EntityNotFoundException;
import com.footballclub.repository.PlayerRepository;
import com.footballclub.repository.RegistrationRepository;
import com.footballclub.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Registration requests: submitted by visitors, approved or rejected by the admin. */
@Service
@Transactional(readOnly = true)
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;

    public RegistrationService(RegistrationRepository registrationRepository, PlayerRepository playerRepository,
                               TeamRepository teamRepository) {
        this.registrationRepository = registrationRepository;
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
    }

    public List<RegistrationRequest> findAll() {
        return registrationRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<RegistrationRequest> findByStatus(RegistrationStatus status) {
        return status == null ? findAll() : registrationRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public RegistrationRequest findById(Long id) {
        return registrationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Registration request", id));
    }

    public long countPending() {
        return registrationRepository.countByStatus(RegistrationStatus.PENDING);
    }

    /** Saves a request from the public form. One pending request per email address. */
    @Transactional
    public RegistrationRequest submit(RegistrationForm form) {
        String email = form.getEmail().trim();
        if (registrationRepository.existsByEmailIgnoreCaseAndStatus(email, RegistrationStatus.PENDING)) {
            throw new DuplicateEntityException("A request with this email is already waiting for review");
        }
        RegistrationRequest request = new RegistrationRequest(form.getFullName(), form.getAge(),
                form.getPosition(), email, form.getPhone(), form.getMessage());
        return registrationRepository.save(request);
    }

    /**
     * Approves a request: a new player of the requested position is created
     * (optionally in a team) and linked to the request. All in one transaction.
     */
    @Transactional
    public RegistrationRequest approve(Long id, ApprovalForm form) {
        RegistrationRequest request = findById(id);
        request.ensurePending(); // a request can be approved only once
        Team team = null;
        if (form.getTeamId() != null) {
            team = teamRepository.findById(form.getTeamId())
                    .orElseThrow(() -> new EntityNotFoundException("Team", form.getTeamId()));
            if (playerRepository.existsByTeamIdAndJerseyNumber(team.getId(), form.getJerseyNumber())) {
                throw new DuplicateEntityException("Jersey number " + form.getJerseyNumber()
                        + " is already taken at " + team.getName());
            }
        }
        FootballPlayer player = PlayerFactory.create(request.getPosition(), request.getFullName(), request.getAge(),
                form.getNationality(), form.getJerseyNumber(), form.getMarketValue(), PlayerStatistics.empty());
        if (request.getMessage() != null) {
            player.setBiography(request.getMessage());
        }
        if (team != null) {
            team.addPlayer(player);
        }
        player = playerRepository.save(player);
        request.approve(player, form.getNote());
        return request;
    }

    @Transactional
    public RegistrationRequest reject(Long id, String note) {
        RegistrationRequest request = findById(id);
        request.reject(note == null || note.isBlank() ? null : note.trim());
        return request;
    }
}
