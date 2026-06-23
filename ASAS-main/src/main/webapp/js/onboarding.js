(function() {
    const ctx = String((window.ImportEase && window.ImportEase.ctx) || '').replace(/\/$/, '');
    const csrfToken = (window.ImportEase && window.ImportEase.csrfToken) || window.csrfToken || '';
    const csrfHeader = (window.ImportEase && window.ImportEase.csrfHeader) || 'X-CSRF-TOKEN';

    const productInput = document.getElementById('productInput');
    const feedback = document.getElementById('onboardingFeedback');
    const quickResult = document.getElementById('quickResult');

    document.addEventListener('DOMContentLoaded', function() {
        bindActions();
        markViewed({ silent: true });
    });

    function bindActions() {
        bindClick('startImportTop', startWizard);
        bindClick('startImportBottom', startWizard);
        bindClick('startGuideBtn', startWizard);
        bindClick('skipOnboardingTop', goDashboard);
        bindClick('skipOnboardingBottom', goDashboard);
        bindClick('learnHowBtn', function() {
            document.getElementById('como-funciona')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
        });
        bindClick('analyzeProductBtn', analyzeProduct);

        if (productInput) {
            productInput.addEventListener('keydown', function(event) {
                if (event.key === 'Enter') {
                    event.preventDefault();
                    analyzeProduct();
                }
            });
        }

        document.querySelectorAll('[data-product-example]').forEach(function(chip) {
            chip.addEventListener('click', function() {
                if (productInput) {
                    productInput.value = chip.dataset.productExample || chip.textContent.trim();
                    productInput.focus();
                }
                analyzeProduct();
            });
        });
    }

    function bindClick(id, handler) {
        const el = document.getElementById(id);
        if (el) {
            el.addEventListener('click', handler);
        }
    }

    async function markViewed(options = {}) {
        try {
            const headers = {};
            if (csrfToken) {
                headers[csrfHeader] = csrfToken;
            }
            await fetch(ctx + '/api/usuario/onboarding/marcar-visto', {
                method: 'POST',
                credentials: 'same-origin',
                headers
            });
        } catch (error) {
            if (!options.silent) {
                setFeedback('No pudimos guardar el avance del onboarding. Intenta nuevamente.');
            }
        }
    }

    async function startWizard() {
        setLoading(true);
        await markViewed();
        window.location.href = ctx + '/evaluacion.jsp?step=1';
    }

    async function goDashboard() {
        setLoading(true);
        await markViewed();
        window.location.href = ctx + '/dashboard.jsp';
    }

    async function analyzeProduct() {
        const producto = productInput ? productInput.value.trim() : '';
        if (!producto) {
            setFeedback('Ingresa un producto para analizarlo.');
            productInput?.focus();
            return;
        }

        setFeedback('Analizando tu producto...');
        setLoading(true, 'analyzeProductBtn');

        try {
            const response = await fetch(ctx + '/api/usuario/onboarding/analizar?producto=' + encodeURIComponent(producto), {
                method: 'GET',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });
            const data = await response.json();

            if (!response.ok || !data.success) {
                setFeedback(data.mensaje || 'No encontramos una sugerencia suficiente para este producto.');
                return;
            }

            renderResult(data);
            setFeedback('');
            quickResult?.scrollIntoView({ behavior: 'smooth', block: 'start' });
        } catch (error) {
            setFeedback('No pudimos analizar el producto en este momento.');
        } finally {
            setLoading(false, 'analyzeProductBtn');
        }
    }

    function renderResult(data) {
        text('resultProduct', data.producto || 'Producto analizado');
        text('resultHsCode', data.hsCode || '-');
        text('resultConfidence', data.confianza || 'Referencial');
        text('resultTaxes', data.tributosEstimados || '0.00');
        text('resultRisk', data.riesgo || 'Bajo');
        text('resultDocsCount', data.documentosCount || 0);

        const restriction = data.restriccion || {};
        text('resultRestriction', restriction.aplica ? String(restriction.entidad || 'Revisar permiso') : 'Sin alerta directa');

        const docs = Array.isArray(data.documentosNecesarios) ? data.documentosNecesarios : [];
        const docNames = docs.map((doc) => doc.nombre).filter(Boolean).slice(0, 3);
        text('resultDocs', docNames.length ? docNames.join(', ') : 'Checklist documental');

        if (quickResult) {
            quickResult.hidden = false;
        }
    }

    function text(id, value) {
        const el = document.getElementById(id);
        if (el) {
            el.textContent = String(value);
        }
    }

    function setFeedback(message) {
        if (feedback) {
            feedback.textContent = message || '';
        }
    }

    function setLoading(isLoading, buttonId) {
        const ids = buttonId ? [buttonId] : ['startImportTop', 'startImportBottom', 'startGuideBtn', 'skipOnboardingTop', 'skipOnboardingBottom'];
        ids.forEach(function(id) {
            const button = document.getElementById(id);
            if (button) {
                button.disabled = isLoading;
                button.style.opacity = isLoading ? '0.72' : '';
                button.style.pointerEvents = isLoading ? 'none' : '';
            }
        });
    }
})();
