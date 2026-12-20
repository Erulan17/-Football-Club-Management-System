package com.footballclub.service;

import com.footballclub.dto.ApprovalForm;
import com.footballclub.dto.RegistrationForm;
import com.footballclub.entity.*;
import com.footballclub.exception.BusinessValidationException;
import com.footballclub.exception.DuplicateEntityException;
import com.footballclub.repository.PlayerRepository;
import com.footballclub.repository.RegistrationRepository;
import com.footballclub.repository.TeamRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private RegistrationRepository registrationRepository;
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private TeamRepository teamRepository;

    @InjectMocks
    private RegistrationService registrationService;

    private RegistrationForm form() {
        RegistrationForm form = new RegistrationForm();
        form.setFullName("Aibek Test");
        form.setAge(19);
        form.setPosition(PlayerPosition.FORWARD);
        form.setEmail("aibek@example.com");
        form.setPhone("+996 555 000 111");
        return form;
    }

    @Test
    void submitSavesAPendingRequest() {
        when(registrationRepository.existsByEmailIgnoreCaseAndStatus("aibek@example.com", RegistrationStatus.PENDING))
                .thenReturn(false);
        when(registrationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RegistrationRequest saved = registrationService.submit(form());

        assertThat(saved.getStatus()).isEqualTo(RegistrationStatus.PENDING);
        assertThat(saved.getFullName()).isEqualTo("Aibek Test");
    }

    @Test
    void secondPendingRequestWithSameEmailIsRejected() {
        when(registrationRepository.existsByEmailIgnoreCaseAndStatus("aibek@example.com", RegistrationStatus.PENDING))
                .thenReturn(true);

        assertThatThrownBy(() -> registrationService.submit(form()))
                .isInstanceOf(DuplicateEntityException.class);
        verify(registrationRepository, never()).save(any());
    }

    @Test
    void approveCreatesAPlayerOfTheRequestedPosition() {
        RegistrationRequest request = new RegistrationRequest("Lucas Keeper", 23, PlayerPosition.GOALKEEPER,
                "lucas@example.com", "+33 600 000 000", "Experienced");
        when(registrationRepository.findById(1L)).thenReturn(Optional.of(request));
        when(playerRepository.save(any(FootballPlayer.class))).thenAnswer(inv -> inv.getArgument(0));
        ApprovalForm approval = new ApprovalForm();
        approval.setJerseyNumber(30);
        approval.setMarketValue(new BigDecimal("1.00"));
        approval.setNationality("France");

        RegistrationRequest result = registrationService.approve(1L, approval);

        assertThat(result.getStatus()).isEqualTo(RegistrationStatus.APPROVED);
        assertThat(result.getCreatedPlayer()).isInstanceOf(Goalkeeper.class);
        assertThat(result.getCreatedPlayer().getFullName()).isEqualTo("Lucas Keeper");
        assertThat(result.getCreatedPlayer().isFreeAgent()).isTrue();
    }

    @Test
    void aProcessedRequestCannotBeApprovedAgain() {
        RegistrationRequest request = new RegistrationRequest("Done Already", 23, PlayerPosition.DEFENDER,
                "done@example.com", "+33 600 000 000", null);
        request.reject("no");
        when(registrationRepository.findById(2L)).thenReturn(Optional.of(request));
        ApprovalForm approval = new ApprovalForm();
        approval.setJerseyNumber(5);

        assertThatThrownBy(() -> registrationService.approve(2L, approval))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("already rejected");
        verify(playerRepository, never()).save(any());
    }
}
