package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import com.footballclub.exception.InsufficientBudgetException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/** Plain unit tests of the domain model (no Spring): OOP behaviour and business rules in entities. */
class PlayerHierarchyTest {

    private static Forward forward() {
        return new Forward("Erling Haaland", 25, "Norway", 9, new BigDecimal("180.00"), 30, 5);
    }

    private static Defender defender() {
        return new Defender("Virgil van Dijk", 34, "Netherlands", 4, new BigDecimal("28.00"), 40, 20);
    }

    private static Goalkeeper goalkeeper() {
        return new Goalkeeper("Alisson Becker", 33, "Brazil", 1, new BigDecimal("20.00"), 60, 10);
    }

    @Nested
    @DisplayName("Polymorphism")
    class Polymorphism {

        @Test
        void eachPositionUsesItsOwnPerformanceFormula() {
            List<FootballPlayer> players = List.of(forward(), defender(), goalkeeper());
            // the same call returns a different formula's result for each subclass
            assertThat(players).extracting(p -> p.calculatePerformanceScore())
                    .containsExactly(30 * 4.0 + 5 * 3.0,   // forward: goals and assists
                                     40 * 2.0 + 20 * 3.0,  // defender: tackles and interceptions
                                     60 + 10 * 5.0);       // goalkeeper: saves and clean sheets
        }

        @Test
        void keyStatisticsDependOnThePosition() {
            assertThat(forward().getKeyStatistics()).containsKeys("Goals", "Assists");
            assertThat(defender().getKeyStatistics()).containsKeys("Tackles", "Interceptions");
            assertThat(goalkeeper().getKeyStatistics()).containsKeys("Saves", "Clean sheets");
        }

        @Test
        void applyStatisticsOnlyReadsTheFieldsOfThePosition() {
            Defender d = defender();
            d.applyStatistics(new PlayerStatistics(99, 99, 7, 8, 99, 99));
            assertThat(d.getTackles()).isEqualTo(7);
            assertThat(d.getInterceptions()).isEqualTo(8);
            assertThat(d.toStatistics().goals()).isZero();
        }

        @Test
        void interfacesDescribeRoles() {
            assertThat(forward()).isInstanceOf(Scorer.class).isNotInstanceOf(Defending.class);
            assertThat(defender()).isInstanceOf(Defending.class);
            assertThat(goalkeeper()).isInstanceOf(Defending.class);
            Forward f = forward();
            f.scoreGoal();
            assertThat(f.getGoals()).isEqualTo(31);
            assertThat(f.getGoalContributions()).isEqualTo(36); // default interface method
        }

        @Test
        void factoryCreatesTheRightSubclass() {
            assertThat(PlayerFactory.create(PlayerPosition.GOALKEEPER, "A B", 20, "X", 1, BigDecimal.ONE, null))
                    .isInstanceOf(Goalkeeper.class);
            assertThat(PlayerFactory.create(PlayerPosition.FORWARD, "A B", 20, "X", 9, BigDecimal.ONE,
                    new PlayerStatistics(3, 2, 0, 0, 0, 0)))
                    .isInstanceOfSatisfying(Forward.class, f -> assertThat(f.getGoals()).isEqualTo(3));
        }
    }

    @Nested
    @DisplayName("Encapsulation and validation")
    class Encapsulation {

        @Test
        void constructorRejectsInvalidAge() {
            assertThatThrownBy(() -> new Forward("Too Young", 12, "X", 9, BigDecimal.ONE, 0, 0))
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("Age must be between 15 and 45");
        }

        @Test
        void setterRejectsInvalidJerseyAndNegativeValue() {
            Forward f = forward();
            assertThatThrownBy(() -> f.setJerseyNumber(100)).isInstanceOf(BusinessValidationException.class);
            assertThatThrownBy(() -> f.setMarketValue(new BigDecimal("-1"))).isInstanceOf(BusinessValidationException.class);
            assertThatThrownBy(() -> f.setGoals(-1)).isInstanceOf(BusinessValidationException.class);
        }

        @Test
        void overloadedMethodsWork() {
            Forward f = forward(); // score 135
            assertThat(f.calculatePerformanceScore(3)).isEqualTo(45.0);
            assertThat(f.calculatePerformanceScore(0)).isZero();
            f.updateMarketValue(10.0);  // +10 %
            assertThat(f.getMarketValue()).isEqualByComparingTo("198.00");
            f.updateMarketValue(new BigDecimal("150"));
            assertThat(f.getMarketValue()).isEqualByComparingTo("150");
        }

        @Test
        void unsavedPlayersAreOnlyEqualToThemselves() {
            Forward a = forward();
            Forward b = forward();
            assertThat(a).isEqualTo(a).isNotEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode()); // stable hash, safe in HashSet before/after save
            assertThat(a.toString()).contains("Forward", "Erling Haaland");
            assertThat(a.getInitials()).isEqualTo("EH");
        }
    }

    @Nested
    @DisplayName("Team, Match and RegistrationRequest rules")
    class OtherRules {

        @Test
        void teamCannotSpendMoreThanItsBudget() {
            Team team = new Team("Test FC", "TFC", "Kyrgyzstan", 2000, new BigDecimal("10.00"), "#123456");
            team.spend(new BigDecimal("4"));
            assertThat(team.getBudget()).isEqualByComparingTo("6.00");
            assertThatThrownBy(() -> team.spend(new BigDecimal("7")))
                    .isInstanceOf(InsufficientBudgetException.class)
                    .hasMessageContaining("Test FC cannot afford");
            assertThat(team.getBudget()).isEqualByComparingTo("6.00"); // unchanged after failure
        }

        @Test
        void addingAPlayerKeepsBothSidesInSync() {
            Team a = new Team("A FC", "A", "X", null, BigDecimal.TEN, null);
            Team b = new Team("B FC", "B", "X", null, BigDecimal.TEN, null);
            Forward f = forward();
            a.addPlayer(f);
            b.addPlayer(f);
            assertThat(f.getTeam()).isSameAs(b);
            assertThat(a.getPlayers()).isEmpty();
            assertThat(b.getPlayers()).containsExactly(f);
            assertThat(b.getSquadValue()).isEqualByComparingTo("180.00");
        }

        @Test
        void matchRules() {
            Team a = new Team("A FC", "A", "X", null, BigDecimal.TEN, null);
            assertThatThrownBy(() -> new Match(a, a, null, LocalDateTime.now(), "Cup"))
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("cannot play against itself");

            Team b = new Team("B FC", "B", "X", null, BigDecimal.TEN, null);
            Match m = new Match(a, b, null, LocalDateTime.now(), "Cup");
            assertThatThrownBy(() -> m.updateStatus(MatchStatus.FINISHED, null, null))
                    .hasMessageContaining("Enter the score");
            m.recordResult(2, 1);
            assertThat(m.getStatus()).isEqualTo(MatchStatus.FINISHED);
            assertThat(m.getResultLabel()).isEqualTo("2 - 1");
            assertThat(m.getWinner()).isSameAs(a);
            m.updateStatus(MatchStatus.POSTPONED, 2, 1);
            assertThat(m.getScore().isRecorded()).isFalse(); // a postponed match has no score
        }

        @Test
        void registrationRequestCanBeProcessedOnlyOnce() {
            RegistrationRequest r = new RegistrationRequest("New Player", 20, PlayerPosition.DEFENDER,
                    "New@Example.com", "+996 555 000 000", null);
            assertThat(r.getEmail()).isEqualTo("new@example.com");
            r.reject("No");
            assertThat(r.getStatus()).isEqualTo(RegistrationStatus.REJECTED);
            assertThatThrownBy(() -> r.approve(null, "yes")).isInstanceOf(BusinessValidationException.class);
        }
    }
}
