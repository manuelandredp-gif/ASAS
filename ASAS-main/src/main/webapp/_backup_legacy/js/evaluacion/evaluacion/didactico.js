// ==========================================================================
// IMPORTEASE - DIDACTIC HELPERS & JARGON SIMPLIFIER
// ==========================================================================

window.ImportEaseWizard = window.ImportEaseWizard || {};

(function(W) {
    const GLOSARIO_SIMPLE = {
        ruc: {
            titulo: "RUC (Registro Unico de Contribuyentes)",
            simple: "Es el identificador tributario de tu negocio ante la SUNAT."
        },
        partida: {
            titulo: "Partida Arancelaria",
            simple: "Es el codigo que Aduanas usa para clasificar tu producto y calcular impuestos o permisos."
        },
        incoterm: {
            titulo: "Incoterm",
            simple: "Define quien paga transporte, seguro y desde que punto cambia la responsabilidad."
        },
        fob: {
            titulo: "Valor FOB",
            simple: "Es el costo del producto sin incluir flete internacional ni seguro."
        },
        flete: {
            titulo: "Flete Internacional",
            simple: "Es el costo de transportar tu mercancia hasta Peru."
        },
        seguro: {
            titulo: "Seguro de Transporte",
            simple: "Protege la mercancia ante danos o perdidas durante el traslado."
        },
        vuce: {
            titulo: "VUCE",
            simple: "Es la plataforma para solicitar permisos de productos regulados."
        }
    };

    W.initDidactico = function() {
        const nivel = window.userNivelExperiencia || 'NUNCA';
        const toggle = document.getElementById('didacticoToggle');

        if (toggle) {
            W.modoDidacticoActivo = toggle.checked;
            toggle.addEventListener('change', (event) => {
                W.modoDidacticoActivo = event.target.checked;
                W.aplicarModoDidacticoState();
                if (typeof W.updateCIFCalculations === 'function') {
                    W.updateCIFCalculations();
                }
            });
        } else {
            W.modoDidacticoActivo = (nivel === 'NUNCA' || nivel === 'POCO');
        }

        document.querySelectorAll('.tooltip-container').forEach((el) => {
            el.addEventListener('click', function(event) {
                if (!W.modoDidacticoActivo) return;
                const card = this.querySelector('.tooltip-card');
                if (card) {
                    document.querySelectorAll('.tooltip-card').forEach((item) => {
                        if (item !== card) item.style.display = '';
                    });
                    card.style.display = card.style.display === 'block' ? '' : 'block';
                }
                event.stopPropagation();
            });
        });

        document.addEventListener('click', function() {
            document.querySelectorAll('.tooltip-card').forEach((card) => {
                card.style.display = '';
            });
        });

        W.inyectarExplicacionesDidacticas();
        W.aplicarModoDidacticoState();
    };

    W.aplicarModoDidacticoState = function() {
        const active = Boolean(W.modoDidacticoActivo);

        document.querySelectorAll('.didactic-box').forEach((el) => {
            el.classList.toggle('hidden', !active);
        });

        document.querySelectorAll('.tooltip-container').forEach((el) => {
            el.classList.toggle('cursor-help', active);
            el.classList.toggle('border-b', active);
            el.classList.toggle('border-indigo-400', active);
            el.classList.toggle('border-dashed', active);
            const card = el.querySelector('.tooltip-card');
            if (card && !active) {
                card.style.display = 'none';
            }
        });

        const toggle = document.getElementById('didacticoToggle');
        if (toggle && toggle.checked !== active) {
            toggle.checked = active;
        }

        const modeLabel = document.getElementById('didacticoModeLabel');
        if (modeLabel) {
            modeLabel.innerText = active ? 'Modo Principiante' : 'Modo Experto';
        }
    };

    W.inyectarExplicacionesDidacticas = function() {
        addHint('#rucFieldContainer label', 'didactic-hint-ruc', GLOSARIO_SIMPLE.ruc);
        addHint('#stepGroup-2 h2', 'didactic-hint-partida', GLOSARIO_SIMPLE.partida, true);

        const fobLabel = document.querySelector('label[for="logFob"]') || W.findLabelByText("Costo del producto (FOB)");
        appendSmallHint(fobLabel, 'didactic-hint-fob', GLOSARIO_SIMPLE.fob.simple);

        appendSmallHint(W.findLabelByText("cuanto te cobra"), 'didactic-hint-flete', GLOSARIO_SIMPLE.flete.simple);
        appendSmallHint(W.findLabelByText("incluye seguro"), 'didactic-hint-seguro', GLOSARIO_SIMPLE.seguro.simple);

        const incotermTitle = W.findLabelByText("Quien paga");
        if (incotermTitle && !document.getElementById('didactic-hint-incoterm')) {
            const hint = document.createElement('p');
            hint.id = 'didactic-hint-incoterm';
            hint.className = 'didactic-box text-[10px] text-[#2563eb] font-semibold mt-1 mb-2 leading-relaxed';
            hint.innerText = GLOSARIO_SIMPLE.incoterm.simple;
            incotermTitle.parentNode.insertBefore(hint, incotermTitle.nextSibling);
        }

        const vuceCard = document.querySelector('#vuceStatusCard5');
        if (vuceCard && !document.getElementById('didactic-hint-vuce')) {
            const hint = createInfoBox('didactic-hint-vuce', GLOSARIO_SIMPLE.vuce);
            vuceCard.parentNode.insertBefore(hint, vuceCard);
        }
    };

    W.findLabelByText = function(text) {
        const normalizedNeedle = normalizeText(text);
        const labels = document.querySelectorAll('label');
        for (const label of labels) {
            if (normalizeText(label.textContent).includes(normalizedNeedle)) {
                return label;
            }
        }
        return null;
    };

    W.mostrarOnboardingWizard = function() {
        const ctx = (window.ImportEase && window.ImportEase.ctx) || window.ctx || '';
        window.location.href = String(ctx || '').replace(/\/$/, '') + '/onboarding.jsp';
    };

    function addHint(selector, id, entry, asInfoBox) {
        const target = document.querySelector(selector);
        if (!target || document.getElementById(id)) {
            return;
        }
        const hint = asInfoBox ? createInfoBox(id, entry) : document.createElement('p');
        if (!asInfoBox) {
            hint.id = id;
            hint.className = 'didactic-box text-[10px] text-[#2563eb] font-semibold mt-1 leading-relaxed';
            hint.innerText = entry.simple;
        }
        target.parentNode.insertBefore(hint, target.nextSibling);
    }

    function appendSmallHint(target, id, text) {
        if (!target || document.getElementById(id)) {
            return;
        }
        const hint = document.createElement('span');
        hint.id = id;
        hint.className = 'didactic-box block text-[9px] text-[#4b5563] font-normal mt-0.5';
        hint.innerText = text;
        target.appendChild(hint);
    }

    function createInfoBox(id, entry) {
        const box = document.createElement('div');
        box.id = id;
        box.className = 'didactic-box mt-3 p-3.5 bg-[#eff6ff] border border-[#bfdbfe] rounded-xl text-[11px] text-[#1e40af] font-semibold leading-relaxed flex gap-2 items-start';
        box.innerHTML = '<span class="text-base mt-0.5">i</span><div><strong class="text-[#1a1d2e] block mb-0.5"></strong><span></span></div>';
        box.querySelector('strong').textContent = entry.titulo;
        box.querySelector('span:last-child').textContent = entry.simple;
        return box;
    }

    function normalizeText(value) {
        return String(value || '')
            .normalize('NFD')
            .replace(/[\u0300-\u036f]/g, '')
            .toLowerCase();
    }
})(window.ImportEaseWizard);
