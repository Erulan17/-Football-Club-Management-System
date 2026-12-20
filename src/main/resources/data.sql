-- =====================================================================
--  DEMONSTRATION DATA - for the university project only.
--  Club and player names are used for recognisability; squads, budgets,
--  market values, statistics, results and transfers are illustrative and
--  do not reflect real, current information. "Daniyar Usenov",
--  "Marco Ferri" and all registration requests are fictional people.
--
--  This script is executed by DemoDataLoader ONLY when the database is
--  empty (first launch). Match dates are relative to the current date,
--  so there are always upcoming and finished matches right after launch.
-- =====================================================================

-- ---------- Stadiums ----------
INSERT INTO stadiums (id, name, city, capacity, opened_year) VALUES
 (1, 'Santiago Bernabéu', 'Madrid', 83186, 1947),
 (2, 'Camp Nou', 'Barcelona', 99354, 1957),
 (3, 'Etihad Stadium', 'Manchester', 53400, 2003),
 (4, 'Allianz Arena', 'Munich', 75024, 2005),
 (5, 'Anfield', 'Liverpool', 61276, 1884),
 (6, 'Parc des Princes', 'Paris', 47929, 1972),
 (7, 'Wembley Stadium', 'London', 90000, 2007);

-- ---------- Coaches (Carlo Ancelotti is left without a club to demonstrate assignment) ----------
INSERT INTO coaches (id, full_name, nationality, experience_years, preferred_formation) VALUES
 (1, 'Xabi Alonso', 'Spain', 3, '3-4-3'),
 (2, 'Hansi Flick', 'Germany', 15, '4-2-3-1'),
 (3, 'Pep Guardiola', 'Spain', 17, '4-3-3'),
 (4, 'Vincent Kompany', 'Belgium', 5, '4-2-3-1'),
 (5, 'Arne Slot', 'Netherlands', 9, '4-3-3'),
 (6, 'Luis Enrique', 'Spain', 14, '4-3-3'),
 (7, 'Carlo Ancelotti', 'Italy', 30, '4-4-2');

-- ---------- Teams (budget in M EUR) ----------
INSERT INTO teams (id, name, short_name, country, founded_year, budget, primary_color, coach_id, stadium_id) VALUES
 (1, 'Real Madrid', 'RMA', 'Spain', 1902, 250.00, '#1d3a8a', 1, 1),
 (2, 'FC Barcelona', 'BAR', 'Spain', 1899, 60.00, '#a50044', 2, 2),
 (3, 'Manchester City', 'MCI', 'England', 1880, 300.00, '#6cabdd', 3, 3),
 (4, 'Bayern Munich', 'BAY', 'Germany', 1900, 180.00, '#dc052d', 4, 4),
 (5, 'Liverpool FC', 'LIV', 'England', 1892, 200.00, '#c8102e', 5, 5),
 (6, 'Paris Saint-Germain', 'PSG', 'France', 1970, 220.00, '#004170', 6, 6);

-- ---------- Players: common columns (market value in M EUR) ----------
INSERT INTO players (id, position, full_name, age, nationality, jersey_number, market_value, biography, team_id) VALUES
 -- Real Madrid
 (1,  'GOALKEEPER', 'Thibaut Courtois', 33, 'Belgium', 1, 25.00, 'Tall shot-stopper known for decisive saves in big European nights.', 1),
 (2,  'DEFENDER',   'Antonio Rüdiger', 32, 'Germany', 22, 20.00, 'Aggressive, fast centre-back and a leader of the back line.', 1),
 (3,  'FORWARD',    'Kylian Mbappé', 26, 'France', 9, 180.00, 'Explosive striker with elite pace and finishing.', 1),
 (4,  'FORWARD',    'Vinícius Júnior', 25, 'Brazil', 7, 170.00, 'Dribbling winger who decides matches one-on-one.', 1),
 -- FC Barcelona
 (5,  'GOALKEEPER', 'Marc-André ter Stegen', 33, 'Germany', 1, 15.00, 'Goalkeeper with excellent distribution from the back.', 2),
 (6,  'DEFENDER',   'Ronald Araújo', 26, 'Uruguay', 4, 50.00, 'Powerful centre-back, strong in the air.', 2),
 (7,  'FORWARD',    'Robert Lewandowski', 37, 'Poland', 9, 12.00, 'Experienced penalty-box striker and prolific scorer.', 2),
 (8,  'FORWARD',    'Lamine Yamal', 18, 'Spain', 10, 180.00, 'Teenage winger with remarkable vision and creativity.', 2),
 -- Manchester City
 (9,  'GOALKEEPER', 'Gianluigi Donnarumma', 26, 'Italy', 25, 40.00, 'Imposing goalkeeper with quick reflexes.', 3),
 (10, 'DEFENDER',   'Rúben Dias', 28, 'Portugal', 3, 75.00, 'Composed centre-back who organises the defence.', 3),
 (11, 'FORWARD',    'Erling Haaland', 25, 'Norway', 9, 180.00, 'Physical striker who breaks scoring records.', 3),
 (12, 'FORWARD',    'Phil Foden', 25, 'England', 47, 100.00, 'Technical attacking player from the club academy.', 3),
 -- Bayern Munich
 (13, 'GOALKEEPER', 'Manuel Neuer', 39, 'Germany', 1, 4.00, 'Legendary sweeper-keeper with huge experience.', 4),
 (14, 'DEFENDER',   'Dayot Upamecano', 27, 'France', 2, 60.00, 'Quick and strong centre-back.', 4),
 (15, 'FORWARD',    'Harry Kane', 32, 'England', 9, 85.00, 'Complete forward: scores, creates and links play.', 4),
 (16, 'FORWARD',    'Jamal Musiala', 22, 'Germany', 10, 140.00, 'Agile attacking midfielder with close control.', 4),
 -- Liverpool FC
 (17, 'GOALKEEPER', 'Alisson Becker', 33, 'Brazil', 1, 20.00, 'Calm goalkeeper, excellent in one-on-one situations.', 5),
 (18, 'DEFENDER',   'Virgil van Dijk', 34, 'Netherlands', 4, 28.00, 'Club captain and dominant central defender.', 5),
 (19, 'DEFENDER',   'Ibrahima Konaté', 26, 'France', 5, 50.00, 'Athletic centre-back with strong tackling.', 5),
 (20, 'FORWARD',    'Mohamed Salah', 33, 'Egypt', 11, 55.00, 'Prolific right winger and record goalscorer.', 5),
 -- Paris Saint-Germain
 (21, 'GOALKEEPER', 'Lucas Chevalier', 24, 'France', 30, 40.00, 'Young goalkeeper good with his feet.', 6),
 (22, 'DEFENDER',   'Marquinhos', 31, 'Brazil', 5, 30.00, 'Captain and versatile defender.', 6),
 (23, 'DEFENDER',   'Achraf Hakimi', 27, 'Morocco', 2, 80.00, 'Attacking right-back with great speed.', 6),
 (24, 'FORWARD',    'Ousmane Dembélé', 28, 'France', 10, 100.00, 'Two-footed winger with unpredictable dribbling.', 6),
 -- Free agents (fictional players)
 (25, 'FORWARD',    'Daniyar Usenov', 21, 'Kyrgyzstan', 17, 0.80, 'Fictional demo player: young forward looking for a club.', NULL),
 (26, 'DEFENDER',   'Marco Ferri', 29, 'Italy', 15, 2.50, 'Fictional demo player: experienced full-back, free agent.', NULL),
 (27, 'DEFENDER',   'Samuel Okafor', 24, 'Nigeria', 23, 0.60, 'Fictional demo player created from an approved registration request.', NULL);

-- ---------- Players: position-specific columns ----------
INSERT INTO forwards (player_id, goals, assists) VALUES
 (3, 31, 6), (4, 18, 10), (7, 27, 5), (8, 14, 16), (11, 34, 7), (12, 12, 9),
 (15, 36, 9), (16, 15, 11), (20, 29, 18), (24, 25, 12), (25, 3, 2);

INSERT INTO defenders (player_id, tackles, interceptions) VALUES
 (2, 45, 38), (6, 40, 33), (10, 52, 41), (14, 47, 30), (18, 49, 44), (19, 38, 27),
 (22, 44, 39), (23, 35, 29), (26, 21, 18), (27, 0, 0);

INSERT INTO goalkeepers (player_id, saves, clean_sheets) VALUES
 (1, 88, 14), (5, 61, 9), (9, 70, 13), (13, 50, 11), (17, 67, 15), (21, 58, 10);

-- ---------- Matches (dates relative to today) ----------
INSERT INTO matches (id, home_team_id, away_team_id, stadium_id, match_date, competition, status, home_goals, away_goals) VALUES
 (1,  1, 2, 1, DATEADD('HOUR', 21, DATEADD('DAY', -45, CAST(CURRENT_DATE AS TIMESTAMP))), 'La Liga', 'FINISHED', 3, 1),
 (2,  3, 5, 3, DATEADD('HOUR', 17, DATEADD('DAY', -40, CAST(CURRENT_DATE AS TIMESTAMP))), 'Premier League', 'FINISHED', 2, 2),
 (3,  4, 6, 4, DATEADD('HOUR', 21, DATEADD('DAY', -35, CAST(CURRENT_DATE AS TIMESTAMP))), 'Champions League', 'FINISHED', 4, 0),
 (4,  2, 4, 2, DATEADD('HOUR', 21, DATEADD('DAY', -28, CAST(CURRENT_DATE AS TIMESTAMP))), 'Champions League', 'FINISHED', 2, 1),
 (5,  5, 1, 5, DATEADD('HOUR', 21, DATEADD('DAY', -21, CAST(CURRENT_DATE AS TIMESTAMP))), 'Champions League', 'FINISHED', 1, 0),
 (6,  6, 3, 6, DATEADD('HOUR', 21, DATEADD('DAY', -14, CAST(CURRENT_DATE AS TIMESTAMP))), 'Champions League', 'FINISHED', 2, 3),
 (7,  1, 4, 1, DATEADD('HOUR', 21, DATEADD('DAY', -7,  CAST(CURRENT_DATE AS TIMESTAMP))), 'Champions League', 'FINISHED', 2, 0),
 (8,  5, 2, 7, DATEADD('HOUR', 18, DATEADD('DAY', -3,  CAST(CURRENT_DATE AS TIMESTAMP))), 'Friendly', 'FINISHED', 3, 1),
 (9,  2, 3, 2, DATEADD('HOUR', 21, DATEADD('DAY', 3,   CAST(CURRENT_DATE AS TIMESTAMP))), 'Champions League', 'SCHEDULED', NULL, NULL),
 (10, 4, 5, 4, DATEADD('HOUR', 21, DATEADD('DAY', 6,   CAST(CURRENT_DATE AS TIMESTAMP))), 'Champions League', 'SCHEDULED', NULL, NULL),
 (11, 6, 1, 6, DATEADD('HOUR', 21, DATEADD('DAY', 10,  CAST(CURRENT_DATE AS TIMESTAMP))), 'Champions League', 'SCHEDULED', NULL, NULL),
 (12, 3, 4, 3, DATEADD('HOUR', 20, DATEADD('DAY', 14,  CAST(CURRENT_DATE AS TIMESTAMP))), 'Friendly', 'SCHEDULED', NULL, NULL),
 (13, 5, 6, 5, DATEADD('HOUR', 20, DATEADD('DAY', 20,  CAST(CURRENT_DATE AS TIMESTAMP))), 'Champions League', 'POSTPONED', NULL, NULL);

-- ---------- Line-ups (Player N:M Match) ----------
INSERT INTO match_players (id, match_id, player_id, team_id, starter, minutes_played) VALUES
 (1, 1, 1, 1, TRUE, 90), (2, 1, 2, 1, TRUE, 90), (3, 1, 3, 1, TRUE, 90), (4, 1, 4, 1, TRUE, 78),
 (5, 1, 5, 2, TRUE, 90), (6, 1, 6, 2, TRUE, 90), (7, 1, 7, 2, TRUE, 70), (8, 1, 8, 2, TRUE, 90),
 (9, 2, 9, 3, TRUE, 90), (10, 2, 10, 3, TRUE, 90), (11, 2, 11, 3, TRUE, 90), (12, 2, 12, 3, FALSE, 30),
 (13, 2, 17, 5, TRUE, 90), (14, 2, 18, 5, TRUE, 90), (15, 2, 19, 5, TRUE, 90), (16, 2, 20, 5, TRUE, 90),
 (17, 7, 1, 1, TRUE, 90), (18, 7, 3, 1, TRUE, 90), (19, 7, 13, 4, TRUE, 90), (20, 7, 15, 4, TRUE, 90);

-- ---------- Transfer history (fee in M EUR; NULL from_team = signed from outside the system / free agent) ----------
INSERT INTO transfers (id, player_id, from_team_id, to_team_id, fee, transfer_date, notes) VALUES
 (1, 7,  4,    2, 45.00, DATEADD('YEAR', -3, CURRENT_DATE), 'Demo data: moved from Bayern Munich'),
 (2, 3,  NULL, 1, 0.00,  DATEADD('YEAR', -1, CURRENT_DATE), 'Demo data: free transfer'),
 (3, 15, NULL, 4, 100.00, DATEADD('YEAR', -2, CURRENT_DATE), 'Demo data: signed from a club outside the system'),
 (4, 9,  6,    3, 30.00, DATEADD('MONTH', -4, CURRENT_DATE), 'Demo data: moved from Paris Saint-Germain'),
 (5, 21, NULL, 6, 40.00, DATEADD('MONTH', -4, CURRENT_DATE), 'Demo data: signed from a club outside the system'),
 (6, 19, NULL, 5, 40.00, DATEADD('YEAR', -4, CURRENT_DATE), 'Demo data: signed from a club outside the system');

-- ---------- Registration requests (fictional people) ----------
INSERT INTO registration_requests (id, full_name, age, position, email, phone, message, status, created_at, reviewed_at, admin_note, created_player_id) VALUES
 (1, 'Aibek Toktogulov', 19, 'FORWARD', 'aibek.t@example.com', '+996 555 101 202', 'Top scorer of my city youth league last season. Ready for a trial.', 'PENDING', DATEADD('DAY', -2, LOCALTIMESTAMP), NULL, NULL, NULL),
 (2, 'Lucas Moreau', 23, 'GOALKEEPER', 'lucas.moreau@example.com', '+33 6 12 34 56 78', 'Second-division goalkeeper looking for a new challenge.', 'PENDING', DATEADD('DAY', -1, LOCALTIMESTAMP), NULL, NULL, NULL),
 (3, 'Tomás Rivera', 21, 'DEFENDER', 'tomas.rivera@example.com', '+34 600 123 456', 'Left-footed centre-back, 1.89 m.', 'PENDING', DATEADD('HOUR', -5, LOCALTIMESTAMP), NULL, NULL, NULL),
 (4, 'Jonas Becker', 17, 'FORWARD', 'jonas.becker@example.com', '+49 151 2345 6789', 'Academy player, video highlights available.', 'REJECTED', DATEADD('DAY', -10, LOCALTIMESTAMP), DATEADD('DAY', -8, LOCALTIMESTAMP), 'Too young for the senior squad this season.', NULL),
 (5, 'Samuel Okafor', 24, 'DEFENDER', 'samuel.okafor@example.com', '+234 803 123 4567', 'Right-back with Nigerian league experience.', 'APPROVED', DATEADD('DAY', -20, LOCALTIMESTAMP), DATEADD('DAY', -18, LOCALTIMESTAMP), 'Approved for a trial period.', 27);

-- ---------- Move identity counters after the explicit ids ----------
ALTER TABLE stadiums ALTER COLUMN id RESTART WITH 100;
ALTER TABLE coaches ALTER COLUMN id RESTART WITH 100;
ALTER TABLE teams ALTER COLUMN id RESTART WITH 100;
ALTER TABLE players ALTER COLUMN id RESTART WITH 100;
ALTER TABLE matches ALTER COLUMN id RESTART WITH 100;
ALTER TABLE match_players ALTER COLUMN id RESTART WITH 100;
ALTER TABLE transfers ALTER COLUMN id RESTART WITH 100;
ALTER TABLE registration_requests ALTER COLUMN id RESTART WITH 100;
