function initLoginPage() {
    if (window._loginController) {
        window._loginController.abort();
    }

    const abortController = new AbortController();
    window._loginController = abortController;

    const ctx = window.ImportEase?.ctx || window.ctx || '';
    const csrfToken = window.ImportEase?.csrfToken || window.csrfToken || '';
    const csrfHeader = window.ImportEase?.csrfHeader || 'X-CSRF-TOKEN';

    const form = document.getElementById('loginForm');
    const emailInput = document.getElementById('email');
    const passwordInput = document.getElementById('password');
    const captchaInput = document.getElementById('captcha');
    const captchaImage = document.getElementById('captchaImage');
    const captchaRefresh = document.getElementById('captchaRefresh');
    const togglePassword = document.getElementById('togglePw');
    const submitButton = document.getElementById('btnLogin');
    const rememberMe = document.getElementById('rememberMe');
    const messageBox = document.getElementById('loginMessage');
    const emailField = document.getElementById('emailField');
    const passwordField = document.getElementById('passwordField');
    const captchaField = document.getElementById('captchaField');
    const emailError = document.getElementById('emailError');
    const passwordError = document.getElementById('passwordError');
    const captchaError = document.getElementById('captchaError');
    const csrfField = document.getElementById('csrfTokenField');

    const routes = {
        login: joinUrl('/api/usuario/login'),
        captcha: joinUrl('/captcha'),
        dashboard: joinUrl('/dashboard.jsp'),
    };

    let submitting = false;
    let loginSucceeded = false;

    syncCsrfField();

    if (captchaImage) {
        captchaImage.addEventListener('error', () => {
            showMessage('No se pudo cargar el código de seguridad. Intenta recargarlo.', 'error');
        }, { signal: abortController.signal });
    }

    if (togglePassword && passwordInput) {
        togglePassword.addEventListener('click', () => {
            const isPassword = passwordInput.type === 'password';
            passwordInput.type = isPassword ? 'text' : 'password';
            togglePassword.setAttribute('aria-pressed', String(isPassword));
            togglePassword.setAttribute('aria-label', isPassword ? 'Ocultar contraseña' : 'Mostrar contraseña');
            togglePassword.innerHTML = isPassword
                ? eyeOffIcon()
                : eyeIcon();
        }, { signal: abortController.signal });
    }

    if (captchaRefresh) {
        captchaRefresh.addEventListener('click', () => {
            refreshCaptcha();
            hideCaptchaError();
        }, { signal: abortController.signal });
    }

    if (captchaInput) {
        captchaInput.addEventListener('input', () => {
            captchaInput.value = captchaInput.value.toUpperCase().replace(/[^A-Z0-9]/g, '');
            hideCaptchaError();
        }, { signal: abortController.signal });
    }

    updateCaptchaPlaceholder();
    window.addEventListener('resize', updateCaptchaPlaceholder, { signal: abortController.signal });

    if (emailInput) {
        emailInput.addEventListener('input', () => clearFieldState(emailField, emailError), { signal: abortController.signal });
    }
    if (passwordInput) {
        passwordInput.addEventListener('input', () => clearFieldState(passwordField, passwordError), { signal: abortController.signal });
    }

    if (form) {
        form.addEventListener('submit', onSubmit, { signal: abortController.signal });
    }

    function joinUrl(path) {
        if (!path) return ctx || '';
        const cleanCtx = ctx ? ctx.replace(/\/+$/, '') : '';
        return `${cleanCtx}${path}`;
    }

    function resolveRedirectUrl(value) {
        if (!value || typeof value !== 'string') {
            return routes.dashboard;
        }
        try {
            const url = new URL(value, window.location.origin);
            if (url.origin !== window.location.origin) {
                return routes.dashboard;
            }
            return url.href;
        } catch (error) {
            return routes.dashboard;
        }
    }

    function eyeIcon() {
        return `
            <svg viewBox="0 0 24 24" role="img" aria-hidden="true" focusable="false">
                <path d="M12 5.25c4.9 0 8.92 2.94 10.28 7.12.1.3.1.62 0 .92C20.92 17.46 16.9 20.4 12 20.4S3.08 17.46 1.72 13.28a1.52 1.52 0 0 1 0-.92C3.08 8.19 7.1 5.25 12 5.25Zm0 1.5c-4.08 0-7.45 2.4-8.7 6.18C4.55 16.71 7.92 19.1 12 19.1s7.45-2.4 8.7-6.17C19.45 9.15 16.08 6.75 12 6.75Zm0 2.25a3.75 3.75 0 1 1 0 7.5 3.75 3.75 0 0 1 0-7.5Zm0 1.5a2.25 2.25 0 1 0 0 4.5 2.25 2.25 0 0 0 0-4.5Z"/>
            </svg>
        `;
    }

    function eyeOffIcon() {
        return `
            <svg viewBox="0 0 24 24" role="img" aria-hidden="true" focusable="false">
                <path d="M3.8 2.86a.75.75 0 0 1 1.06 0l16.28 16.28a.75.75 0 1 1-1.06 1.06l-2.1-2.1A11.83 11.83 0 0 1 12 20.4C7.1 20.4 3.08 17.46 1.72 13.28a1.52 1.52 0 0 1 0-.92 12.17 12.17 0 0 1 3.56-5.03L2.8 3.92a.75.75 0 0 1 0-1.06Zm8.2 4.39a3.75 3.75 0 0 1 3.73 4.19l-5.77-5.77a3.74 3.74 0 0 1 2.04-.42Zm0 1.5a2.25 2.25 0 0 0-1.33.44l3.14 3.14a2.25 2.25 0 0 0-1.81-3.58Zm0 8.88c4.08 0 7.45-2.4 8.7-6.18a10.65 10.65 0 0 0-2.62-3.72l-2.02 2.01a3.75 3.75 0 0 1-5.1 5.1l-1.93 1.93c.95.53 2 .86 2.97.86Zm-3.89-2.21 1.76-1.76A3.75 3.75 0 0 1 9 11.25a3.7 3.7 0 0 1 .36-1.58L6.43 6.74A10.7 10.7 0 0 0 3.2 12a10.65 10.65 0 0 0 4.91 5.42Z"/>
            </svg>
        `;
    }

    function syncCsrfField() {
        if (csrfField) {
            csrfField.value = csrfToken || '';
        }
    }

    function setBusy(isBusy) {
        submitting = isBusy;
        if (submitButton) {
            submitButton.disabled = isBusy;
            submitButton.innerHTML = isBusy
                ? '<span>Iniciando sesión...</span>'
                : '<span>Iniciar sesión</span><svg viewBox="0 0 24 24" role="img" aria-hidden="true" focusable="false"><path d="M13.25 4.5a.75.75 0 0 1 1.06 0l6.4 6.4a.75.75 0 0 1 0 1.06l-6.4 6.4a.75.75 0 1 1-1.06-1.06l5.1-5.1H3a.75.75 0 0 1 0-1.5h15.35l-5.1-5.1a.75.75 0 0 1 0-1.06Z"/></svg>';
        }
    }

    function showMessage(text, type) {
        if (!messageBox) return;
        messageBox.textContent = text || '';
        messageBox.classList.remove('is-success', 'is-error');
        if (text) {
            messageBox.hidden = false;
            messageBox.classList.add(type === 'success' ? 'is-success' : 'is-error');
        } else {
            messageBox.hidden = true;
        }
    }

    function setFieldError(fieldEl, errorEl, text) {
        if (!fieldEl || !errorEl) return;
        fieldEl.classList.toggle('is-invalid', Boolean(text));
        const input = fieldEl.querySelector('input');
        if (input) {
            input.setAttribute('aria-invalid', text ? 'true' : 'false');
        }
        errorEl.textContent = text || '';
        errorEl.hidden = !text;
    }

    function clearFieldState(fieldEl, errorEl) {
        setFieldError(fieldEl, errorEl, '');
        hideMessageIfOnlyFieldIssues();
    }

    function hideCaptchaError() {
        setFieldError(captchaField, captchaError, '');
    }

    function hideMessageIfOnlyFieldIssues() {
        if (messageBox && messageBox.hidden) return;
        const hasInlineErrors = Boolean(
            (emailError && !emailError.hidden && emailError.textContent.trim()) ||
            (passwordError && !passwordError.hidden && passwordError.textContent.trim()) ||
            (captchaError && !captchaError.hidden && captchaError.textContent.trim())
        );
        if (!hasInlineErrors) {
            showMessage('', 'error');
        }
    }

    function refreshCaptcha() {
        if (!captchaImage) return;
        const bust = Date.now();
        captchaImage.src = `${routes.captcha}?t=${bust}`;
        if (captchaInput) {
            captchaInput.value = '';
            captchaInput.focus({ preventScroll: true });
        }
    }

    function updateCaptchaPlaceholder() {
        if (!captchaInput) return;
        captchaInput.placeholder = window.innerWidth <= 420
            ? 'Ingresa el código'
            : 'Ingresa el código de la imagen';
    }

    function validateClient() {
        let ok = true;
        const email = emailInput ? emailInput.value.trim() : '';
        const password = passwordInput ? passwordInput.value : '';
        const captcha = captchaInput ? captchaInput.value.trim() : '';

        setFieldError(emailField, emailError, '');
        setFieldError(passwordField, passwordError, '');
        setFieldError(captchaField, captchaError, '');
        showMessage('', 'error');

        if (!email) {
            setFieldError(emailField, emailError, 'Ingresa tu correo electrónico.');
            ok = false;
        } else if (!isValidEmail(email)) {
            setFieldError(emailField, emailError, 'Ingresa un correo válido.');
            ok = false;
        }

        if (!password) {
            setFieldError(passwordField, passwordError, 'Ingresa tu contraseña.');
            ok = false;
        }

        if (!captcha) {
            setFieldError(captchaField, captchaError, 'Ingresa el código de seguridad.');
            ok = false;
        }

        if (!ok) {
            const firstInvalid = (emailField && emailField.classList.contains('is-invalid') && emailInput)
                || (passwordField && passwordField.classList.contains('is-invalid') && passwordInput)
                || (captchaField && captchaField.classList.contains('is-invalid') && captchaInput);
            if (firstInvalid && typeof firstInvalid.focus === 'function') {
                firstInvalid.focus({ preventScroll: true });
            }
        }

        return ok;
    }

    function isValidEmail(value) {
        return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
    }

    function mapServerMessage(message) {
        const text = (message || '').toLowerCase();
        if (text.includes('código de seguridad no coincide') || text.includes('captcha') || text.includes('seguridad')) {
            return { field: 'captcha', text: message };
        }
        if (text.includes('correo')) {
            return { field: 'email', text: message };
        }
        if (text.includes('contraseña')) {
            return { field: 'password', text: message };
        }
        if (text.includes('credenciales')) {
            return { field: 'general', text: message };
        }
        return { field: 'general', text: message };
    }

    async function onSubmit(event) {
        event.preventDefault();
        if (submitting) return;

        loginSucceeded = false;

        if (!validateClient()) {
            return;
        }

        setBusy(true);
        showMessage('', 'error');

        try {
            const headers = { 'Content-Type': 'application/json' };
            if (csrfToken) {
                headers[csrfHeader] = csrfToken;
            }

            const payload = {
                email: emailInput.value.trim(),
                password: passwordInput.value,
                captcha: captchaInput ? captchaInput.value.trim() : '',
                rememberMe: !!(rememberMe && rememberMe.checked)
            };

            const response = await fetch(routes.login, {
                method: 'POST',
                headers,
                credentials: 'same-origin',
                signal: abortController.signal,
                body: JSON.stringify(payload)
            });

            let data = {};
            const raw = await response.text();
            if (raw) {
                try {
                    data = JSON.parse(raw);
                } catch (parseError) {
                    data = {};
                }
            }

            if (response.ok && data && data.success) {
                loginSucceeded = true;
                showMessage('Acceso autorizado. Redirigiendo...', 'success');
                const redirectUrl = resolveRedirectUrl(data.redirectUrl);
                window.setTimeout(() => {
                    window.location.href = redirectUrl;
                }, 250);
                return;
            }

            const serverMessage = data?.mensaje || data?.error || 'Credenciales incorrectas.';
            handleFailure(serverMessage, response.status);
        } catch (error) {
            if (error && error.name === 'AbortError') {
                return;
            }
            handleFailure('No se pudo conectar con el servidor.', 0);
        } finally {
            if (!loginSucceeded) {
                setBusy(false);
            }
        }
    }

    function handleFailure(message, status) {
        const mapped = mapServerMessage(message);

        if (mapped.field === 'email') {
            setFieldError(emailField, emailError, mapped.text);
        } else if (mapped.field === 'password') {
            setFieldError(passwordField, passwordError, mapped.text);
        } else if (mapped.field === 'captcha') {
            setFieldError(captchaField, captchaError, mapped.text);
        } else {
            showMessage(mapped.text, 'error');
        }

        if (status === 429) {
            showMessage(mapped.text || 'Demasiados intentos. Intenta nuevamente en unos minutos.', 'error');
        } else if (status === 401) {
            showMessage('Tu sesión expiró. Vuelve a iniciar sesión.', 'error');
        } else if (!mapped.text) {
            showMessage('Credenciales incorrectas.', 'error');
        }

        refreshCaptcha();
        if (mapped.field === 'captcha') {
            setFieldError(captchaField, captchaError, mapped.text);
        }
        if (captchaInput) {
            captchaInput.value = '';
        }
        const focusTarget = mapped.field === 'captcha' && captchaInput
            ? captchaInput
            : passwordInput || emailInput || captchaInput;
        if (focusTarget) {
            focusTarget.focus({ preventScroll: true });
        }
    }

    if (togglePassword && passwordInput) {
        togglePassword.innerHTML = eyeIcon();
    }
}

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initLoginPage, { once: true });
} else {
    initLoginPage();
}
