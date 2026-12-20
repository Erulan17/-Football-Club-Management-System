package com.footballclub.service;

import com.footballclub.dto.StadiumForm;
import com.footballclub.entity.Stadium;
import com.footballclub.exception.BusinessValidationException;
import com.footballclub.exception.DuplicateEntityException;
import com.footballclub.exception.EntityNotFoundException;
import com.footballclub.repository.MatchRepository;
import com.footballclub.repository.StadiumRepository;
import com.footballclub.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Business logic for stadiums. */
@Service
@Transactional(readOnly = true)
public class StadiumService {

    private final StadiumRepository stadiumRepository;
    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;

    public StadiumService(StadiumRepository stadiumRepository, TeamRepository teamRepository,
                          MatchRepository matchRepository) {
        this.stadiumRepository = stadiumRepository;
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
    }

    public List<Stadium> findAll() {
        return stadiumRepository.findAllByOrderByNameAsc();
    }

    public Stadium findById(Long id) {
        return stadiumRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Stadium", id));
    }

    @Transactional
    public Stadium create(StadiumForm form) {
        if (stadiumRepository.existsByNameIgnoreCase(form.getName().trim())) {
            throw new DuplicateEntityException("A stadium named '" + form.getName().trim() + "' already exists");
        }
        return stadiumRepository.save(new Stadium(form.getName(), form.getCity(), form.getCapacity(),
                form.getOpenedYear()));
    }

    @Transactional
    public Stadium update(Long id, StadiumForm form) {
        Stadium stadium = findById(id);
        if (stadiumRepository.existsByNameIgnoreCaseAndIdNot(form.getName().trim(), id)) {
            throw new DuplicateEntityException("A stadium named '" + form.getName().trim() + "' already exists");
        }
        stadium.update(form.getName(), form.getCity(), form.getCapacity(), form.getOpenedYear());
        return stadium;
    }

    @Transactional
    public void delete(Long id) {
        Stadium stadium = findById(id);
        if (teamRepository.findByStadiumId(id).isPresent()) {
            throw new BusinessValidationException(stadium.getName() + " is the home of a team. "
                    + "Assign another stadium to that team first.");
        }
        if (matchRepository.countByStadiumId(id) > 0) {
            throw new BusinessValidationException(stadium.getName() + " has matches scheduled or played. "
                    + "It cannot be deleted.");
        }
        stadiumRepository.delete(stadium);
    }
}
