/**
 * Campus Skill Exchange - Core Client-Side Utilities
 */

document.addEventListener('DOMContentLoaded', function () {
    // 1. Auto-dismiss flash alerts after 5 seconds
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            alert.style.opacity = '0';
            alert.style.transition = 'opacity 0.5s ease';
            setTimeout(function () {
                alert.remove();
            }, 500);
        }, 5000);
    });
});

/**
 * 1-Click Demo Login credentials filler for interview demonstrations
 */
function fillDemoLogin(email, password) {
    const emailField = document.getElementById('email');
    const passwordField = document.getElementById('password');
    if (emailField && passwordField) {
        emailField.value = email;
        passwordField.value = password;
        // Optionally highlight fields
        emailField.style.borderColor = '#10b981';
        passwordField.style.borderColor = '#10b981';
    }
}

/**
 * Generic Confirmation helper for state-altering actions
 */
function confirmAction(message) {
    return confirm(message || 'Are you sure you want to proceed with this action?');
}
