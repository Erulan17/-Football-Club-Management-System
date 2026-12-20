/*
 * Small progressive enhancements. Every page also works without JavaScript,
 * because all actions are real HTML forms handled by the Spring controllers.
 */
document.addEventListener('DOMContentLoaded', function () {

    // 1. Ask for confirmation before destructive actions (forms with data-confirm="...").
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!window.confirm(form.getAttribute('data-confirm'))) {
                event.preventDefault();
            }
        });
    });

    // 2. Filter selects with data-autosubmit submit their form immediately.
    document.querySelectorAll('[data-autosubmit]').forEach(function (select) {
        select.addEventListener('change', function () {
            select.form.submit();
        });
    });

    // 3. Player form: show only the statistic fields of the selected position.
    //    data-position-stats may list several positions separated by spaces, e.g. "FORWARD MIDFIELDER".
    var positionSelect = document.getElementById('position');
    function showStatsFor(position) {
        document.querySelectorAll('[data-position-stats]').forEach(function (block) {
            var positions = block.getAttribute('data-position-stats').split(' ');
            block.classList.toggle('d-none', positions.indexOf(position) === -1);
        });
    }
    if (positionSelect && document.querySelector('[data-position-stats]')) {
        showStatsFor(positionSelect.value);
        positionSelect.addEventListener('change', function () {
            showStatsFor(positionSelect.value);
        });
    }

    // 4. Transfer form: when a player is selected, pre-select his current team.
    var transferPlayer = document.getElementById('transferPlayer');
    var fromTeam = document.getElementById('fromTeamId');
    if (transferPlayer && fromTeam) {
        transferPlayer.addEventListener('change', function () {
            var option = transferPlayer.options[transferPlayer.selectedIndex];
            fromTeam.value = option ? (option.getAttribute('data-team') || '') : '';
        });
    }

    // 5. Match form: show score inputs only for LIVE / FINISHED.
    var matchStatus = document.getElementById('matchStatus');
    var scoreFields = document.getElementById('scoreFields');
    function toggleScore() {
        var needsScore = matchStatus.value === 'LIVE' || matchStatus.value === 'FINISHED';
        scoreFields.classList.toggle('d-none', !needsScore);
    }
    if (matchStatus && scoreFields) {
        toggleScore();
        matchStatus.addEventListener('change', toggleScore);
    }

    // 6. Admin sidebar toggle on small screens.
    var toggle = document.querySelector('.sidebar-toggle');
    var sidebar = document.querySelector('.admin-sidebar');
    if (toggle && sidebar) {
        toggle.addEventListener('click', function () {
            sidebar.classList.toggle('open');
        });
    }
});
