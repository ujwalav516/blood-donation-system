/**
 * validation.js - Client-side form validation
 * Provides real-time validation for all forms in the application.
 */

// ============================================================
// REGISTRATION FORM VALIDATION
// ============================================================
function validateRegistration() {
    const name = document.getElementById('name');
    const email = document.getElementById('email');
    const password = document.getElementById('password');
    const confirmPassword = document.getElementById('confirmPassword');
    const role = document.getElementById('role');

    clearErrors();

    let isValid = true;

    // Name validation
    if (!name.value.trim()) {
        showError(name, 'Name is required');
        isValid = false;
    } else if (name.value.trim().length < 2) {
        showError(name, 'Name must be at least 2 characters');
        isValid = false;
    }

    // Email validation
    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!email.value.trim()) {
        showError(email, 'Email is required');
        isValid = false;
    } else if (!emailPattern.test(email.value.trim())) {
        showError(email, 'Please enter a valid email');
        isValid = false;
    }

    // Password validation
    if (!password.value) {
        showError(password, 'Password is required');
        isValid = false;
    } else if (password.value.length < 6) {
        showError(password, 'Password must be at least 6 characters');
        isValid = false;
    }

    // Confirm password
    if (confirmPassword && password.value !== confirmPassword.value) {
        showError(confirmPassword, 'Passwords do not match');
        isValid = false;
    }

    // Role validation
    if (role && !role.value) {
        showError(role, 'Please select a role');
        isValid = false;
    }

    return isValid;
}

// ============================================================
// LOGIN FORM VALIDATION
// ============================================================
function validateLogin() {
    const email = document.getElementById('email');
    const password = document.getElementById('password');

    clearErrors();
    let isValid = true;

    if (!email.value.trim()) {
        showError(email, 'Email is required');
        isValid = false;
    }

    if (!password.value) {
        showError(password, 'Password is required');
        isValid = false;
    }

    return isValid;
}

// ============================================================
// PROFILE UPDATE VALIDATION
// ============================================================
function validateProfile() {
    const name = document.getElementById('profileName');
    const phone = document.getElementById('profilePhone');

    clearErrors();
    let isValid = true;

    if (name && !name.value.trim()) {
        showError(name, 'Name is required');
        isValid = false;
    }

    if (phone && phone.value.trim()) {
        const phonePattern = /^[0-9]{10}$/;
        if (!phonePattern.test(phone.value.trim())) {
            showError(phone, 'Enter a valid 10-digit phone number');
            isValid = false;
        }
    }

    return isValid;
}

// ============================================================
// REQUEST FORM VALIDATION
// ============================================================
function validateRequest() {
    const units = document.getElementById('units');

    clearErrors();
    let isValid = true;

    if (units) {
        const val = parseInt(units.value);
        if (isNaN(val) || val < 1 || val > 10) {
            showError(units, 'Units must be between 1 and 10');
            isValid = false;
        }
    }

    return isValid;
}

// ============================================================
// HELPER FUNCTIONS
// ============================================================

/** Shows an error message below an input field */
function showError(input, message) {
    input.classList.add('input-error');
    const errorDiv = document.createElement('div');
    errorDiv.className = 'error-message';
    errorDiv.textContent = message;
    input.parentNode.appendChild(errorDiv);
}

/** Clears all error messages from the form */
function clearErrors() {
    document.querySelectorAll('.error-message').forEach(el => el.remove());
    document.querySelectorAll('.input-error').forEach(el => el.classList.remove('input-error'));
}

// ============================================================
// DYNAMIC FORM FIELDS (Registration page)
// ============================================================

/** Shows/hides role-specific fields based on selected role */
function toggleRoleFields() {
    const role = document.getElementById('role');
    const donorFields = document.getElementById('donorFields');
    const recipientFields = document.getElementById('recipientFields');

    if (!role) return;

    if (donorFields) donorFields.style.display = role.value === 'donor' ? 'block' : 'none';
    if (recipientFields) recipientFields.style.display = role.value === 'recipient' ? 'block' : 'none';
}

// ============================================================
// URL PARAMETER HELPERS (for showing messages/errors)
// ============================================================

/** Reads URL parameters and shows alert messages */
function showUrlMessages() {
    const params = new URLSearchParams(window.location.search);
    const error = params.get('error');
    const message = params.get('message');

    if (error) {
        showAlert(error, 'error');
    }
    if (message) {
        showAlert(message, 'success');
    }
}

/** Shows a floating alert message */
function showAlert(message, type) {
    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-' + type;
    alertDiv.innerHTML = '<span>' + message + '</span><button onclick="this.parentElement.remove()" class="alert-close">&times;</button>';

    const container = document.querySelector('.container') || document.body;
    container.insertBefore(alertDiv, container.firstChild);

    // Auto-dismiss after 5 seconds
    setTimeout(() => {
        if (alertDiv.parentElement) {
            alertDiv.style.opacity = '0';
            setTimeout(() => alertDiv.remove(), 300);
        }
    }, 5000);
}

// ============================================================
// MODAL HELPERS
// ============================================================

function openModal(modalId) {
    document.getElementById(modalId).style.display = 'flex';
}

function closeModal(modalId) {
    document.getElementById(modalId).style.display = 'none';
}

// Close modal when clicking outside
window.addEventListener('click', function(e) {
    if (e.target.classList.contains('modal-overlay')) {
        e.target.style.display = 'none';
    }
});

// ============================================================
// TAB NAVIGATION
// ============================================================

function switchTab(tabName) {
    // Hide all tab contents
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.style.display = 'none';
    });
    // Remove active from all tab buttons
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    // Show selected tab
    const targetTab = document.getElementById('tab-' + tabName);
    if (targetTab) targetTab.style.display = 'block';

    // Mark button active
    const activeBtn = document.querySelector('[onclick*="' + tabName + '"]');
    if (activeBtn) activeBtn.classList.add('active');
}

// Run on page load
document.addEventListener('DOMContentLoaded', function() {
    showUrlMessages();
    if (typeof toggleRoleFields === 'function') {
        const roleSelect = document.getElementById('role');
        if (roleSelect) toggleRoleFields();
    }
});
