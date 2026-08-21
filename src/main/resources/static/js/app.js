/* ─────────────────────────────────────────────────────────────────────────────
   Expense Tracker — app.js
   Add client-side behaviour here as the app grows.
───────────────────────────────────────────────────────────────────────────── */

// Auto-dismiss flash alerts after 4 seconds
document.addEventListener('DOMContentLoaded', function () {
    const alerts = document.querySelectorAll('.alert.alert-dismissible');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
            if (bsAlert) bsAlert.close();
        }, 4000);
    });
});

/*
 * TODO (Week 3, Day 2): Add delete confirmation dialog.
 *
 * document.querySelectorAll('.btn-delete-confirm').forEach(btn => {
 *     btn.addEventListener('click', function (e) {
 *         if (!confirm('Delete this expense?')) e.preventDefault();
 *     });
 * });
 */
