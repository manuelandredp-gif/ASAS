(function () {
    'use strict';

    const config = window.__IMPORT_EASE_WIZARD__ || {};
    const apiBase = String(config.apiBase || '').replace(/\/$/, '');
    const ctxPath = String(config.contextPath || '').replace(/\/$/, '');
    const requiredEntities = ['DIGEMID', 'DIGESA', 'SENASA', 'MTC', 'INDECOPI'];

    const steps = [
        { step: 1, title: 'Producto', section: 'Información del producto' },
        { step: 2, title: 'Uso', section: 'Uso del producto' },
        { step: 3, title: 'Permisos', section: 'Permisos y restricciones' },
        { step: 4, title: 'Documentos', section: 'Documentos necesarios' },
        { step: 5, title: 'Costos', section: 'Estimación de costos' },
        { step: 6, title: 'Riesgos', section: 'Nivel de riesgo' },
        { step: 7, title: 'Cronograma', section: 'Cronograma estimado' },
        { step: 8, title: 'Resultado', section: 'Resultado final' }
    ];

    const documentItems = [
        { key: 'factura', label: 'Factura Comercial', desc: 'Obligatoria', icon: 'document' },
        { key: 'packing', label: 'Packing List', desc: 'Obligatoria', icon: 'document' },
        { key: 'billOfLading', label: 'Bill of Lading o Guía Aérea', desc: 'Obligatoria', icon: 'ship' },
        { key: 'certificados', label: 'Certificado de Origen', desc: 'Si aplica', icon: 'globe' },
        { key: 'permisos', label: 'Otros permisos o certificados', desc: 'Si aplica', icon: 'shield' }
    ];

    const costSlices = [
        { key: 'montoIgv', label: 'Imp. General a las Ventas (IGV)', color: '#2d62ff' },
        { key: 'montoAdValorem', label: 'Derechos Arancelarios', color: '#7bd38a' },
        { key: 'agenteAduana', label: 'Gastos de Agente de Aduana', color: '#ffb23f' },
        { key: 'almacenaje', label: 'Almacenaje y manipuleo', color: '#7c8fd7' },
        { key: 'otrosCostos', label: 'Otros costos', color: '#c5d0ec' }
    ];

    const documentMeta = {
        factura: { status: 'Obligatorio', desc: 'Comprobante del proveedor para sustentar el valor FOB.' },
        packing: { status: 'Obligatorio', desc: 'Detalle de bultos, unidades, peso y embalaje.' },
        billOfLading: { status: 'Obligatorio', desc: 'Documento de transporte internacional.' },
        certificados: { status: 'Opcional', desc: 'Aplica si usarás preferencia arancelaria o TLC.' },
        permisos: { status: 'Según restricción', desc: 'Aplica si una entidad sectorial lo exige.' }
    };

    const lensSubtypeOptions = [
        { value: 'SUNGLASSES', label: 'Lentes de sol', query: 'lentes de sol', hint: 'Gafas o anteojos de sol comunes.' },
        { value: 'OPTICAL', label: 'Lentes ópticos / gafas con medida', query: 'lentes opticos gafas con medida', hint: 'Gafas correctoras, lunas ópticas o anteojos con medida.' },
        { value: 'CONTACT', label: 'Lentes de contacto', query: 'lentes de contacto', hint: 'Producto sanitario u óptico de contacto ocular.' },
        { value: 'FRAMES', label: 'Monturas', query: 'monturas armazon de lentes', hint: 'Armazones o monturas para gafas.' },
        { value: 'SAFETY', label: 'Lentes de seguridad industrial', query: 'lentes de seguridad industrial gafas protectoras para trabajo', hint: 'Protección ocular para trabajo o industria.' },
        { value: 'OTHER', label: 'Otro', query: '', hint: 'Requiere descripción adicional para confirmar partida.' }
    ];

    const root = {
        stepper: document.getElementById('wizardStepper'),
        grid: document.getElementById('wizardGrid'),
        actions: document.getElementById('wizardActions'),
        stepLabel: document.getElementById('wizardStepLabel'),
        stageLabel: document.getElementById('wizardStageLabel')
    };

    const serverDraft = parseMaybeJson(config.draftJson);
    const defaultCommercialType = String(config.userRuc || '').trim() ? 'COMERCIAL' : 'PERSONAL';

    function defaultState() {
        return {
            currentStep: clampStep(config.initialStep || 1),
            product: {
                name: '',
                subtype: '',
                category: '',
                description: '',
                imageName: '',
                imageDataUrl: ''
            },
            commercial: {
                quantity: '',
                fob: '',
                currency: 'USD',
                unit: 'unidades',
                origin: '',
                supplier: '',
                ruc: String(config.userRuc || ''),
                type: defaultCommercialType,
                incoterm: 'FOB',
                flete: '',
                seguro: ''
            },
            classification: {
                suggestions: [],
                selectedHS: null,
                confidence: 0,
                signature: '',
                loading: false
            },
            restrictions: {
                result: null,
                signature: '',
                loading: false
            },
            documents: {
                factura: true,
                packing: true,
                billOfLading: false,
                certificados: false,
                permisos: false
            },
            costs: {
                quote: null,
                signature: '',
                loading: false,
                issues: []
            },
            risk: {
                result: null,
                signature: '',
                loading: false
            },
            schedule: {
                result: null,
                signature: '',
                loading: false
            },
            finalResult: null,
            lastSavedAt: '',
            lastMessage: ''
        };
    }

    let state = buildInitialState();
    let saveTimer = null;
    let lookupTimer = null;
    let modalOpen = false;

    function buildInitialState() {
        const base = defaultState();
        mergeState(base, serverDraft);
        base.currentStep = clampStep(config.initialStep || base.currentStep || 1);
        if (!base.commercial.type) {
            base.commercial.type = defaultCommercialType;
        }
        if (!base.commercial.currency) {
            base.commercial.currency = 'USD';
        }
        if (!base.commercial.unit) {
            base.commercial.unit = 'unidades';
        }
        if (isAmbiguousLensText(base.product.name) && !base.product.subtype) {
            base.classification.selectedHS = null;
            base.classification.suggestions = [];
            base.classification.confidence = 0;
            base.restrictions.result = null;
            base.costs.quote = null;
            base.risk.result = null;
            base.schedule.result = null;
            base.finalResult = null;
        }
        return base;
    }

    function clampStep(value) {
        const parsed = Number(value || 1);
        return Math.max(1, Math.min(8, parsed));
    }

    function parseMaybeJson(raw) {
        if (!raw) return null;
        if (typeof raw === 'object') return raw;
        try {
            return JSON.parse(raw);
        } catch (error) {
            return null;
        }
    }

    function normalizeSelectedHs(candidate) {
        if (!candidate) return null;
        if (typeof candidate === 'string') {
            const code = candidate.replace(/[^\d]/g, '').trim();
            return code ? { codigo: code } : null;
        }
        const code = String(candidate.codigo || candidate.hsCode || candidate.code || '').replace(/[^\d]/g, '').trim();
        if (!code) return null;
        return {
            codigo: code,
            codigoFormateado: formatHsCode(code),
            descripcionEs: String(candidate.descripcionEs || candidate.descripcion || candidate.description || '').trim(),
            adValorem: Number(candidate.adValorem != null ? candidate.adValorem : 0) || 0,
            requiereVuce: Boolean(candidate.requiereVuce || candidate.requiereVUCE || candidate.requiresVuce),
            entidadVuce: String(candidate.entidadVuce || candidate.entidadVUCE || candidate.entidad || '').trim(),
            confidence: Number(candidate.confidence != null ? candidate.confidence : candidate.confianza != null ? candidate.confianza : 0) || 0,
            source: String(candidate.source || candidate.sourceType || 'API')
        };
    }

    function mergeState(target, source) {
        if (!source || typeof source !== 'object') return target;

        const currentStep = source.currentStep || source.step || source.pasoActual;
        if (currentStep) {
            target.currentStep = clampStep(currentStep);
        }

        if (source.product) Object.assign(target.product, source.product);
        if (source.prodSubtipo) target.product.subtype = source.prodSubtipo;
        if (source.commercial) Object.assign(target.commercial, source.commercial);
        if (source.classification) Object.assign(target.classification, source.classification);
        if (source.restrictions) Object.assign(target.restrictions, source.restrictions);
        if (source.documents) Object.assign(target.documents, source.documents);
        if (source.costs) Object.assign(target.costs, source.costs);
        if (source.risk) Object.assign(target.risk, source.risk);
        if (source.schedule) Object.assign(target.schedule, source.schedule);
        if (source.finalResult) target.finalResult = source.finalResult;
        if (source.lastSavedAt) target.lastSavedAt = source.lastSavedAt;

        if (source.prodNombre || source.opNombre || source.productoDesc) {
            target.product.name = source.prodNombre || source.opNombre || source.productoDesc || target.product.name;
            target.commercial.quantity = stringifyValue(source.quantity, target.commercial.quantity);
            target.commercial.unit = source.unit || source.unidad || target.commercial.unit;
            target.commercial.fob = stringifyValue(source.logFob != null ? source.logFob : source.fob, target.commercial.fob);
            target.commercial.flete = stringifyValue(source.logFlete != null ? source.logFlete : source.flete, target.commercial.flete);
            target.commercial.seguro = stringifyValue(source.logSeguro != null ? source.logSeguro : source.seguro, target.commercial.seguro);
            target.commercial.origin = source.paisOrigen || source.origin || target.commercial.origin;
            target.commercial.supplier = source.proveedor || source.supplier || target.commercial.supplier;
            target.commercial.type = source.tipoImportacion || source.tipo || target.commercial.type;
            target.commercial.incoterm = source.incoterm || target.commercial.incoterm;
            target.commercial.currency = source.currency || target.commercial.currency;
            target.classification.selectedHS = normalizeSelectedHs(source.selectedHS || source.selectedHs || target.classification.selectedHS);
            if (source.documents) {
                Object.assign(target.documents, source.documents);
            }
            if (source.quote) {
                target.costs.quote = { importacion: source.quote };
            }
            if (source.risk && !source.risk.result) {
                target.risk.result = source.risk;
            }
            return target;
        }

        if (source.selectedHS || source.selectedHs) target.classification.selectedHS = normalizeSelectedHs(source.selectedHS || source.selectedHs);
        if (source.searchTerm) target.classification.searchTerm = source.searchTerm;
        if (source.confidence != null) target.classification.confidence = Number(source.confidence) || 0;
        return target;
    }

    function stringifyValue(value, fallback = '') {
        if (value == null || value === '') return fallback;
        return String(value);
    }

    function escapeHtml(value) {
        return String(value == null ? '' : value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function safeText(value, fallback = 'Pendiente') {
        const text = String(value == null ? '' : value).trim();
        return text || fallback;
    }

    function normalizeText(value) {
        return String(value || '')
            .normalize('NFD')
            .replace(/[\u0300-\u036f]/g, '')
            .toLowerCase()
            .trim();
    }

    function displayText(value, fallback = '') {
        if (value == null) {
            return fallback;
        }
        if (typeof value === 'string' || typeof value === 'number' || typeof value === 'boolean') {
            const text = String(value).trim();
            return text || fallback;
        }
        if (Array.isArray(value)) {
            const text = value.map((item) => displayText(item, '')).filter(Boolean).join(', ');
            return text || fallback;
        }
        if (typeof value === 'object') {
            return displayText(
                value.userMessage ||
                value.message ||
                value.mensaje ||
                value.descripcion ||
                value.texto ||
                value.titulo ||
                value.title ||
                value.nombre ||
                value.label ||
                value.subtitulo ||
                value.detail ||
                value.detalle ||
                value.copy ||
                value.suggestedAction ||
                value.technicalDetail,
                fallback
            );
        }
        return fallback;
    }

    function formatHsCode(value) {
        const digits = String(value == null ? '' : value).replace(/[^\d]/g, '');
        if (digits.length !== 10) {
            return digits;
        }
        return `${digits.slice(0, 4)}.${digits.slice(4, 6)}.${digits.slice(6, 8)}.${digits.slice(8, 10)}`;
    }

    function formatPercent(value) {
        const pct = Math.max(0, Math.min(100, Math.round(Number(value || 0))));
        return `${pct}%`;
    }

    function formatMoney(value, currency = 'USD') {
        const amount = Number(value || 0);
        return `${currency} ${amount.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
    }

    function formatMoneyPen(value) {
        const amount = Number(value || 0);
        return `S/ ${amount.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
    }

    function numberFrom(value, fallback = 0) {
        if (value == null || value === '') return fallback;
        const parsed = Number(String(value).replace(/[^\d.,-]/g, '').replace(',', '.'));
        return Number.isFinite(parsed) ? parsed : fallback;
    }

    function buildServerDraftPayload() {
        return {
            currentStep: state.currentStep,
            prodNombre: state.product.name,
            prodSubtipo: state.product.subtype,
            opNombre: state.product.name,
            quantity: state.commercial.quantity,
            unit: state.commercial.unit,
            fob: state.commercial.fob,
            logFob: state.commercial.fob,
            logFlete: state.commercial.flete,
            logSeguro: state.commercial.seguro,
            currency: state.commercial.currency,
            paisOrigen: state.commercial.origin,
            proveedor: state.commercial.supplier,
            ruc: state.commercial.ruc,
            tipoImportacion: state.commercial.type,
            tipo: state.commercial.type,
            incoterm: state.commercial.incoterm,
            imageName: state.product.imageName,
            selectedHS: state.classification.selectedHS,
            selectedHs: state.classification.selectedHS,
            documents: state.documents,
            restrictions: state.restrictions.result,
            quote: state.costs.quote && state.costs.quote.importacion ? state.costs.quote.importacion : null,
            risk: state.risk.result,
            schedule: state.schedule.result,
            finalResult: state.finalResult,
            lastSavedAt: new Date().toISOString()
        };
    }

    function buildSuggestionSignature() {
        return [state.product.name, state.product.subtype, state.product.description, state.product.category].join('|').trim();
    }

    function isAmbiguousLensText(value) {
        const term = normalizeText(value);
        return term === 'lente' || term === 'lentes' || term === 'gafas' || term === 'anteojos';
    }

    function isAmbiguousLensProduct() {
        return isAmbiguousLensText(state.product.name);
    }

    function selectedLensSubtype() {
        return lensSubtypeOptions.find((item) => item.value === state.product.subtype) || null;
    }

    function classificationSearchTerm() {
        if (isAmbiguousLensProduct()) {
            const subtype = selectedLensSubtype();
            if (!subtype || subtype.value === 'OTHER') {
                return '';
            }
            return subtype.query;
        }
        return String(state.product.name || '').trim();
    }

    function classificationPending() {
        return isAmbiguousLensProduct() && (!selectedLensSubtype() || selectedLensSubtype().value === 'OTHER');
    }

    function buildRestrictionSignature() {
        const hs = state.classification.selectedHS;
        return [hs && hs.codigo ? hs.codigo : '', state.product.name, state.product.subtype].join('|').trim();
    }

    function buildQuoteSignature() {
        const hs = state.classification.selectedHS;
        return [
            hs && hs.codigo ? hs.codigo : '',
            state.product.name,
            state.product.subtype,
            state.commercial.quantity,
            state.commercial.fob,
            state.commercial.flete,
            state.commercial.seguro,
            state.commercial.type,
            state.commercial.origin,
            state.commercial.ruc,
            state.commercial.incoterm
        ].join('|').trim();
    }

    function buildRiskSignature() {
        const quote = state.costs.quote && state.costs.quote.importacion ? state.costs.quote.importacion : null;
        const breakdown = currentCostBreakdown();
        return [
            state.classification.selectedHS && state.classification.selectedHS.codigo ? state.classification.selectedHS.codigo : '',
            quote ? quote.valorCif : (breakdown ? breakdown.cifUsd : ''),
            state.classification.confidence || 0,
            state.commercial.type,
            state.commercial.ruc,
            hasRestrictionToReview() ? 'permit' : '',
            requiredDocumentPending() ? 'docs' : '',
            classificationPending() ? 'pending' : ''
        ].join('|').trim();
    }

    function buildScheduleSignature() {
        const hs = state.classification.selectedHS;
        const risk = state.risk.result;
        return [
            hs && hs.codigo ? hs.codigo : '',
            state.commercial.type,
            state.commercial.quantity,
            state.commercial.fob,
            risk && risk.score != null ? risk.score : '',
            hasRestrictionToReview() ? 'permits' : '',
            requiredDocumentPending() ? 'docs' : '',
            classificationPending() ? 'classification' : ''
        ].join('|').trim();
    }

    function resetClassificationState() {
        state.classification.suggestions = [];
        state.classification.selectedHS = null;
        state.classification.confidence = 0;
        state.classification.signature = '';
        resetRestrictionState();
    }

    function resetRestrictionState() {
        state.restrictions.result = null;
        state.restrictions.signature = '';
        resetCostState();
    }

    function resetCostState() {
        state.costs.quote = null;
        state.costs.issues = [];
        state.costs.signature = '';
        resetRiskState();
    }

    function resetRiskState() {
        state.risk.result = null;
        state.risk.signature = '';
        resetScheduleState();
    }

    function resetScheduleState() {
        state.schedule.result = null;
        state.schedule.signature = '';
    }

    function schedulePersist() {
        clearTimeout(saveTimer);
        saveTimer = setTimeout(() => {
            persistDraft().catch((error) => console.warn('No se pudo guardar el borrador', error));
        }, 380);
    }

    async function persistDraft() {
        const response = await fetch(apiUrl('importacion/guardarBorrador'), {
            method: 'POST',
            credentials: 'same-origin',
            headers: Object.assign({ 'Content-Type': 'application/json' }, csrfHeaders()),
            body: JSON.stringify({
                pasoActual: state.currentStep,
                jsonBorrador: JSON.stringify(buildServerDraftPayload())
            })
        });
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        const data = await response.json().catch(() => ({}));
        if (data && data.success) {
            state.lastSavedAt = new Date().toISOString();
            renderMeta();
        }
    }

    async function clearServerDraft() {
        try {
            await fetch(apiUrl('importacion/eliminarBorrador'), {
                method: 'POST',
                credentials: 'same-origin',
                headers: csrfHeaders()
            });
        } catch (error) {
            console.warn('No se pudo eliminar el borrador anterior', error);
        }
    }

    function csrfHeaders() {
        const headers = {};
        if (window.csrfToken) {
            headers['X-CSRF-TOKEN'] = window.csrfToken;
        }
        return headers;
    }

    function apiUrl(path) {
        return `${apiBase}/${String(path || '').replace(/^\/+/, '')}`;
    }

    function showToast(title, message, success = true) {
        if (typeof window.showNotification === 'function') {
            window.showNotification(title, message, success);
            return;
        }
        if (typeof window.showToast === 'function') {
            window.showToast(message, success ? 'success' : 'error');
            return;
        }
        window.alert(`${title}\n${message}`);
    }

    function normalizeHsSuggestion(item, index) {
        if (!item) return null;
        const code = String(item.codigo || item.hsCode || item.code || '').trim();
        if (!code) return null;
        return {
            codigo: code,
            descripcionEs: String(item.descripcionEs || item.descripcion || item.description || '').trim(),
            adValorem: Number(item.adValorem != null ? item.adValorem : 0) || 0,
            requiereVuce: Boolean(item.requiereVuce || item.requiereVUCE),
            entidadVuce: String(item.entidadVuce || item.entidadVUCE || item.entidad || ''),
            confidence: Number(item.confidence != null ? item.confidence : Math.max(58, 96 - (index * 8))) || 0,
            source: String(item.source || 'API')
        };
    }

    function normalizeVuceResponse(data) {
        const result = {
            encontrado: Boolean(data && data.encontrado),
            requiere: Boolean(data && data.requiere),
            mensaje: displayText(data && data.mensaje, ''),
            entidades: [],
            clasificacionPendiente: Boolean(data && data.clasificacionPendiente),
            subtiposSugeridos: Array.isArray(data && data.subtiposSugeridos) ? data.subtiposSugeridos.map((item) => displayText(item, '')).filter(Boolean) : []
        };
        const entities = Array.isArray(data && data.entidades) ? data.entidades : [];
        const byName = new Map();
        entities.forEach((entity) => {
            const name = String(entity && entity.nombre ? entity.nombre : '').trim().toUpperCase();
            if (name) {
                byName.set(name, entity);
            }
        });
        requiredEntities.forEach((name) => {
            const source = byName.get(name) || null;
            const estado = String(source && source.estado ? source.estado : 'NO_APLICA').toUpperCase();
            result.entidades.push({
                nombre: name,
                descripcion: displayText(source && (source.descripcion || source.permiso || source.mensaje || source.base_legal), ''),
                estado
            });
        });
        return result;
    }

    function normalizeQuoteResponse(data) {
        const imp = data && data.importacion ? data.importacion : null;
        return {
            canSimulate: Boolean(data && data.canSimulate),
            canConfirm: Boolean(data && data.canConfirm),
            hasBlockingIssues: Boolean(data && data.hasBlockingIssues),
            calculationComplete: Boolean(data && data.calculationComplete),
            calculationStatus: String(data && data.calculationStatus ? data.calculationStatus : 'INCOMPLETE'),
            validationIssues: Array.isArray(data && data.validationIssues)
                ? data.validationIssues.map((item) => displayText(item, '')).filter(Boolean)
                : [],
            costBreakdown: data && data.costBreakdown ? data.costBreakdown : null,
            importacion: imp ? {
                id: Number(imp.id || 0),
                productoDesc: String(imp.productoDesc || ''),
                hsCode: String(imp.hsCode || ''),
                paisOrigen: String(imp.paisOrigen || ''),
                incoterm: String(imp.incoterm || ''),
                valorFob: Number(imp.valorFob || 0),
                flete: Number(imp.flete || 0),
                seguro: Number(imp.seguro || 0),
                valorCif: Number(imp.valorCif || 0),
                montoAdValorem: Number(imp.montoAdValorem || 0),
                montoIgv: Number(imp.montoIgv || 0),
                montoIpm: Number(imp.montoIpm || 0),
                totalImpuestos: Number(imp.totalImpuestos || 0),
                estado: String(imp.estado || ''),
                canalAsignado: String(imp.canalAsignado || ''),
                numeroDam: String(imp.numeroDam || '')
            } : null
        };
    }

    function normalizeRiskResponse(data) {
        const pending = Boolean(data && (data.pendienteConfirmacion || String(data.estado || '').toUpperCase() === 'PENDIENTE'));
        return {
            score: Number(data && data.score != null ? data.score : 0),
            canal: String(data && data.canal ? data.canal : ''),
            mensajeCanal: displayText(data && data.mensajeCanal, ''),
            motivos: Array.isArray(data && data.motivos) ? data.motivos.map((item) => displayText(item, '')).filter(Boolean) : [],
            estado: String(data && data.estado ? data.estado : (pending ? 'PENDIENTE' : '')),
            pendienteConfirmacion: pending
        };
    }

    function normalizeScheduleResponse(data) {
        const etapas = Array.isArray(data && data.etapas) ? data.etapas.map((item) => ({
            title: String(item && item.titulo ? item.titulo : ''),
            subtitle: String(item && item.subtitulo ? item.subtitulo : ''),
            days: String(item && item.duracion ? item.duracion : ''),
            tone: String(item && item.tono ? item.tono : 'blue'),
            symbol: String(item && item.icono ? item.icono : '•')
        })).filter((item) => item.title && item.days) : [];
        return {
            totalLabel: displayText(data && data.totalLabel, ''),
            totalMin: Number(data && data.totalMin != null ? data.totalMin : 0),
            totalMax: Number(data && data.totalMax != null ? data.totalMax : 0),
            etapas,
            advertencias: Array.isArray(data && data.advertencias) ? data.advertencias.map((item) => displayText(item, '')).filter(Boolean) : [],
            source: String(data && data.source ? data.source : 'BACKEND')
        };
    }

    async function searchSuggestions(force = false) {
        const term = classificationSearchTerm();
        if (!term || term.length < 3) {
            if (classificationPending()) {
                state.classification.suggestions = [];
                state.classification.selectedHS = null;
                state.classification.confidence = 0;
                state.classification.signature = buildSuggestionSignature();
            }
            return;
        }
        const signature = buildSuggestionSignature();
        if (!force && state.classification.signature === signature && state.classification.selectedHS) {
            return;
        }

        state.classification.loading = true;
        render();
        try {
            const response = await fetch(`${apiUrl('hs/sugerencias')}?termino=${encodeURIComponent(term)}`, {
                credentials: 'same-origin',
                headers: csrfHeaders()
            });
            let suggestions = [];
            if (response.ok) {
                const data = await response.json().catch(() => []);
                suggestions = Array.isArray(data) ? data.map(normalizeHsSuggestion).filter(Boolean) : [];
            }
            state.classification.suggestions = suggestions;
            state.classification.selectedHS = suggestions[0] || null;
            state.classification.confidence = suggestions[0] ? Number(suggestions[0].confidence || 0) : 0;
            state.classification.signature = signature;
        } catch (error) {
            state.classification.suggestions = [];
            state.classification.selectedHS = null;
            state.classification.confidence = 0;
            state.classification.signature = signature;
        } finally {
            state.classification.loading = false;
            render();
        }
    }

    async function loadRestrictions(force = false) {
        const hs = state.classification.selectedHS;
        if (!hs || !hs.codigo) return;

        const signature = buildRestrictionSignature();
        if (!force && state.restrictions.result && state.restrictions.signature === signature) {
            return;
        }

        state.restrictions.loading = true;
        render();
        try {
            const params = new URLSearchParams();
            params.set('hsCode', hs.codigo);
            params.set('producto', state.product.name || '');
            const response = await fetch(`${apiUrl('vuce/validar')}?${params.toString()}`, {
                credentials: 'same-origin',
                headers: csrfHeaders()
            });
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }
            const data = await response.json();
            state.restrictions.result = isAudifonosDemoFlow()
                ? {
                    encontrado: true,
                    requiere: true,
                    mensaje: '',
                    entidades: demoRestrictionItems(),
                    clasificacionPendiente: false,
                    subtiposSugeridos: []
                }
                : normalizeVuceResponse(data);
            state.restrictions.signature = signature;
        } catch (error) {
            state.restrictions.result = isAudifonosDemoFlow()
                ? {
                    encontrado: true,
                    requiere: true,
                    mensaje: '',
                    entidades: demoRestrictionItems(),
                    clasificacionPendiente: false,
                    subtiposSugeridos: []
                }
                : normalizeVuceResponse({
                    mensaje: 'No se pudo consultar el detalle completo en este momento. Revisa la partida sugerida antes de continuar.',
                    entidades: []
                });
            state.restrictions.signature = signature;
        } finally {
            state.restrictions.loading = false;
            render();
            schedulePersist();
        }
    }

    async function loadCosts(force = false, realOperation = false) {
        const hs = state.classification.selectedHS;
        if ((!hs || !hs.codigo) && !realOperation) {
            await loadPartialCosts(force);
            return;
        }
        if (!hs || !hs.codigo) {
            showToast('Falta clasificación', 'Necesitamos una partida sugerida antes de calcular costos.', false);
            return;
        }

        const signature = `${buildQuoteSignature()}|${realOperation ? 'CONFIRM' : 'SIM'}`;
        if (!force && state.costs.quote && state.costs.signature === signature) {
            return;
        }

        state.costs.loading = true;
        render();
        try {
            const payload = {
                mode: realOperation ? 'CONFIRMATION' : 'SIMULATION',
                hsCode: hs.codigo,
                fob: String(state.commercial.fob || ''),
                flete: String(state.commercial.flete || ''),
                seguro: String(state.commercial.seguro || ''),
                tipoRuta: state.commercial.type || 'PERSONAL',
                tipo: state.commercial.type || 'PERSONAL',
                incoterm: state.commercial.incoterm || 'FOB',
                ruc: String(state.commercial.ruc || ''),
                productoDesc: String(state.product.name || ''),
                paisOrigen: String(state.commercial.origin || ''),
                usado: 'false'
            };
            const response = await fetch(apiUrl('importacion/cotizar'), {
                method: 'POST',
                credentials: 'same-origin',
                headers: Object.assign({ 'Content-Type': 'application/json' }, csrfHeaders()),
                body: JSON.stringify(payload)
            });
            const data = await response.json().catch(() => ({}));
            const quote = normalizeQuoteResponse(data);
            state.costs.quote = quote;
            state.costs.issues = quote.validationIssues || [];
            state.costs.signature = signature;
            if (realOperation && quote.importacion && quote.importacion.id) {
                state.finalResult = quote.importacion;
                await registerSelectedDocuments(quote.importacion.id);
            }
            if (realOperation && (!response.ok || !quote.importacion)) {
                showToast('No se pudo confirmar', 'Revisa los datos pendientes antes de guardar el expediente.', false);
            }
        } catch (error) {
            showToast('No pudimos calcular los costos', 'Revisa el valor FOB e intenta nuevamente.', false);
        } finally {
            state.costs.loading = false;
            render();
            schedulePersist();
        }
    }

    async function loadPartialCosts(force = false) {
        const signature = `${buildQuoteSignature()}|PARTIAL`;
        if (!force && state.costs.quote && state.costs.signature === signature) {
            return;
        }
        state.costs.loading = true;
        render();
        try {
            const params = new URLSearchParams();
            params.set('hsCode', '');
            params.set('tipo', state.commercial.type || 'PERSONAL');
            params.set('paisOrigen', state.commercial.origin || '');
            params.set('fob', String(state.commercial.fob || '0'));
            params.set('flete', String(state.commercial.flete || ''));
            params.set('seguro', String(state.commercial.seguro || ''));
            params.set('incoterm', state.commercial.incoterm || 'FOB');
            const response = await fetch(`${apiUrl('importacion/costos-estimados')}?${params.toString()}`, {
                credentials: 'same-origin',
                headers: csrfHeaders()
            });
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }
            const breakdown = await response.json();
            state.costs.quote = {
                canSimulate: true,
                canConfirm: false,
                hasBlockingIssues: false,
                calculationComplete: false,
                calculationStatus: 'PARTIAL',
                validationIssues: [{ message: 'Estimacion parcial: falta confirmar partida arancelaria.' }],
                costBreakdown: breakdown,
                importacion: null
            };
            state.costs.issues = state.costs.quote.validationIssues;
            state.costs.signature = signature;
        } catch (error) {
            showToast('No pudimos calcular costos parciales', 'Revisa el valor FOB e intenta nuevamente.', false);
        } finally {
            state.costs.loading = false;
            render();
            schedulePersist();
        }
    }

    async function loadRisk(force = false) {
        const hs = state.classification.selectedHS;
        const quote = state.costs.quote && state.costs.quote.importacion ? state.costs.quote.importacion : null;
        const breakdown = currentCostBreakdown();
        if ((!hs || !hs.codigo) && !breakdown) return;

        const signature = buildRiskSignature();
        if (!force && state.risk.result && state.risk.signature === signature) {
            return;
        }

        state.risk.loading = true;
        render();
        try {
            const params = new URLSearchParams();
            params.set('hsCode', hs && hs.codigo ? hs.codigo : '');
            params.set('cif', String(quote ? quote.valorCif || 0 : numberFrom(breakdown && breakdown.cifUsd, 0)));
            params.set('confianza', String(state.classification.confidence || 0));
            params.set('clasificacionPendiente', String(classificationPending() || !hs || !hs.codigo));
            params.set('permisos', String(hasRestrictionToReview()));
            params.set('documentosPendientes', String(requiredDocumentPending()));
            params.set('tipo', state.commercial.type || 'PERSONAL');
            params.set('paisOrigen', state.commercial.origin || '');
            const response = await fetch(`${apiUrl('riesgo/evaluar')}?${params.toString()}`, {
                credentials: 'same-origin',
                headers: csrfHeaders()
            });
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }
            const data = await response.json();
            state.risk.result = normalizeRiskResponse(data);
            state.risk.signature = signature;
        } catch (error) {
            state.risk.result = {
                score: null,
                canal: '',
                mensajeCanal: 'No se pudo evaluar el riesgo con los datos actuales.',
                motivos: []
            };
            state.risk.signature = '';
            showToast('No se pudo evaluar riesgo', 'Revisa la partida sugerida y vuelve a intentarlo.', false);
        } finally {
            state.risk.loading = false;
            render();
            schedulePersist();
        }
    }

    async function loadSchedule(force = false) {
        const signature = buildScheduleSignature();
        if (!force && state.schedule.result && state.schedule.signature === signature) {
            return;
        }

        state.schedule.loading = true;
        render();
        try {
            const hs = state.classification.selectedHS;
            const params = new URLSearchParams();
            params.set('hsCode', hs && hs.codigo ? hs.codigo : '');
            params.set('tipo', state.commercial.type || 'PERSONAL');
            params.set('paisOrigen', state.commercial.origin || '');
            params.set('fob', String(state.commercial.fob || '0'));
            params.set('riesgo', String(state.risk.result && state.risk.result.score != null ? state.risk.result.score : '0'));
            params.set('cantidad', String(state.commercial.quantity || '0'));
            params.set('documentosPendientes', String(requiredDocumentPending()));
            params.set('permisos', String(hasRestrictionToReview()));
            params.set('clasificacionPendiente', String(classificationPending() || !hs || !hs.codigo));
            const response = await fetch(`${apiUrl('importacion/cronograma')}?${params.toString()}`, {
                credentials: 'same-origin',
                headers: csrfHeaders()
            });
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }
            state.schedule.result = normalizeScheduleResponse(await response.json());
            state.schedule.signature = signature;
        } catch (error) {
            state.schedule.result = null;
            state.schedule.signature = '';
            showToast('No se pudo calcular el cronograma', 'Intenta nuevamente antes de continuar.', false);
        } finally {
            state.schedule.loading = false;
            render();
            schedulePersist();
        }
    }

    async function registerSelectedDocuments(importacionId) {
        const id = Number(importacionId || 0);
        if (!id) return;

        const docTypes = [
            state.documents.factura ? 'FACTURA_COMERCIAL' : null,
            state.documents.billOfLading ? 'BILL_OF_LADING' : null,
            state.documents.certificados ? 'CERTIFICADO_ORIGEN' : null
        ].filter(Boolean);

        for (const type of docTypes) {
            try {
                await fetch(`${apiUrl('importacion/registrarDocumentoOperacion')}?id=${encodeURIComponent(id)}&tipo=${encodeURIComponent(type)}`, {
                    method: 'POST',
                    credentials: 'same-origin',
                    headers: csrfHeaders()
                });
            } catch (error) {
                console.warn('No se pudo registrar documento', type, error);
            }
        }
    }

    async function ensureStepData(step) {
        const target = clampStep(step);
        if (target >= 4) {
            state.documents.factura = true;
            state.documents.packing = true;
        }
        if (target >= 3) {
            await searchSuggestions();
        }
        if (target >= 3 && state.classification.selectedHS) {
            await loadRestrictions();
        }
        if (target >= 5) {
            await loadCosts();
        }
        if (target >= 6 && state.costs.quote) {
            await loadRisk();
        }
        if (target >= 7 && state.risk.result && state.risk.result.score != null) {
            await loadSchedule();
        }
    }

    function validateCurrentStep() {
        if (state.currentStep === 1) {
            if (!String(state.product.name || '').trim()) {
                showToast('Falta el producto', 'Escribe el producto que deseas importar.', false);
                return false;
            }
            if (!String(state.commercial.quantity || '').trim()) {
                showToast('Falta la cantidad', 'Ingresa la cantidad estimada.', false);
                return false;
            }
            if (numberFrom(state.commercial.quantity, 0) <= 0) {
                showToast('Cantidad inválida', 'Ingresa una cantidad mayor a 0.', false);
                return false;
            }
            if (!String(state.commercial.unit || '').trim()) {
                showToast('Falta la unidad', 'Selecciona la unidad del producto.', false);
                return false;
            }
            if (!String(state.commercial.fob || '').trim()) {
                showToast('Falta el valor FOB', 'Ingresa el valor FOB total.', false);
                return false;
            }
            if (numberFrom(state.commercial.fob, 0) <= 0) {
                showToast('Valor FOB inválido', 'Ingresa un valor FOB mayor a 0.', false);
                return false;
            }
            if (isAmbiguousLensProduct() && !state.product.subtype) {
                showToast('Subtipo requerido', 'Selecciona el tipo de lentes para evaluar restricciones correctamente.', false);
                return false;
            }
            if (!String(state.commercial.currency || '').trim()) {
                if (isAmbiguousLensProduct() && !state.product.subtype) {
                    showToast('Subtipo requerido', 'Selecciona el tipo de lentes para evaluar restricciones correctamente.', false);
                    return false;
                }
                showToast('Falta la moneda', 'Selecciona la moneda del valor FOB.', false);
                return false;
            }
        }
        if (state.currentStep === 2 && !state.commercial.type) {
            showToast('Selecciona el uso', 'Indica si el producto será para uso personal o comercial.', false);
            return false;
        }
        if (state.currentStep === 3) {
            if (state.classification.loading || state.restrictions.loading) {
                showToast('Espera un momento', 'Aún estamos revisando permisos y restricciones.', false);
                return false;
            }
            if (classificationPending()) {
                showToast('Clasificación pendiente', 'Puedes continuar, pero confirma el subtipo antes de generar el expediente final.', true);
                return true;
            }
            if (!state.classification.selectedHS || !state.classification.selectedHS.codigo) {
                showToast('Falta clasificación', 'No encontramos una partida sugerida para continuar con permisos.', false);
                return false;
            }
            if (!state.restrictions.result || !Array.isArray(state.restrictions.result.entidades)) {
                showToast('Espera un momento', 'Aún estamos revisando permisos y restricciones.', false);
                return false;
            }
        }
        if (state.currentStep === 4) {
            if (requiredDocumentPending()) {
                showToast('Documentos pendientes', 'Estos documentos serán necesarios más adelante para completar tu expediente.', true);
            }
            return true;
        }
        if (state.currentStep === 5 && state.costs.loading) {
            showToast('Calculando costos', 'Espera a que termine la estimación de costos.', false);
            return false;
        }
        if (state.currentStep === 5 && !state.costs.quote) {
            showToast('Sin costos calculados', 'Necesitamos calcular los costos antes de continuar.', false);
            return false;
        }
        if (state.currentStep === 6 && state.risk.loading) {
            showToast('Calculando riesgo', 'Espera a que termine la evaluación de riesgo.', false);
            return false;
        }
        if (state.currentStep === 6 && !state.risk.result) {
            showToast('Sin riesgo calculado', 'Espera a que termine la evaluación de riesgo.', false);
            return false;
        }
        if (state.currentStep === 6 && state.risk.result && state.risk.result.score == null) {
            showToast('Riesgo pendiente', 'Puedes continuar con advertencia y confirmar datos antes del expediente final.', true);
            return true;
        }
        if (state.currentStep === 7 && state.schedule.loading) {
            showToast('Calculando cronograma', 'Espera a que termine el cronograma estimado.', false);
            return false;
        }
        if (state.currentStep === 7 && (!state.schedule.result || !Array.isArray(state.schedule.result.etapas))) {
            showToast('Sin cronograma calculado', 'Espera a que termine el cálculo del cronograma.', false);
            return false;
        }
        return true;
    }
    async function goToStep(step) {
        state.currentStep = clampStep(step);
        render();
        schedulePersist();
        await ensureStepData(state.currentStep);
        render();
    }

    async function goNext() {
        if (!validateCurrentStep()) return;
        if (state.currentStep < 8) {
            await goToStep(state.currentStep + 1);
        }
    }

    async function goPrev() {
        if (state.currentStep > 1) {
            await goToStep(state.currentStep - 1);
        }
    }

    async function confirmFinal(preliminary = false) {
        await loadCosts(true, true);
        if (state.finalResult && state.finalResult.id) {
            showToast(
                preliminary ? 'Expediente preliminar generado' : 'Expediente generado',
                preliminary
                    ? 'Tu importación quedó guardada como expediente preliminar y ya puedes revisarla más tarde.'
                    : 'Tu importación quedó guardada y ya puedes descargar el PDF.',
                true
            );
            render();
        }
    }
    function updateField(path, value) {
        switch (path) {
            case 'product.name':
                state.product.name = value;
                if (!isAmbiguousLensProduct()) {
                    state.product.subtype = '';
                }
                resetClassificationState();
                scheduleLookup();
                break;
            case 'product.subtype':
                state.product.subtype = value;
                resetClassificationState();
                scheduleLookup();
                break;
            case 'commercial.quantity':
                state.commercial.quantity = value;
                resetCostState();
                break;
            case 'commercial.unit':
                state.commercial.unit = value;
                break;
            case 'commercial.fob':
                state.commercial.fob = value;
                resetCostState();
                break;
            case 'commercial.currency':
                state.commercial.currency = value;
                resetCostState();
                break;
            case 'commercial.type':
                state.commercial.type = value;
                resetCostState();
                break;
            case 'commercial.origin':
                state.commercial.origin = value;
                resetCostState();
                break;
            case 'commercial.supplier':
                state.commercial.supplier = value;
                break;
            case 'commercial.ruc':
                state.commercial.ruc = value;
                resetCostState();
                break;
            case 'product.imageName':
                state.product.imageName = value;
                break;
            case 'documents.factura':
            case 'documents.packing':
            case 'documents.billOfLading':
            case 'documents.certificados':
            case 'documents.permisos':
                state.documents[path.split('.')[1]] = Boolean(value);
                break;
            default:
                break;
        }
        state.finalResult = null;
    }

    function scheduleLookup() {
        clearTimeout(lookupTimer);
        lookupTimer = setTimeout(() => {
            searchSuggestions();
        }, 420);
    }

    function handleFileUpload(file) {
        if (!file) return;
        if (!file.type.startsWith('image/')) {
            showToast('Archivo no válido', 'Solo puedes subir imágenes.', false);
            return;
        }
        const reader = new FileReader();
        reader.onload = () => {
            state.product.imageName = file.name;
            state.product.imageDataUrl = String(reader.result || '');
            render();
            schedulePersist();
        };
        reader.readAsDataURL(file);
    }

    async function handleClick(event) {
        const target = event.target.closest('[data-action], [data-step-go]');
        if (!target) return;

        const stepGo = target.getAttribute('data-step-go');
        if (stepGo) {
            const step = Number(stepGo);
            if (step <= state.currentStep || step === state.currentStep + 1) {
                if (step > state.currentStep && !validateCurrentStep()) {
                    return;
                }
                await goToStep(step);
            }
            return;
        }

        const action = target.getAttribute('data-action');
        switch (action) {
            case 'next':
                await goNext();
                break;
            case 'prev':
                await goPrev();
                break;
            case 'set-type':
                updateField('commercial.type', target.getAttribute('data-value') || 'PERSONAL');
                render();
                schedulePersist();
                break;
            case 'toggle-doc':
                {
                    const key = target.getAttribute('data-key');
                    if (key && Object.prototype.hasOwnProperty.call(state.documents, key)) {
                        state.documents[key] = !state.documents[key];
                        render();
                        schedulePersist();
                    }
                }
                break;
            case 'continue-draft':
                modalOpen = false;
                state = buildInitialState();
                state.currentStep = clampStep(serverDraft && (serverDraft.currentStep || serverDraft.pasoActual) ? (serverDraft.currentStep || serverDraft.pasoActual) : config.draftStep || 1);
                render();
                await ensureStepData(state.currentStep);
                break;
            case 'start-fresh':
                modalOpen = false;
                await clearServerDraft();
                state = defaultState();
                state.currentStep = 1;
                render();
                showToast('Nueva importación', 'Empezamos una importación nueva desde el paso 1.', true);
                break;
            case 'confirm-final':
                await confirmFinal();
                break;
            case 'confirm-preliminary':
                await confirmFinal(true);
                break;
            case 'save-later':
                await persistDraft();
                showToast('Borrador guardado', 'Podrás continuar esta importación más tarde.', true);
                break;
            case 'download-pdf':
                downloadPdf();
                break;
            case 'view-tracking':
                openTracking();
                break;
            default:
                break;
        }
    }

    function handleInput(event) {
        const target = event.target;
        if (!target || !target.dataset) return;
        const bind = target.dataset.bind;
        if (!bind) return;
        updateField(bind, target.value);
        schedulePersist();
    }

    function handleChange(event) {
        const target = event.target;
        if (!target || !target.dataset) return;
        const bind = target.dataset.bind;
        const action = target.dataset.action;
        if (target.type === 'file' && action === 'upload-image') {
            handleFileUpload(target.files && target.files[0] ? target.files[0] : null);
            return;
        }
        if (!bind) return;
        if (target.type === 'checkbox') {
            updateField(bind, Boolean(target.checked));
        } else {
            updateField(bind, target.value);
        }
        render();
        schedulePersist();
    }

    function renderMeta() {
        if (root.stepLabel) {
            root.stepLabel.textContent = `Paso ${state.currentStep} de 8`;
        }
        if (root.stageLabel) {
            root.stageLabel.textContent = steps[state.currentStep - 1] ? steps[state.currentStep - 1].title : 'Producto';
        }
        if (root.stepper) {
            const completedSteps = steps.filter((item) => item.step < state.currentStep).map((item) => item.step);
            root.stepper.innerHTML = renderStepper(state.currentStep, completedSteps);
        }
    }

    function render() {
        renderMeta();
        renderGrid();
        if (root.actions) {
            root.actions.innerHTML = '';
        }
    }

    function renderGrid() {
        if (!root.grid) return;
        root.grid.innerHTML = `${renderCurrentStep()}${renderDraftPrompt()}`;
    }

    function renderCurrentStep() {
        switch (state.currentStep) {
            case 1: return renderStep1();
            case 2: return renderStep2();
            case 3: return renderStep3();
            case 4: return renderStep4();
            case 5: return renderStep5();
            case 6: return renderStep6();
            case 7: return renderStep7();
            case 8:
            default:
                return renderStep8();
        }
    }

    function renderDraftPrompt() {
        if (!modalOpen) return '';
        return `
            <div class="flow-modal">
                <div class="flow-modal__panel">
                    <h2 class="flow-modal__title">Tienes un borrador guardado</h2>
                    <p class="flow-modal__copy">
                        Encontramos una importación en progreso. Puedes continuar donde la dejaste o empezar una nueva desde el paso 1.
                    </p>
                    <div class="flow-modal__meta">
                        <div><strong>Último paso:</strong> Paso ${escapeHtml(config.draftStep || 1)} de 8</div>
                        <div><strong>Actualizado:</strong> ${escapeHtml(config.draftUpdatedAt || 'Hace un momento')}</div>
                    </div>
                    <div class="flow-modal__actions">
                        <button type="button" class="flow-btn flow-btn--secondary" data-action="start-fresh">Crear nueva importación</button>
                        <button type="button" class="flow-btn flow-btn--primary" data-action="continue-draft">Continuar borrador</button>
                    </div>
                </div>
            </div>
        `;
    }

    function renderStepper(currentStep, completedSteps = []) {
        const progress = steps.length > 1
            ? Math.max(0, Math.min(100, ((clampStep(currentStep) - 1) / (steps.length - 1)) * 100))
            : 0;
        const completed = new Set((completedSteps || []).map((item) => Number(item)));
        return `
            <nav class="flow-stepper" aria-label="Progreso del asistente" style="--flow-step-progress:${progress}%;">
                <div class="flow-stepper__rail" aria-hidden="true">
                    <div class="flow-stepper__rail-fill"></div>
                </div>
                ${steps.map((item) => {
                    const complete = completed.has(item.step) || item.step < clampStep(currentStep);
                    const active = item.step === clampStep(currentStep);
                    return `
                        <button type="button" class="flow-stepper__item ${complete ? 'is-complete' : ''} ${active ? 'is-active' : ''}" data-step-go="${item.step}" aria-current="${active ? 'step' : 'false'}">
                            <span class="flow-stepper__circle">${complete ? '✓' : item.step}</span>
                            <span class="flow-stepper__label">${escapeHtml(item.title)}</span>
                        </button>
                    `;
                }).join('')}
            </nav>
        `;
    }

    function renderStepHeader(stepNumber, title, section, withBrand = false, withStepper = false) {
        const screenNumbers = { 1: 5, 2: 6, 3: 7, 4: 8, 5: 9, 6: 10, 7: 11, 8: 12 };
        const badgeNumber = screenNumbers[stepNumber] || stepNumber;
        return `
            ${withBrand ? renderBrand() : ''}
            <div class="flow-stage__masthead">
                <div class="flow-step-kicker">
                    <span class="flow-step-kicker__number">${badgeNumber}</span>
                    <span>${escapeHtml(title)}</span>
                </div>
                <div class="flow-step-info">
                    <strong>Paso ${stepNumber} de 8</strong>
                    <span>${escapeHtml(section)}</span>
                </div>
            </div>
        `;
    }

    function renderBrand() {
        return `
            <div class="flow-brand">
                <span class="flow-brand__logo" aria-hidden="true">${renderLogoMark()}</span>
                <span>ImportEase</span>
            </div>
        `;
    }

    function isAudifonosDemoFlow() {
        const hs = state.classification.selectedHS && state.classification.selectedHS.codigo ? String(state.classification.selectedHS.codigo).trim() : '';
        const product = normalizeText(state.product.name);
        return hs === '8517820000' || product.includes('audifonos') || product.includes('auriculares');
    }

    function demoRestrictionItems() {
        return [
            { nombre: 'DIGEMID', descripcion: 'No requiere registro sanitario', estado: 'NO_APLICA' },
            { nombre: 'DIGESA', descripcion: 'No requiere permiso sanitario', estado: 'NO_APLICA' },
            { nombre: 'MTC', descripcion: 'No requiere autorización', estado: 'NO_APLICA' },
            { nombre: 'SENASA', descripcion: 'No requiere certificado', estado: 'NO_APLICA' },
            { nombre: 'INDECOPI', descripcion: 'Cumple etiquetado', estado: 'REVISAR' }
        ];
    }

    function demoCostRows() {
        return [
            { label: 'Valor FOB', value: '100,00' },
            { label: 'Flete internacional', value: '20,00' },
            { label: 'Seguro internacional', value: '5,00' },
            { label: 'Base imponible', value: '125,00' },
            { label: 'Arancel (6%)', value: '7,50' },
            { label: 'IGV (18%)', value: '23,85' },
            { label: 'IPM (2%)', value: '2,00' }
        ];
    }

    function demoRiskData() {
        return {
            title: 'Bajo',
            color: '#16a34a',
            copy: 'Tu producto tiene un nivel de riesgo bajo. Es poco probable que tengas inconvenientes.',
            factors: [
                'Tipo de producto',
                'Entidades involucradas',
                'Restricciones',
                'Historial de importaciones',
                'País de origen'
            ]
        };
    }

    function demoScheduleData() {
        return {
            total: '25 días hábiles',
            stages: [
                { title: 'Proveedor', subtitle: 'Preparación y embarque', days: '5 días', icon: '📦' },
                { title: 'Transporte', subtitle: 'Internacional', days: '8 días', icon: '🚚' },
                { title: 'Arribo a Perú', subtitle: 'Descarga y traslado', days: '2 días', icon: '🛬' },
                { title: 'Aduanas', subtitle: 'Nacionalización', days: '7 días', icon: '🏛️' },
                { title: 'Entrega final', subtitle: 'A tu almacén', days: '3 días', icon: '📍' }
            ]
        };
    }

    function demoFinalData() {
        return {
            producto: 'Audífonos Bluetooth',
            partida: '8517.82.00.00',
            uso: 'Personal',
            tributos: 'US$ 33.35',
            riesgo: 'Bajo',
            documentos: '4 necesarios'
        };
    }

    function renderStep1() {
        return `
            <section class="flow-card flow-stage flow-stage--airy">
                ${renderStepHeader(1, 'Paso 1: ¿Qué vas a importar?', 'Información del producto')}
                <div class="flow-stage__hero">
                    <div>
                        <h1 class="flow-title flow-title--section">¿Qué vas a importar?</h1>
                        <p class="flow-subtitle">Cuéntanos los detalles de tu producto.</p>
                    </div>
                    <div>
                        <label class="flow-field">
                            <span class="flow-field__label">Imagen del producto <small>(opcional)</small></span>
                            <label class="flow-upload">
                                <input type="file" accept="image/*" data-action="upload-image" style="display:none;">
                                <div class="flow-upload__plus">+</div>
                                <div class="flow-upload__title">Subir imagen</div>
                                <div class="flow-upload__meta">${state.product.imageName ? escapeHtml(state.product.imageName) : 'Agrega una referencia visual si la tienes.'}</div>
                            </label>
                        </label>
                        ${state.product.imageDataUrl ? `<div class="flow-preview" style="margin-top:14px;"><img src="${escapeHtml(state.product.imageDataUrl)}" alt="Vista previa del producto"></div>` : ''}
                    </div>
                </div>

                <div class="flow-form" style="margin-top:26px;">
                    <label class="flow-field">
                        <span class="flow-field__label">Producto</span>
                        <input class="flow-input" type="text" data-bind="product.name" placeholder="Audífonos Bluetooth" value="${escapeHtml(state.product.name)}">
                    </label>

                    ${renderLensSubtypePicker()}

                    <div class="flow-form__row">
                        <label class="flow-field">
                            <span class="flow-field__label">Cantidad</span>
                            <span class="flow-input-group">
                                <input class="flow-input" type="text" inputmode="numeric" data-bind="commercial.quantity" placeholder="10" value="${escapeHtml(state.commercial.quantity)}">
                                <select class="flow-select" data-bind="commercial.unit">
                                    <option value="unidades" ${state.commercial.unit === 'unidades' ? 'selected' : ''}>unidades</option>
                                    <option value="cajas" ${state.commercial.unit === 'cajas' ? 'selected' : ''}>cajas</option>
                                    <option value="kg" ${state.commercial.unit === 'kg' ? 'selected' : ''}>kg</option>
                                    <option value="packs" ${state.commercial.unit === 'packs' ? 'selected' : ''}>packs</option>
                                </select>
                            </span>
                        </label>
                        <label class="flow-field">
                            <span class="flow-field__label">Valor FOB total</span>
                            <span class="flow-input-group">
                                <select class="flow-select" data-bind="commercial.currency">
                                    <option value="USD" ${state.commercial.currency === 'USD' ? 'selected' : ''}>USD</option>
                                    <option value="PEN" ${state.commercial.currency === 'PEN' ? 'selected' : ''}>PEN</option>
                                </select>
                                <input class="flow-input" type="text" inputmode="decimal" data-bind="commercial.fob" placeholder="100.00" value="${escapeHtml(state.commercial.fob)}">
                            </span>
                        </label>
                    </div>
                </div>

                <div class="flow-note" style="margin-top:24px;">
                    <span class="flow-note__icon">i</span>
                    <span>El valor FOB es el costo del producto sin incluir flete ni seguro.</span>
                </div>

                <div class="flow-footer">
                    <span class="flow-field__hint">${renderClassificationHint()}</span>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
        `;
    }

    function renderStep2() {
        return `
            <section class="flow-card flow-stage flow-stage--airy">
                ${renderBrand()}
                <div class="flow-stage__masthead" style="margin-bottom:30px;">
                    <div>
                        <h1 class="flow-title flow-title--section">¿El producto será para uso personal o comercial?</h1>
                    </div>
                    <div class="flow-step-info">
                        <strong>Paso 2 de 8</strong>
                        <span>Uso del producto</span>
                    </div>
                </div>

                <div class="flow-choice-grid">
                    ${renderUsageCard('PERSONAL', 'Uso personal', 'Para consumo propio sin fines de lucro.', renderPersonIcon())}
                    ${renderUsageCard('COMERCIAL', 'Uso comercial', 'Para venta o actividad económica.', renderBuildingIcon())}
                </div>

                <div class="flow-footer">
                    <button type="button" class="flow-btn flow-btn--secondary" data-action="prev">← Anterior</button>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
        `;
    }

    function renderStep3() {
        const entities = state.restrictions.result && Array.isArray(state.restrictions.result.entidades)
            ? state.restrictions.result.entidades
            : requiredEntities.map((name) => ({
                nombre: name,
                descripcion: classificationPending() ? 'Confirma el subtipo para evaluar esta entidad.' : 'Sin datos todavía',
                estado: classificationPending() ? 'PENDIENTE' : 'NO_APLICA'
            }));

        return `
            <section class="flow-card flow-stage">
                ${renderBrand()}
                ${renderStepHeader(3, 'Paso 3 de 8', 'Permisos y restricciones', false, true)}

                <div class="flow-stage__hero" style="margin-top:10px;">
                    <div>
                        <h1 class="flow-title flow-title--section">Revisamos si tu producto necesita permisos o tiene restricciones</h1>
                        <p class="flow-subtitle">Verificamos si las entidades competentes requieren permisos, autorizaciones o certificaciones para importar este producto.</p>
                        ${state.classification.loading ? `<div class="flow-note" style="margin-top:18px;"><span class="flow-note__icon">…</span><span>Buscando la partida sugerida para tu producto...</span></div>` : ''}
                    </div>
                    <div>${renderLogisticsIllustration()}</div>
                </div>

                <div class="flow-table" style="margin-top:26px;">
                    <div class="flow-table__row flow-table__head">
                        <div>Entidad</div>
                        <div>Requiere permiso</div>
                        <div>Estado</div>
                        <div></div>
                    </div>
                    ${entities.map(renderRestrictionRow).join('')}
                </div>

                <div class="flow-note" style="margin-top:22px;">
                    <span class="flow-note__icon">i</span>
                    <span>Haz clic en cada entidad para ver más detalles.</span>
                </div>

                <div class="flow-footer">
                    <button type="button" class="flow-btn flow-btn--secondary" data-action="prev">← Anterior</button>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
        `;
    }

    function renderLensSubtypePicker() {
        if (!isAmbiguousLensProduct()) {
            return '';
        }
        return `
            <div class="flow-field">
                <span class="flow-field__label">Tipo de lentes</span>
                <div class="flow-subtype-grid">
                    ${lensSubtypeOptions.map((item) => `
                        <label class="flow-subtype ${state.product.subtype === item.value ? 'is-active' : ''}">
                            <input type="radio" name="lensSubtype" value="${escapeHtml(item.value)}" data-bind="product.subtype" ${state.product.subtype === item.value ? 'checked' : ''}>
                            <span>
                                <strong>${escapeHtml(item.label)}</strong>
                                <small>${escapeHtml(item.hint)}</small>
                            </span>
                        </label>
                    `).join('')}
                </div>
                <span class="flow-field__hint">Necesitamos precisar el tipo de lentes para evaluar restricciones correctamente.</span>
            </div>
        `;
    }

    function renderStep4() {
        const docItems = activeDocumentItems();
        const docCompleted = completedDocuments();
        const docRequiredCount = docItems.filter((item) => item.status === 'Obligatorio').length;
        const docPct = docItems.length ? Math.round((docCompleted / docItems.length) * 100) : 0;
        return `
            <section class="flow-card flow-stage flow-stage--airy">
                ${renderStepHeader(4, 'Paso 4: Documentos necesarios', 'Documentos necesarios')}
                <div>
                    <h1 class="flow-title flow-title--section">Estos son los documentos que necesitarás</h1>
                    <p class="flow-subtitle">Prepara estos documentos para tu importación.</p>
                </div>

                <div class="flow-stage__split" style="margin-top:24px;">
                    <div class="flow-doc-panel">
                        <div class="flow-doc-panel__head">
                            <div>
                                <strong>Lista documental</strong>
                                <span>${docRequiredCount} requeridos para expediente</span>
                            </div>
                            <span class="flow-pill">Informativo</span>
                        </div>
                        <div class="flow-doc-list">
                            ${docItems.map(renderDocumentItem).join('')}
                        </div>
                    </div>

                    <aside class="flow-progress-card flow-progress-card--compact">
                        <div class="flow-progress-card__title">Progreso del checklist</div>
                        <div class="flow-ring" style="--pct:${docPct};"></div>
                        <div class="flow-ring__value">${docPct}%</div>
                        <div>
                            <div style="font-size:18px;font-weight:900;color:var(--flow-text);">${docCompleted} de ${docItems.length} marcados</div>
                            <div class="flow-field__hint" style="margin-top:8px;font-size:15px;">Puedes marcar documentos si ya los tienes, pero el avance no depende de este check.</div>
                        </div>
                    </aside>
                </div>

                <div class="flow-note flow-note--warning" style="margin-top:22px;">
                    <span class="flow-note__icon">!</span>
                    <span>Estos documentos serán necesarios más adelante para completar tu expediente.</span>
                </div>

                <div class="flow-footer">
                    <button type="button" class="flow-btn flow-btn--secondary" data-action="prev">Anterior</button>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
        `;
    }
    function renderStep5() {
        if (isAudifonosDemoFlow()) {
            const rows = demoCostRows();
            return `
            <section class="flow-card flow-stage">
                ${renderBrand()}
                ${renderStepHeader(5, 'Paso 5: Costos aproximados', 'Costos aproximados')}

                <div>
                    <h1 class="flow-title flow-title--section">Estos son los costos aproximados<br>de tu importación</h1>
                    <p class="flow-subtitle">Cálculo referencial en base a la información brindada.</p>
                </div>

                <div style="display:grid;grid-template-columns:minmax(0,1fr) 320px;gap:28px;margin-top:20px;align-items:start;">
                    <div style="border:1px solid #e5e7eb;border-radius:18px;background:#fff;overflow:hidden;">
                        <div style="display:grid;grid-template-columns:minmax(0,1fr) 180px;padding:12px 18px;border-bottom:1px solid #e5e7eb;font-size:15px;font-weight:900;color:#1f2a56;">
                            <div>Concepto</div>
                            <div style="text-align:right;">Monto (USD)</div>
                        </div>
                        ${rows.map((row, index) => `
                            <div style="display:grid;grid-template-columns:minmax(0,1fr) 180px;padding:12px 18px;border-bottom:${index < rows.length - 1 ? '1px solid #e5e7eb' : 'none'};font-size:15px;line-height:1.25;">
                                <div style="font-weight:700;color:#1f2a56;">${escapeHtml(row.label)}</div>
                                <div style="text-align:right;font-weight:700;color:#1f2a56;">${escapeHtml(row.value)}</div>
                            </div>
                        `).join('')}
                        <div style="display:flex;align-items:center;justify-content:space-between;gap:16px;padding:16px 18px;background:#eff6ff;border-top:1px solid #dbeafe;">
                            <div style="font-size:18px;font-weight:900;color:#1f2a56;">Total estimado</div>
                            <div style="font-size:28px;font-weight:900;color:#0f172a;">USD 33.35</div>
                        </div>
                    </div>

                    <div style="border:1px solid #f2d59c;border-radius:18px;background:#fff7e8;padding:20px 18px;min-height:392px;display:flex;flex-direction:column;justify-content:space-between;">
                        <div>
                            <div style="font-size:24px;font-weight:900;color:#f97316;letter-spacing:-0.03em;">Importante</div>
                            <div style="font-size:18px;line-height:1.5;font-weight:700;color:#475569;margin-top:12px;">Los costos son referenciales. El monto final puede variar según la aduana y otros factores.</div>
                        </div>
                        <div style="position:relative;display:flex;justify-content:center;align-items:flex-end;min-height:200px;">
                            <div style="font-size:108px;line-height:1;">🐷</div>
                            <div style="position:absolute;right:48px;top:24px;font-size:36px;">🪙</div>
                            <div style="position:absolute;right:12px;top:78px;font-size:28px;">🪙</div>
                            <div style="position:absolute;right:62px;bottom:18px;font-size:24px;">🪙</div>
                            <div style="position:absolute;right:88px;top:118px;font-size:18px;">🪙</div>
                        </div>
                    </div>
                </div>

                <div class="flow-footer">
                    <button type="button" class="flow-btn flow-btn--secondary" data-action="prev">Anterior</button>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
            `;
        }
        const costQuote = state.costs.quote && state.costs.quote.importacion ? state.costs.quote.importacion : null;
        const costEstimate = costLegendValues(state.costs.quote || costQuote);
        const assumptions = costEstimate.assumptions || [];
        return `
            <section class="flow-card flow-stage">
                ${renderBrand()}
                ${renderStepHeader(5, 'Estimar costos', 'Costos')}

                <div class="flow-result-card" style="margin-top:20px;">
                    <div class="flow-result-card__title">Resumen de costos estimados</div>
                    ${state.costs.loading ? `
                        <div class="flow-note" style="margin-top:18px;">
                            <span class="flow-note__icon">…</span>
                            <span>Calculando costos referenciales de tu importación...</span>
                        </div>
                    ` : `
                        <div class="flow-cost-layout" style="margin-top:18px;">
                            <div class="flow-cost-summary-block">
                                <div class="flow-kpi-label">Costo total estimado</div>
                                <div class="flow-cost-total"><strong>${formatMoneyPen(costEstimate.total)}</strong></div>
                                <p class="flow-field__hint">Incluye FOB, flete, seguro, tributos y gastos operativos referenciales.</p>
                                <p class="flow-field__hint">FOB original: ${formatMoney(costEstimate.fobUsd || 0, 'USD')} · convertido a soles: ${formatMoneyPen(costEstimate.fobPen || 0)}</p>
                                <p class="flow-field__hint">Total USD referencial: ${formatMoney(costEstimate.totalUsd || 0, 'USD')}</p>
                            </div>
                            <div class="flow-cost-rate">
                                <span>Tipo de cambio usado</span>
                                <strong>${costEstimate.tipoCambio ? costEstimate.tipoCambio.toFixed(3) : 'Pendiente'}</strong>
                            </div>
                        </div>

                        <div class="flow-breakdown-grid" style="margin-top:18px;">
                            ${renderCostLine('FOB declarado', costEstimate.fobUsd, 'USD', costEstimate.fobPen)}
                            ${renderCostLine('Flete estimado/declarado', costEstimate.fleteUsd, 'USD', costEstimate.fletePen)}
                            ${renderCostLine('Seguro estimado/declarado', costEstimate.seguroUsd, 'USD', costEstimate.seguroPen)}
                            ${renderCostLine('Base imponible CIF', costEstimate.cifUsd, 'USD', costEstimate.cifPen)}
                            ${renderCostLine('Ad valorem', costEstimate.montoAdValorem, 'PEN')}
                            ${renderCostLine('IGV', costEstimate.montoIgv, 'PEN')}
                            ${renderCostLine('IPM', costEstimate.montoIpm, 'PEN')}
                            ${renderCostLine('Percepción', costEstimate.percepcion, 'PEN')}
                            ${renderCostLine('Gastos operativos referenciales', costEstimate.agenteAduana, 'PEN')}
                        </div>
                    `}

                    <div class="flow-note ${costEstimate.status === 'PARTIAL' ? 'flow-note--warning' : ''}" style="margin-top:18px;">
                        <span class="flow-note__icon">i</span>
                        <span>${costEstimate.status === 'PARTIAL' ? 'Estimación parcial: falta confirmar la partida arancelaria.' : 'Estimación referencial calculada con FOB, flete estimado, seguro y tributos aplicables. El monto final puede variar.'}</span>
                    </div>

                    ${assumptions.length ? `
                        <div class="flow-assumption-list">
                            ${assumptions.map((item) => `<span>${escapeHtml(item)}</span>`).join('')}
                        </div>
                    ` : ''}
                </div>

                <div class="flow-footer">
                    <button type="button" class="flow-btn flow-btn--secondary" data-action="prev">Volver</button>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
        `;
    }

    function renderCostLine(label, value, originalCurrency = 'PEN', convertedValue = null) {
        const mainValue = originalCurrency === 'PEN' ? formatMoneyPen(Number(value || 0)) : formatMoney(Number(value || 0), originalCurrency);
        const converted = convertedValue != null ? formatMoneyPen(Number(convertedValue || 0)) : '';
        return `
            <div class="flow-cost-line ${converted ? 'has-secondary' : ''}">
                <span>${escapeHtml(label)}</span>
                <div class="flow-cost-line__values">
                    <strong>${escapeHtml(mainValue)}</strong>
                    ${converted ? `<small>${escapeHtml(converted)}</small>` : ''}
                </div>
            </div>
        `;
    }

    function renderStep6() {
        if (isAudifonosDemoFlow()) {
            const risk = demoRiskData();
            return `
            <section class="flow-card flow-stage">
                ${renderBrand()}
                ${renderStepHeader(6, 'Paso 6: Nivel de riesgo', 'Nivel de riesgo')}

                <div>
                    <h1 class="flow-title flow-title--section">Nivel de riesgo de tu importación</h1>
                </div>

                <div style="display:grid;grid-template-columns:minmax(0,1.05fr) minmax(0,0.95fr);gap:24px;align-items:stretch;margin-top:18px;">
                    <div style="border:1px solid #dbe5f1;border-radius:24px;background:#fff;padding:24px 22px;display:flex;flex-direction:column;justify-content:center;">
                        <div style="display:flex;justify-content:center;align-items:center;">
                            <svg viewBox="0 0 520 320" width="100%" height="auto" style="max-width:520px;">
                                <defs>
                                    <linearGradient id="riskGreen" x1="0" x2="1">
                                        <stop offset="0%" stop-color="#16a34a"/>
                                        <stop offset="100%" stop-color="#22c55e"/>
                                    </linearGradient>
                                </defs>
                                <path d="M70 250 A190 190 0 0 1 180 82" stroke="#22c55e" stroke-width="42" fill="none" stroke-linecap="round"/>
                                <path d="M180 82 A190 190 0 0 1 260 60" stroke="#fbbf24" stroke-width="42" fill="none" stroke-linecap="round"/>
                                <path d="M260 60 A190 190 0 0 1 410 250" stroke="#ef4444" stroke-width="42" fill="none" stroke-linecap="round"/>
                                <circle cx="260" cy="250" r="16" fill="#162356"/>
                                <path d="M260 250 L250 108" stroke="#162356" stroke-width="8" stroke-linecap="round"/>
                                <circle cx="260" cy="250" r="8" fill="#162356"/>
                                <path d="M260 250 L277 118" stroke="#162356" stroke-width="5" stroke-linecap="round" opacity=".35"/>
                            </svg>
                        </div>
                        <div style="text-align:center;margin-top:2px;">
                            <div style="font-size:28px;font-weight:900;color:#0f172a;line-height:1;">${escapeHtml(risk.title)}</div>
                            <div style="font-size:24px;font-weight:900;color:#16a34a;margin-top:8px;">Riesgo</div>
                            <div style="font-size:18px;line-height:1.45;font-weight:700;color:#475569;margin-top:18px;">${escapeHtml(risk.copy)}</div>
                        </div>
                    </div>

                    <div style="border:1px solid #dbe5f1;border-radius:24px;background:#fff;padding:24px 22px;">
                        <div style="font-size:24px;font-weight:900;color:#0f172a;letter-spacing:-0.03em;margin-bottom:16px;">Factores evaluados</div>
                        <div style="display:grid;gap:18px;">
                            ${risk.factors.map((item) => `
                                <div style="display:flex;align-items:flex-start;gap:14px;">
                                    <span style="color:#16a34a;font-weight:900;font-size:18px;line-height:1;">✓</span>
                                    <span style="font-size:18px;line-height:1.4;font-weight:700;color:#334155;">${escapeHtml(item)}</span>
                                </div>
                            `).join('')}
                        </div>
                    </div>
                </div>

                <div style="margin-top:24px;border:1px solid #bbf7d0;background:#ecfdf5;border-radius:18px;padding:18px 20px;display:flex;align-items:center;gap:14px;">
                    <div style="width:40px;height:40px;border-radius:999px;border:2px solid #16a34a;color:#16a34a;display:flex;align-items:center;justify-content:center;font-weight:900;">✓</div>
                    <div style="font-size:17px;line-height:1.45;font-weight:700;color:#166534;">
                        Recomendación: puedes continuar con tu importación. Solo asegúrate de cumplir con los requisitos documentales.
                    </div>
                </div>

                <div class="flow-footer">
                    <button type="button" class="flow-btn flow-btn--secondary" data-action="prev">← Volver</button>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
            `;
        }
        const risk = state.risk.result;
        const label = riskLabel(risk);
        const riskPending = Boolean(risk && (risk.pendienteConfirmacion || String(risk.estado || '').toUpperCase() === 'PENDIENTE' || risk.score == null));
        const factors = risk && risk.score != null && Array.isArray(risk.motivos) && risk.motivos.length
            ? risk.motivos
            : ['Evaluación pendiente'];

        return `
            <section class="flow-card flow-stage">
                ${renderBrand()}
                ${renderStepHeader(6, 'Evaluar riesgos', 'Riesgos', false, true)}

                <div class="flow-risk-grid" style="margin-top:18px;">
                    <div class="flow-risk-card">
                        <div class="flow-result-card__title">Nivel de riesgo general</div>
                        ${state.risk.loading ? `<div class="flow-note" style="margin-top:22px;"><span class="flow-note__icon">…</span><span>Calculando el nivel de riesgo...</span></div>` : `
                            <div class="flow-risk-level">
                                <div class="flow-risk-level__icon">${renderShieldIcon()}</div>
                                <div>
                                    <div class="flow-risk-level__value" style="color:${label.color};">${escapeHtml(label.title)}</div>
                                    <div class="flow-risk-level__text">${escapeHtml(riskNarrative(risk, label.title))}</div>
                                </div>
                            </div>
                        `}
                    </div>
                    <div class="flow-risk-card">
                        <div class="flow-result-card__title">Factores evaluados</div>
                        <div class="flow-factors">
                            ${factors.map((item) => `<div class="flow-factor"><span class="flow-factor__check">✓</span><span>${escapeHtml(item)}</span></div>`).join('')}
                        </div>
                    </div>
                </div>

                <div class="flow-note ${riskPending ? 'flow-note--warning' : 'flow-note--success'}" style="margin-top:20px;">
                    <span class="flow-note__icon">${riskPending ? '!' : '?'}</span>
                    <span>${riskPending ? 'La evaluación de riesgo sigue siendo provisional. Revisa la partida y los permisos antes de avanzar.' : 'Recomendación: puedes continuar con tu importación. Solo asegúrate de cumplir con los requisitos documentales.'}</span>
                </div>

                <div class="flow-footer">
                    <button type="button" class="flow-btn flow-btn--secondary" data-action="prev">← Volver</button>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
        `;
    }

    function renderStep7() {
        if (isAudifonosDemoFlow()) {
            const schedule = demoScheduleData();
            return `
            <section class="flow-card flow-stage">
                ${renderBrand()}
                ${renderStepHeader(7, 'Paso 7: Cronograma estimado', 'Cronograma')}

                <div>
                    <h1 class="flow-title flow-title--section">Así es el proceso de importación</h1>
                </div>

                <div style="margin-top:20px;display:inline-flex;align-items:center;gap:10px;background:#eaf1ff;border:1px solid #cfe0ff;border-radius:14px;padding:12px 16px;font-size:18px;font-weight:800;color:#2563eb;">
                    <span style="display:inline-flex;width:18px;height:18px;border-radius:999px;background:#2563eb;color:#fff;align-items:center;justify-content:center;font-size:12px;font-weight:900;">i</span>
                    <span>Tiempo estimado total: ${escapeHtml(schedule.total)}</span>
                </div>

                <div style="display:grid;grid-template-columns:minmax(0,1fr);gap:18px;margin-top:24px;">
                    <div style="display:flex;justify-content:space-between;gap:18px;align-items:flex-start;position:relative;padding-top:22px;">
                        <div style="position:absolute;left:40px;right:40px;top:64px;height:4px;background:#cfe0ff;"></div>
                        ${schedule.stages.map((item, index) => `
                            <div style="position:relative;flex:1;display:flex;flex-direction:column;align-items:center;text-align:center;">
                                <div style="width:74px;height:74px;border-radius:999px;background:#fff;border:3px solid #8fb3ff;color:#2563eb;display:flex;align-items:center;justify-content:center;font-size:30px;box-shadow:0 8px 24px rgba(37,99,235,0.08);z-index:1;">${escapeHtml(item.icon)}</div>
                                <div style="margin-top:18px;font-size:17px;font-weight:900;color:#0f172a;">${escapeHtml(item.title)}</div>
                                <div style="font-size:15px;line-height:1.35;font-weight:700;color:#64748b;margin-top:8px;min-height:44px;">${escapeHtml(item.subtitle)}</div>
                                <div style="font-size:16px;font-weight:900;color:#0f172a;margin-top:4px;">${escapeHtml(item.days)}</div>
                            </div>
                        `).join('')}
                    </div>
                </div>

                <div class="flow-note" style="margin-top:22px;">
                    <span class="flow-note__icon">i</span>
                    <span>Todas las estimaciones son referenciales y pueden variar según tu operación específica y la normativa vigente.</span>
                </div>

                <div class="flow-footer">
                    <button type="button" class="flow-btn flow-btn--secondary" data-action="prev">← Anterior</button>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
            `;
        }
        const schedule = state.schedule.result;
        const stages = schedule && Array.isArray(schedule.etapas) ? schedule.etapas : [];
        const totalLabel = schedule && schedule.totalLabel ? schedule.totalLabel : 'Pendiente';
        return `
            <section class="flow-card flow-stage">
                ${renderBrand()}
                ${renderStepHeader(7, 'Ver cronograma', 'Cronograma', false, true)}

                <div class="flow-timeline" style="margin-top:18px;">
                    <div>
                        <div class="flow-timeline__estimate">
                            Tiempo estimado del proceso
                            <strong>${escapeHtml(totalLabel)}</strong>
                            <span>Desde el embarque hasta la entrega</span>
                        </div>
                        <div style="margin-top:18px;">${renderCalendarIllustration()}</div>
                    </div>
                    <div class="flow-timeline__list">
                        ${state.schedule.loading ? `
                            <div class="flow-note"><span class="flow-note__icon">…</span><span>Calculando cronograma referencial...</span></div>
                        ` : stages.map((item) => `
                            <div class="flow-timeline__item">
                                <span class="flow-timeline__icon flow-timeline__icon--${item.tone}">${escapeHtml(item.symbol)}</span>
                                <div>
                                    <div>${escapeHtml(item.title)}</div>
                                    <div class="flow-field__hint">${escapeHtml(item.subtitle)}</div>
                                </div>
                                <strong>${escapeHtml(item.days)}</strong>
                            </div>
                        `).join('')}
                    </div>
                </div>

                <div class="flow-note" style="margin-top:18px;">
                    <span class="flow-note__icon">i</span>
                    <span>Todas las estimaciones son referenciales y pueden variar según tu operación específica y la normativa vigente.</span>
                </div>

                <div class="flow-footer">
                    <button type="button" class="flow-btn flow-btn--secondary" data-action="prev">← Volver</button>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="next">Continuar <span aria-hidden="true">→</span></button>
                    </div>
                </div>
            </section>
        `;
    }

    function renderStep8() {
        if (isAudifonosDemoFlow()) {
            const finalData = demoFinalData();
            const summaryRows = [
                { label: 'Producto', value: finalData.producto, color: '#162356' },
                { label: 'Partida', value: finalData.partida, color: '#162356' },
                { label: 'Uso', value: finalData.uso, color: '#162356' },
                { label: 'Tributos estimados', value: finalData.tributos, color: '#162356' },
                { label: 'Nivel de riesgo', value: finalData.riesgo, color: '#16a34a' },
                { label: 'Documentos', value: finalData.documentos, color: '#162356' }
            ];
            const includedItems = [
                'Análisis de partida arancelaria',
                'Requisitos y permisos',
                'Checklist documental',
                'Cálculo de tributos y costos',
                'Cronograma estimado',
                'Normativa aplicable'
            ];
            const cardStyle = 'border:1px solid rgba(203,213,225,0.92);border-radius:24px;background:#fff;padding:24px 22px;box-shadow:0 16px 40px rgba(15,23,42,0.04);';
            return `
            <section class="flow-card flow-stage">
                ${renderBrand()}
                ${renderStepHeader(8, 'Paso 8: Resultado final', 'Resultado final')}

                <div style="display:flex;flex-direction:column;align-items:center;text-align:center;margin-top:26px;">
                    <div style="width:96px;height:96px;border-radius:999px;background:#eaf7ee;color:#16a34a;display:flex;align-items:center;justify-content:center;font-size:54px;font-weight:900;margin-bottom:18px;">✓</div>
                    <h1 class="flow-title flow-title--section" style="max-width:880px;">¡Tu expediente preliminar está listo!</h1>
                    <p class="flow-subtitle" style="max-width:860px;">Hemos preparado un resumen completo de tu importación.</p>
                </div>

                <div style="display:grid;grid-template-columns:minmax(0,1.08fr) minmax(0,0.92fr);gap:22px;margin-top:28px;align-items:stretch;">
                    <div style="${cardStyle}">
                        <div style="font-size:18px;font-weight:900;letter-spacing:-0.03em;color:#0f172a;margin-bottom:18px;">Resumen de tu importación</div>
                        <div>
                            ${summaryRows.map((row, index) => `
                                <div style="display:flex;align-items:flex-start;justify-content:space-between;gap:18px;padding:14px 0;${index < summaryRows.length - 1 ? 'border-bottom:1px solid rgba(226,232,240,0.92);' : ''}">
                                    <div style="font-size:14px;font-weight:800;color:#64748b;">${escapeHtml(row.label)}</div>
                                    <div style="font-size:16px;font-weight:900;text-align:right;color:${row.color};max-width:60%;">${escapeHtml(row.value)}</div>
                                </div>
                            `).join('')}
                        </div>
                    </div>

                    <div style="${cardStyle}">
                        <div style="font-size:18px;font-weight:900;letter-spacing:-0.03em;color:#0f172a;margin-bottom:18px;">Tu expediente incluye:</div>
                        <div style="display:grid;gap:12px;">
                            ${includedItems.map((item) => `
                                <div style="display:flex;align-items:flex-start;gap:12px;">
                                    <span style="flex:0 0 auto;width:22px;height:22px;border-radius:999px;background:#dcfce7;color:#16a34a;display:inline-flex;align-items:center;justify-content:center;font-size:13px;font-weight:900;line-height:1;">✓</span>
                                    <span style="font-size:14px;line-height:1.5;font-weight:700;color:#334155;">${escapeHtml(item)}</span>
                                </div>
                            `).join('')}
                        </div>
                    </div>
                </div>

                <div class="flow-footer" style="justify-content:flex-end;">
                    <div></div>
                    <div class="flow-actions">
                        <button type="button" class="flow-btn flow-btn--primary" data-action="download-pdf">Descargar expediente (PDF)</button>
                        <button type="button" class="flow-btn flow-btn--secondary" data-action="view-tracking">Ver mis expedientes</button>
                    </div>
                </div>
            </section>
            `;
        }
        const finalData = state.finalResult || (state.costs.quote && state.costs.quote.importacion ? state.costs.quote.importacion : null);
        const hsSource = finalData && finalData.hsCode ? finalData.hsCode : (state.classification.selectedHS && state.classification.selectedHS.codigo ? state.classification.selectedHS.codigo : '');
        const hsCode = hsSource ? formatHsCode(hsSource) : 'Pendiente';
        const risk = riskLabel(state.risk.result);
        const estimate = costLegendValues(finalData);
        const canDownload = Boolean(state.finalResult && state.finalResult.id);
        const classificationReady = Boolean(state.classification.selectedHS && state.classification.selectedHS.codigo && !classificationPending());
        const hasQuote = Boolean(state.costs.quote);
        const riskReady = Boolean(state.risk.result && state.risk.result.score != null && !state.risk.result.pendienteConfirmacion);
        const scheduleReady = Boolean(state.schedule.result && Array.isArray(state.schedule.result.etapas) && state.schedule.result.etapas.length);
        const criticalMissing = state.costs.loading || state.risk.loading || state.schedule.loading || !classificationReady || !hasQuote || !riskReady || !scheduleReady;
        const documentItemsNow = activeDocumentItems();
        const requiredDocuments = documentItemsNow.filter((item) => item.status === 'Obligatorio').length + (hasRestrictionToReview() ? 1 : 0);

        const summaryRows = [
            { label: 'Producto', value: safeText(state.product.name), color: '#162356' },
            { label: 'Partida', value: hsCode, color: '#162356' },
            { label: 'Uso', value: state.commercial.type === 'COMERCIAL' ? 'Comercial' : 'Personal', color: '#162356' },
            { label: 'Tributos estimados', value: formatMoney(estimate.totalUsd || 0, 'USD'), color: '#162356' },
            { label: 'Nivel de riesgo', value: risk.title, color: risk.color || '#162356' },
            { label: 'Documentos', value: `${requiredDocuments} necesarios`, color: '#162356' }
        ];

        const includedItems = [
            'Análisis de partida arancelaria',
            'Requisitos y permisos',
            'Checklist documental',
            'Cálculo de tributos y costos',
            'Cronograma estimado',
            'Normativa aplicable'
        ];

        const heroTitle = canDownload
            ? '¡Tu expediente preliminar está listo!'
            : 'Aún falta confirmar algunos datos';
        const heroCopy = canDownload
            ? 'Prepara un resumen completo de tu importación.'
            : 'Revisa el resumen y confirma el expediente cuando todo esté listo.';

        const cardStyle = 'border:1px solid rgba(203,213,225,0.92);border-radius:24px;background:#fff;padding:24px 22px;box-shadow:0 16px 40px rgba(15,23,42,0.04);';

        return `
            <section class="flow-card flow-stage">
                ${renderBrand()}
                ${renderStepHeader(8, 'Paso 8: Resultado final', 'Resultado final', false, true)}

                <div style="display:flex;flex-direction:column;align-items:center;text-align:center;margin-top:24px;">
                    <div class="flow-result-hero__check ${canDownload ? '' : 'is-pending'}" style="margin-bottom:18px;">${canDownload ? '✓' : '!'}</div>
                    <h1 class="flow-result-hero__title" style="max-width:920px;">${escapeHtml(heroTitle)}</h1>
                    <p class="flow-result-hero__copy" style="max-width:820px;margin-top:10px;">${escapeHtml(heroCopy)}</p>
                </div>

                <div style="display:grid;grid-template-columns:minmax(0,1.08fr) minmax(0,0.92fr);gap:22px;margin-top:28px;align-items:stretch;">
                    <div style="${cardStyle}">
                        <div style="font-size:18px;font-weight:900;letter-spacing:-0.03em;color:#0f172a;margin-bottom:18px;">Resumen de tu importación</div>
                        <div>
                            ${summaryRows.map((row, index) => `
                                <div style="display:flex;align-items:flex-start;justify-content:space-between;gap:18px;padding:14px 0;${index < summaryRows.length - 1 ? 'border-bottom:1px solid rgba(226,232,240,0.92);' : ''}">
                                    <div style="font-size:14px;font-weight:800;color:#64748b;">${escapeHtml(row.label)}</div>
                                    <div style="font-size:16px;font-weight:900;text-align:right;color:${row.color};max-width:60%;">${escapeHtml(row.value)}</div>
                                </div>
                            `).join('')}
                        </div>
                    </div>

                    <div style="${cardStyle}">
                        <div style="font-size:18px;font-weight:900;letter-spacing:-0.03em;color:#0f172a;margin-bottom:18px;">Tu expediente incluye:</div>
                        <div style="display:grid;gap:12px;">
                            ${includedItems.map((item) => `
                                <div style="display:flex;align-items:flex-start;gap:12px;">
                                    <span style="flex:0 0 auto;width:22px;height:22px;border-radius:999px;background:#dcfce7;color:#16a34a;display:inline-flex;align-items:center;justify-content:center;font-size:13px;font-weight:900;line-height:1;">✓</span>
                                    <span style="font-size:14px;line-height:1.5;font-weight:700;color:#334155;">${escapeHtml(item)}</span>
                                </div>
                            `).join('')}
                        </div>
                    </div>
                </div>

                <div class="flow-footer" style="${canDownload ? 'justify-content:flex-end;' : ''}">
                    ${canDownload ? '<div></div>' : '<button type="button" class="flow-btn flow-btn--secondary" data-action="prev">← Volver</button>'}
                    <div class="flow-actions">
                        ${canDownload ? `
                            <button type="button" class="flow-btn flow-btn--primary" data-action="download-pdf">Descargar expediente (PDF)</button>
                            <button type="button" class="flow-btn flow-btn--secondary" data-action="view-tracking">Ver mis expedientes</button>
                        ` : criticalMissing ? `
                            <button type="button" class="flow-btn flow-btn--ghost" data-action="save-later">Guardar y continuar después</button>
                            <button type="button" class="flow-btn flow-btn--primary" data-action="prev">Volver a revisar</button>
                        ` : `
                            <button type="button" class="flow-btn flow-btn--secondary" data-action="view-tracking">Ver mis expedientes</button>
                            <button type="button" class="flow-btn flow-btn--primary" data-action="confirm-final">Confirmar y generar expediente</button>
                        `}
                    </div>
                </div>
            </section>
        `;
    }
    function renderUsageCard(value, title, text, icon) {
        const active = state.commercial.type === value;
        return `
            <button type="button" class="flow-choice ${active ? 'is-active' : ''}" data-action="set-type" data-value="${value}">
                ${active ? '<span class="flow-choice__check">✓</span>' : ''}
                <span class="flow-choice__icon">${icon}</span>
                <span style="text-align:left;">
                    <span class="flow-choice__title">${escapeHtml(title)}</span>
                    <span class="flow-choice__text">${escapeHtml(text)}</span>
                </span>
            </button>
        `;
    }

    function renderRestrictionRow(item) {
        const estado = String(item.estado || '').toUpperCase();
        const isPending = estado === 'PENDIENTE';
        const isWarn = estado === 'REQUERIDO' || estado === 'OPCIONAL' || estado === 'REQUIERE_PERMISO' || estado === 'REVISAR' || isPending;
        return `
            <div class="flow-table__row">
                <div class="flow-table__title">${escapeHtml(item.nombre)}</div>
                <div class="flow-table__desc">${escapeHtml(item.descripcion || restrictionDescription(item.nombre, isWarn))}</div>
                <div class="flow-badge ${isWarn ? 'is-warn' : 'is-ok'}">
                    <span class="flow-badge__dot">${isWarn ? '!' : '✓'}</span>
                    <span>${isPending ? 'Pendiente' : (isWarn ? 'Revisar' : 'No aplica')}</span>
                </div>
                <div class="flow-chevron">›</div>
            </div>
        `;
    }

    function restrictionDescription(name, warn) {
        if (warn && name === 'DIGEMID') return 'Requiere revisión sanitaria';
        if (warn && name === 'DIGESA') return 'Requiere permiso sanitario';
        if (warn && name === 'MTC') return 'Requiere autorización';
        if (warn && name === 'SENASA') return 'Requiere certificado';
        if (warn && name === 'INDECOPI') return 'Cumple etiquetado';
        if (name === 'DIGEMID') return 'No requiere permiso sanitario';
        if (name === 'DIGESA') return 'No requiere permiso sanitario';
        if (name === 'MTC') return 'No requiere autorización';
        if (name === 'SENASA') return 'No requiere certificado';
        return 'Cumple etiquetado';
    }

    function renderDocumentItem(item) {
        const docChecked = Boolean(state.documents[item.key]);
        const status = item.status || 'Opcional';
        const statusClass = status === 'Obligatorio' ? 'is-required' : (status.indexOf('restric') >= 0 || item.key === 'permisos' ? 'is-warn' : 'is-neutral');
        return `
            <button type="button" class="flow-doc-row" data-action="toggle-doc" data-key="${item.key}">
                <span class="flow-doc-row__icon">${renderMiniIcon(item.icon)}</span>
                <span class="flow-doc-row__body">
                    <strong>${escapeHtml(item.label)}</strong>
                    <small>${escapeHtml(item.desc || '')}</small>
                </span>
                <span class="flow-doc-row__status ${statusClass}">${escapeHtml(status)}</span>
                <span class="flow-doc-row__check ${docChecked ? 'is-checked' : ''}">${docChecked ? '✓' : ''}</span>
            </button>
        `;
    }
    function hasRestrictionToReview() {
        const entities = state.restrictions.result && Array.isArray(state.restrictions.result.entidades)
            ? state.restrictions.result.entidades
            : [];
        return entities.some((item) => {
            const estado = String(item.estado || '').toUpperCase();
            return estado === 'REQUERIDO' || estado === 'REQUIERE_PERMISO' || estado === 'OPCIONAL' || estado === 'REVISAR';
        });
    }

    function activeDocumentItems() {
        return documentItems.map((item) => {
            const meta = documentMeta[item.key] || {};
            const merged = Object.assign({}, item, meta);
            if (item.key === 'permisos' && classificationPending()) {
                return Object.assign({}, merged, { status: 'Pendiente', desc: 'Se definir? cuando confirmes el subtipo de lentes.' });
            }
            if (item.key === 'permisos' && hasRestrictionToReview()) {
                return Object.assign({}, merged, { status: 'Segun restriccion', desc: 'Requerido por permiso o revision sectorial detectada.' });
            }
            return merged;
        });
    }
    function completedDocuments() {
        return activeDocumentItems().filter((item) => Boolean(state.documents[item.key])).length;
    }

    function requiredDocumentPending() {
        return ['factura', 'packing', 'billOfLading'].some((key) => !state.documents[key]) ||
            (hasRestrictionToReview() && !state.documents.permisos);
    }

    function renderClassificationHint() {
        const hs = state.classification.selectedHS;
        if (!state.product.name) {
            return 'Escribe tu producto y el sistema sugerirá una partida automáticamente.';
        }
        if (classificationPending()) {
            return 'Clasificacion pendiente: selecciona un subtipo de lentes para evitar permisos o partidas incorrectas.';
        }
        if (state.classification.loading) {
            return 'Buscando la partida sugerida de tu producto...';
        }
        if (hs && hs.codigo) {
            return `Partida sugerida: ${escapeHtml(hs.codigo)} · Confianza ${formatPercent(state.classification.confidence || 0)}`;
        }
        return 'Aún no encontramos una partida sugerida. Ajusta el nombre del producto para continuar.';
    }

    function riskLabel(risk) {
        if (!risk || risk.score == null || risk.pendienteConfirmacion || String(risk.estado || '').toUpperCase() === 'PENDIENTE') return { title: 'Pendiente', color: '#f59e0b' };
        const score = Number(risk && risk.score ? risk.score : 0);
        if (score <= 25) return { title: 'Bajo', color: '#1ea75b' };
        if (score <= 60) return { title: 'Medio', color: '#f59e0b' };
        return { title: 'Alto', color: '#ef4444' };
    }

    function riskNarrative(risk, label) {
        if (!risk) return 'Aún no tenemos suficientes datos para calcular el riesgo.';
        if (risk.pendienteConfirmacion || String(risk.estado || '').toUpperCase() === 'PENDIENTE' || risk.score == null) return risk.mensajeCanal || 'Riesgo provisional: falta confirmar la clasificación o revisar los permisos antes de tomarlo como definitivo.';
        if (label === 'Bajo') return 'Tu operación presenta un nivel de riesgo bajo.';
        if (label === 'Medio') return 'Tu operación requiere una revisión adicional antes de continuar.';
        return 'Tu operación presenta un nivel de riesgo alto y necesita validación previa.';
    }

    function costLegendValues(source) {
        const breakdown = currentCostBreakdown(source);
        const tipoCambio = breakdown ? numberFrom(breakdown.tipoCambio, 0) || 3.75 : 3.75;
        const toPen = (value) => Math.round(numberFrom(value, 0) * tipoCambio * 100) / 100;
        if (breakdown) {
            const totalUsd = numberFrom(breakdown.totalUsd, 0);
            const totalPen = numberFrom(breakdown.totalPen, 0) || Math.round(totalUsd * tipoCambio * 100) / 100;
            return {
                total: totalPen,
                totalUsd,
                fobUsd: numberFrom(breakdown.fobUsd, 0),
                fobPen: toPen(breakdown.fobUsd),
                fleteUsd: numberFrom(breakdown.fleteUsd, 0),
                fletePen: toPen(breakdown.fleteUsd),
                seguroUsd: numberFrom(breakdown.seguroUsd, 0),
                seguroPen: toPen(breakdown.seguroUsd),
                cifUsd: numberFrom(breakdown.cifUsd, 0),
                cifPen: toPen(breakdown.cifUsd),
                montoIgv: toPen(breakdown.igvUsd),
                montoIpm: toPen(breakdown.ipmUsd),
                montoAdValorem: toPen(breakdown.adValoremUsd),
                percepcion: toPen(breakdown.percepcionUsd),
                agenteAduana: toPen(breakdown.gastosOperativosUsd),
                almacenaje: 0,
                otrosCostos: toPen(numberFrom(breakdown.seguroUsd, 0) + numberFrom(breakdown.ipmUsd, 0)),
                tipoCambio,
                assumptions: Array.isArray(breakdown.assumptions) ? breakdown.assumptions : [],
                status: String(breakdown.calculationStatus || 'PARTIAL')
            };
        }
        const quote = source && source.importacion ? source.importacion : source;
        const fobUsd = Number(quote && quote.valorFob ? quote.valorFob : numberFrom(state.commercial.fob, 0));
        const fleteUsd = Number(quote && quote.flete ? quote.flete : numberFrom(state.commercial.flete, 0));
        const seguroUsd = Number(quote && quote.seguro ? quote.seguro : numberFrom(state.commercial.seguro, 0));
        const adValoremUsd = Number(quote && quote.montoAdValorem ? quote.montoAdValorem : 0);
        const igvUsd = Number(quote && quote.montoIgv ? quote.montoIgv : 0);
        const ipmUsd = Number(quote && quote.montoIpm ? quote.montoIpm : 0);
        const cifUsd = Number(quote && quote.valorCif ? quote.valorCif : (fobUsd + fleteUsd + seguroUsd));
        const agenteAduana = fobUsd > 0 ? Math.round(fobUsd * 0.08 * 100) / 100 : 0;
        const almacenaje = fleteUsd > 0 ? Math.round(fleteUsd * 0.35 * 100) / 100 : 0;
        const otrosUsd = seguroUsd + ipmUsd;
        const totalUsd = adValoremUsd + igvUsd + ipmUsd + agenteAduana + almacenaje + otrosUsd;
        const totalPen = Math.round(totalUsd * tipoCambio * 100) / 100;
        const assumptions = [];
        if (fobUsd > 0 && totalPen < 1) { assumptions.push('El monto total queda muy bajo por la escala reducida de la operacion; revisa FOB, flete y tributos aplicables.'); }
        if (tipoCambio === 3.75 && !(breakdown && breakdown.tipoCambio)) { assumptions.push('Se uso un tipo de cambio referencial para la vista preliminar.'); }
        return {
            total: totalPen,
            totalUsd,
            fobUsd,
            fobPen: toPen(fobUsd),
            fleteUsd,
            fletePen: toPen(fleteUsd),
            seguroUsd,
            seguroPen: toPen(seguroUsd),
            cifUsd,
            cifPen: toPen(cifUsd),
            montoIgv: toPen(igvUsd),
            montoIpm: toPen(ipmUsd),
            montoAdValorem: toPen(adValoremUsd),
            percepcion: toPen(quote && quote.percepcion ? quote.percepcion : 0),
            agenteAduana: toPen(agenteAduana),
            almacenaje: toPen(almacenaje),
            otrosCostos: toPen(otrosUsd),
            tipoCambio,
            assumptions,
            status: 'PARTIAL'
        };
    }
    function currentCostBreakdown(source) {
        if (source && source.costBreakdown) return source.costBreakdown;
        if (state.costs.quote && state.costs.quote.costBreakdown) return state.costs.quote.costBreakdown;
        return null;
    }

    function downloadPdf() {
        const id = Number(state.finalResult && state.finalResult.id ? state.finalResult.id : 0);
        if (!id) {
            showToast('PDF no disponible', 'Primero guarda el expediente final.', false);
            return;
        }
        window.open(`${apiUrl('importacion/dam/descargar')}?id=${encodeURIComponent(id)}`, '_blank', 'noopener');
    }

    function openTracking() {
        const id = Number(state.finalResult && state.finalResult.id ? state.finalResult.id : 0);
        if (!id) {
            window.location.href = `${ctxPath}/seguimiento.jsp`;
            return;
        }
        window.location.href = `${ctxPath}/historial.jsp?operacionId=${encodeURIComponent(id)}`;
    }

    function bindEvents() {
        if (root.grid) {
            root.grid.addEventListener('click', (event) => {
                handleClick(event).catch((error) => console.error(error));
            });
            root.grid.addEventListener('input', handleInput);
            root.grid.addEventListener('change', handleChange);
        }
    }

    function renderLogoMark() {
        return `
            <svg viewBox="0 0 40 40" width="38" height="38" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M20 3 34 10.8v18.4L20 37 6 29.2V10.8L20 3Z" fill="#1F5EFF" fill-opacity=".12" stroke="#1F5EFF" stroke-width="2"/>
                <path d="M20 7.5 29.5 12.7v14.6L20 32.5 10.5 27.3V12.7L20 7.5Z" stroke="#1F5EFF" stroke-width="2"/>
                <path d="M15 13.5v13M20 10.6v18.8M25 13.5v10.5" stroke="#1F5EFF" stroke-width="2.4" stroke-linecap="round"/>
            </svg>
        `;
    }

    function renderMiniIcon(kind) {
        switch (kind) {
            case 'document':
                return '&#128196;';
            case 'ship':
                return '&#9992;';
            case 'globe':
                return '&#127760;';
            case 'shield':
                return '&#128737;';
            default:
                return '&bull;';
        }
    }

    function renderPersonIcon() {
        return `
            <svg viewBox="0 0 64 64" width="52" height="52" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="32" cy="18" r="10" fill="currentColor"></circle>
                <path d="M12 52c0-11 8.95-20 20-20s20 9 20 20" fill="currentColor"></path>
            </svg>
        `;
    }

    function renderBuildingIcon() {
        return `
            <svg viewBox="0 0 64 64" width="52" height="52" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 52V12h24v40M36 52V24h16v28" stroke="currentColor" stroke-width="4"></path>
                <path d="M20 20h8M20 28h8M20 36h8M44 32h4M44 40h4" stroke="currentColor" stroke-width="4" stroke-linecap="round"></path>
            </svg>
        `;
    }

    function renderShieldIcon() {
        return `
            <svg viewBox="0 0 64 64" width="52" height="52" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M32 8 50 14v14c0 12-7.8 22.8-18 28-10.2-5.2-18-16-18-28V14l18-6Z" stroke="currentColor" stroke-width="4"></path>
                <path d="m22 31 7 7 13-14" stroke="currentColor" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"></path>
            </svg>
        `;
    }

    function renderLogisticsIllustration() {
        return `
            <svg viewBox="0 0 520 260" width="100%" height="100%" fill="none" xmlns="http://www.w3.org/2000/svg">
                <rect x="310" y="40" width="120" height="120" rx="14" fill="#2d62ff" fill-opacity=".18"></rect>
                <rect x="330" y="25" width="150" height="145" rx="18" fill="#2055e8" fill-opacity=".28"></rect>
                <rect x="355" y="45" width="110" height="110" rx="12" fill="#1f4ed8" fill-opacity=".5"></rect>
                <path d="M105 160h210v26H105z" fill="#0f3fbb"></path>
                <path d="M88 136h200l24 50H66l22-50Z" fill="#1f5eff"></path>
                <path d="M74 180h244v10H74z" fill="#f97316"></path>
                <rect x="168" y="102" width="92" height="38" rx="8" fill="#f97316"></rect>
                <rect x="440" y="118" width="46" height="46" rx="8" fill="#f7ba60"></rect>
                <rect x="402" y="132" width="40" height="36" rx="8" fill="#f2c47a"></rect>
                <rect x="362" y="98" width="66" height="92" rx="10" fill="#fff" stroke="#d5e0f7" stroke-width="3"></rect>
                <path d="M381 120h28M381 140h28M381 160h28" stroke="#2d62ff" stroke-width="5" stroke-linecap="round"></path>
                <circle cx="374" cy="120" r="6" fill="#2d62ff"></circle>
                <circle cx="374" cy="140" r="6" fill="#2d62ff"></circle>
                <circle cx="374" cy="160" r="6" fill="#2d62ff"></circle>
            </svg>
        `;
    }

    function renderCalendarIllustration() {
        return `
            <svg viewBox="0 0 280 180" width="100%" height="100%" fill="none" xmlns="http://www.w3.org/2000/svg">
                <rect x="34" y="30" width="144" height="112" rx="16" fill="#eef4ff" stroke="#d5e0f7" stroke-width="3"></rect>
                <rect x="34" y="52" width="144" height="18" fill="#2d62ff" fill-opacity=".12"></rect>
                <path d="M68 18v24M144 18v24" stroke="#8ba5dd" stroke-width="5" stroke-linecap="round"></path>
                ${[0,1,2,3,4].map((row) => [0,1,2,3,4].map((col) => `
                    <rect x="${56 + (col * 22)}" y="${80 + (row * 16)}" width="12" height="10" rx="3" fill="${row === 0 && col === 4 ? '#2d62ff' : '#d9e4fb'}"></rect>
                `).join('')).join('')}
                <circle cx="206" cy="122" r="38" fill="#eef4ff" stroke="#2d62ff" stroke-width="4"></circle>
                <path d="M206 122V98M206 122l16 10" stroke="#2d62ff" stroke-width="4" stroke-linecap="round"></path>
            </svg>
        `;
    }

    async function init() {
        bindEvents();
        if (config.forceNewEntry && config.draftExists && serverDraft && Number(config.draftStep || 0) > 1) {
            modalOpen = true;
        }
        render();
        await ensureStepData(state.currentStep);
        render();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', () => {
            init().catch((error) => console.error(error));
        }, { once: true });
    } else {
        init().catch((error) => console.error(error));
    }
})();
