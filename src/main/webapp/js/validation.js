/**
 * Client-side Form Validation
 * Servlet JDBC CRUD Application
 *
 * This script provides client-side validation for forms before
 * they are submitted to the server. Server-side validation should
 * always be performed as well.
 */

(function() {
    'use strict';

    /**
     * Initialize validation when DOM is ready
     */
    document.addEventListener('DOMContentLoaded', function() {
        initLoginFormValidation();
        initRegisterFormValidation();
    });

    /**
     * Login form validation
     */
    function initLoginFormValidation() {
        var loginForm = document.getElementById('loginForm');

        if (!loginForm) return;

        loginForm.addEventListener('submit', function(event) {
            var isValid = true;

            // Clear previous errors
            clearErrors();

            // Validate username
            var username = document.getElementById('uname');
            if (!username.value.trim()) {
                showError('unameError', 'Username is required');
                isValid = false;
            }

            // Validate password
            var password = document.getElementById('pass');
            if (!password.value.trim()) {
                showError('passError', 'Password is required');
                isValid = false;
            }

            if (!isValid) {
                event.preventDefault();
            }
        });
    }

    /**
     * Registration form validation
     */
    function initRegisterFormValidation() {
        var registerForm = document.getElementById('registerForm');

        if (!registerForm) return;

        registerForm.addEventListener('submit', function(event) {
            var isValid = true;

            // Clear previous errors
            clearErrors();

            // Validate username
            var username = document.getElementById('username');
            if (!username.value.trim()) {
                showError('usernameError', 'Username is required');
                isValid = false;
            } else if (username.value.length < 3) {
                showError('usernameError', 'Username must be at least 3 characters');
                isValid = false;
            } else if (!/^[a-zA-Z0-9_]+$/.test(username.value)) {
                showError('usernameError', 'Username can only contain letters, numbers, and underscores');
                isValid = false;
            }

            // Validate password
            var password = document.getElementById('password');
            if (!password.value.trim()) {
                showError('passwordError', 'Password is required');
                isValid = false;
            } else if (password.value.length < 4) {
                showError('passwordError', 'Password must be at least 4 characters');
                isValid = false;
            }

            // Validate confirm password
            var confirmPassword = document.getElementById('confirmPassword');
            if (!confirmPassword.value.trim()) {
                showError('confirmPasswordError', 'Please confirm your password');
                isValid = false;
            } else if (password.value !== confirmPassword.value) {
                showError('confirmPasswordError', 'Passwords do not match');
                isValid = false;
            }

            // Validate email (if provided)
            var email = document.getElementById('email');
            if (email && email.value.trim()) {
                if (!isValidEmail(email.value)) {
                    showError('emailError', 'Please enter a valid email address');
                    isValid = false;
                }
            }

            if (!isValid) {
                event.preventDefault();
            }
        });

        // Real-time password match validation
        var confirmPassword = document.getElementById('confirmPassword');
        if (confirmPassword) {
            confirmPassword.addEventListener('input', function() {
                var password = document.getElementById('password');
                var errorElement = document.getElementById('confirmPasswordError');

                if (confirmPassword.value && password.value !== confirmPassword.value) {
                    errorElement.textContent = 'Passwords do not match';
                } else {
                    errorElement.textContent = '';
                }
            });
        }
    }

    /**
     * Show error message for a field
     */
    function showError(elementId, message) {
        var errorElement = document.getElementById(elementId);
        if (errorElement) {
            errorElement.textContent = message;
            errorElement.style.display = 'block';
        }
    }

    /**
     * Clear all error messages
     */
    function clearErrors() {
        var errorElements = document.querySelectorAll('.error-text');
        errorElements.forEach(function(element) {
            element.textContent = '';
        });
    }

    /**
     * Validate email format
     */
    function isValidEmail(email) {
        var emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    }

    /**
     * Generic form field validation
     * Can be used for additional forms
     */
    function validateField(field, rules) {
        var value = field.value.trim();
        var errors = [];

        if (rules.required && !value) {
            errors.push('This field is required');
        }

        if (rules.minLength && value.length < rules.minLength) {
            errors.push('Minimum ' + rules.minLength + ' characters required');
        }

        if (rules.maxLength && value.length > rules.maxLength) {
            errors.push('Maximum ' + rules.maxLength + ' characters allowed');
        }

        if (rules.pattern && !rules.pattern.test(value)) {
            errors.push(rules.patternMessage || 'Invalid format');
        }

        if (rules.email && value && !isValidEmail(value)) {
            errors.push('Invalid email format');
        }

        return errors;
    }

    // Expose utility functions globally if needed
    window.FormValidation = {
        validateField: validateField,
        isValidEmail: isValidEmail,
        showError: showError,
        clearErrors: clearErrors
    };

})();
