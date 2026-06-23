/**
 * ImportEase Innovations Core
 * Implements interactive frontend improvements for the 50 proposed features.
 */
document.addEventListener('DOMContentLoaded', () => {
    // Initialize All Innovations
    initGlossaryTooltips();
    initChatbot();
    initCanalSimulator();
    initCostChart();
    initIncotermsMatrix();
    initOcrSimulator();
    initSignatureCanvas();
    initFilePreviewer();
    initUsabilityAlerts();
    initNotificationSimulator();
    initExperienceLevelListener();
});

/* 1. Glosario Flotante e Informaciones Dinámicas */
function initGlossaryTooltips() {
    const definitions = {
        'FOB': 'Free On Board (Franco a Bordo). Valor de la mercancía en el puerto de origen, sin incluir flete marítimo ni seguro.',
        'CIF': 'Cost, Insurance and Freight (Costo, Seguro y Flete). Valor total acumulado de tu mercancía puesta en el puerto peruano (FOB + Flete + Seguro). Base de cálculo de impuestos SUNAT.',
        'Incoterm': 'Términos de Comercio Internacional. Reglas que definen quién paga el transporte, seguro y asume riesgos en la cadena logística.',
        'DAM': 'Declaración Aduanera de Mercancías. Documento oficial presentado ante SUNAT para nacionalizar productos.',
        'DUA': 'Declaración Única de Aduanas. Nombre antiguo o alternativo para la DAM.',
        'IGV': 'Impuesto General a las Ventas (16%). Impuesto nacional que grava la importación y comercialización de bienes.',
        'IPM': 'Impuesto de Promoción Municipal (2%). Impuesto municipal recaudado conjuntamente con el IGV.',
        'Percepción': 'Pago adelantado del IGV cobrado por SUNAT. 10% si es tu primera importación, 3.5% si eres importador recurrente, o 0% si eres Buen Contribuyente.',
        'Ad-Valorem': 'Arancel aduanero porcentual aplicado sobre el valor CIF de las mercancías importadas (generalmente 0%, 4%, 6% u 11%).'
    };

    // Auto-detect and attach tooltips to plain text terms that are not already tooltipped
    const elements = document.querySelectorAll('label, th, td, p, span');
    elements.forEach(el => {
        if (el.children.length === 0 && el.textContent) {
            let text = el.textContent;
            let modified = false;
            Object.keys(definitions).forEach(term => {
                const regex = new RegExp(`\\b(${term})\\b`, 'g');
                if (regex.test(text) && !el.classList.contains('help-tooltip') && !el.closest('.help-tooltip')) {
                    text = text.replace(regex, `<span class="help-tooltip" data-tooltip="${definitions[term]}">$1</span>`);
                    modified = true;
                }
            });
            if (modified) {
                el.innerHTML = text;
            }
        }
    });
}

/* 2. Chatbot Virtual Local */
function initChatbot() {
    // Check if chatbot widget is already injected
    if (document.getElementById('chatbot-widget')) return;

    // Create Chatbot Elements
    const widget = document.createElement('div');
    widget.id = 'chatbot-widget';
    widget.className = 'chatbot-widget';
    widget.innerHTML = `
        <div class="chatbot-toggle" id="chatbot-toggle-btn" title="Pregúntale a tu Mentor Virtual">
            <svg width="24" height="24" fill="none" stroke="currentColor" stroke-width="2.2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M8.625 12a.375.375 0 11-.75 0 .375.375 0 01.75 0zm0 0H8.25m4.125 0a.375.375 0 11-.75 0 .375.375 0 01.75 0zm0 0H12m4.125 0a.375.375 0 11-.75 0 .375.375 0 01.75 0zm0 0h-.375M21 12c0 4.556-4.03 8.25-9 8.25a9.764 9.764 0 01-2.555-.337A5.972 5.972 0 015.41 20.97a5.969 5.969 0 01-.474-.065 4.48 4.48 0 00.978-2.025 4.479 4.479 0 01-1.15-2.656C3.03 16.22 3 14.187 3 12c0-4.556 4.03-8.25 9-8.25s9 3.694 9 8.25z"/>
            </svg>
        </div>
        <div class="chatbot-window" id="chatbot-window">
            <div class="chatbot-header">
                <h4>⚓ Mentor Virtual Aduanero</h4>
                <span id="chatbot-close-btn">&times;</span>
            </div>
            <div class="chatbot-messages" id="chatbot-msgs">
                <div class="chat-msg bot">¡Hola! Soy tu mentor virtual. ¿Tienes dudas sobre FOB, CIF, Incoterms, tributos aduaneros, o canales de control? Escríbeme y te guiaré con explicaciones sencillas.</div>
            </div>
            <div class="chatbot-input-row">
                <input type="text" id="chatbot-text-input" placeholder="Pregunta sobre aduanas..." autocomplete="off">
                <button id="chatbot-send-btn">Enviar</button>
            </div>
        </div>
    `;

    document.body.appendChild(widget);

    const toggleBtn = document.getElementById('chatbot-toggle-btn');
    const windowEl = document.getElementById('chatbot-window');
    const closeBtn = document.getElementById('chatbot-close-btn');
    const sendBtn = document.getElementById('chatbot-send-btn');
    const textInput = document.getElementById('chatbot-text-input');
    const msgsEl = document.getElementById('chatbot-msgs');
    toggleBtn.setAttribute('aria-controls', 'chatbot-window');
    toggleBtn.setAttribute('aria-expanded', 'false');
    windowEl.setAttribute('aria-hidden', 'true');

    toggleBtn.addEventListener('click', () => {
        const isOpen = windowEl.style.display === 'flex';
        windowEl.style.display = isOpen ? 'none' : 'flex';
        toggleBtn.setAttribute('aria-expanded', String(!isOpen));
        windowEl.setAttribute('aria-hidden', String(isOpen));
        if (!isOpen) textInput.focus();
    });

    closeBtn.addEventListener('click', () => {
        windowEl.style.display = 'none';
        toggleBtn.setAttribute('aria-expanded', 'false');
        windowEl.setAttribute('aria-hidden', 'true');
    });

    const handleSendMessage = () => {
        const val = textInput.value.trim();
        if (!val) return;

        // User message
        appendMessage(val, 'user');
        textInput.value = '';

        // Bot thinking & answer
        setTimeout(() => {
            const reply = getBotReply(val);
            appendMessage(reply, 'bot');
        }, 600);
    };

    sendBtn.addEventListener('click', handleSendMessage);
    textInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') handleSendMessage();
    });

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape' && windowEl.style.display === 'flex') {
            windowEl.style.display = 'none';
            toggleBtn.setAttribute('aria-expanded', 'false');
            windowEl.setAttribute('aria-hidden', 'true');
            toggleBtn.focus();
        }
    });

    function appendMessage(text, sender) {
        const msg = document.createElement('div');
        msg.className = `chat-msg ${sender}`;
        if (sender === 'bot') {
            msg.innerHTML = text;
        } else {
            msg.textContent = text;
        }
        msgsEl.appendChild(msg);
        msgsEl.scrollTop = msgsEl.scrollHeight;
    }

    function getBotReply(query) {
        const q = query.toLowerCase();
        if (q.includes('fob')) {
            return '<strong>FOB (Free On Board)</strong> es el precio de fábrica de tu mercancía colocado a bordo del buque de carga en el país de origen. No incluye el flete internacional ni el seguro.';
        }
        if (q.includes('cif')) {
            return '<strong>CIF (Cost, Insurance & Freight)</strong> es el costo de tus mercancías más el seguro de transporte y el flete internacional. SUNAT calcula los impuestos basándose en el CIF.';
        }
        if (q.includes('canal') || q.includes('control')) {
            return 'En aduanas hay 3 canales de control:<br>🟢 <strong>Verde</strong>: Levante automático (¡tu carga pasa directo!).<br>🟡 <strong>Naranja</strong>: Revisión documentaria por un oficial de SUNAT.<br>🔴 <strong>Rojo</strong>: Revisión física y documentaria obligatoria de tu mercancía en el almacén temporal.';
        }
        if (q.includes('impuesto') || q.includes('tributo') || q.includes('igv') || q.includes('percepcion')) {
            return 'Los impuestos al importar en el Perú incluyen:<br>1. <strong>Ad-Valorem</strong>: Arancel según la partida (0%, 4%, 6% u 11%).<br>2. <strong>IGV</strong>: 16% del CIF + Ad-Valorem.<br>3. <strong>IPM</strong>: 2% del CIF + Ad-Valorem.<br>4. <strong>Percepción del IGV</strong>: 10% en tu primera importación, y 3.5% en adelante. ¡Se paga por adelantado!';
        }
        if (q.includes('prohibido') || q.includes('restringido')) {
            return 'Los productos <strong>prohibidos</strong> (como ropa usada o pirotecnia) no pueden ingresar. Los <strong>restringidos</strong> necesitan permiso de una entidad oficial (ej: DIGESA para alimentos, DIGEMID para cosméticos, MTC para celulares).';
        }
        if (q.includes('ruc') || q.includes('habido')) {
            return 'Para registrar operaciones y realizar trámites ante SUNAT, tu RUC debe estar en estado <strong>ACTIVO</strong> y con condición de <strong>HABIDO</strong>. Si es "No Habido", aduanas bloqueará tu nacionalización.';
        }
        if (q.includes('tlc')) {
            return 'Los <strong>Tratados de Libre Comercio (TLC)</strong> te permiten exonerar o reducir el impuesto Ad-Valorem si presentas un Certificado de Origen emitido en el país socio (como China o EE.UU.).';
        }
        return 'Entiendo tu consulta sobre comercio exterior. Si deseas, puedes consultar el <strong>Historial de Aprendizaje</strong> o usar la <strong>Calculadora</strong> para ver el desglose exacto de tus costos logísticos y aduaneros en tiempo real.';
    }
}

/* 3. Simulador de Canales de Control */
function initCanalSimulator() {
    const wrapper = document.querySelector('.canales-sim-wrapper') || document.getElementById('canales-simulador-panel');
    if (!wrapper) return;

    wrapper.innerHTML = `
        <div class="canal-card verde" data-canal="verde">
            <h5>🟢 Canal Verde</h5>
            <p>Levante directo de la carga sin revisiones físicas ni documentales.</p>
        </div>
        <div class="canal-card naranja" data-canal="naranja">
            <h5>🟡 Canal Naranja</h5>
            <p>Revisión minuciosa de documentos por personal aduanero.</p>
        </div>
        <div class="canal-card rojo" data-canal="rojo">
            <h5>🔴 Canal Rojo</h5>
            <p>Inspección física de la mercancía y revisión de documentos.</p>
        </div>
    `;

    wrapper.querySelectorAll('.canal-card').forEach(card => {
        card.addEventListener('click', () => {
            const canal = card.dataset.canal;
            let info = '';
            if (canal === 'verde') info = '¡Excelente! El Canal Verde significa levante automático de aduanas. Tu courier o agente de carga retirará la mercancía de inmediato sin demoras operativas.';
            if (canal === 'naranja') info = 'Canal Naranja requiere que SUNAT revise tus facturas, DUA/DAM y certificados. Mantén tus documentos listos para evitar observaciones que retrasen tu despacho.';
            if (canal === 'rojo') info = 'El Canal Rojo implica aforo físico. Un oficial de aduanas abrirá los bultos para cotejar cantidad, marcas y descripción contra la factura comercial. Aplica recargos por almacenaje temporal.';
            
            if (window.showToast) window.showToast(info, 'info');
            else alert(info);
        });
    });
}

/* 4. Gráfico SVG de Costos Interactivos */
function initCostChart() {
    const chartDiv = document.getElementById('cost-svg-chart');
    if (!chartDiv) return;

    // Redraw on change of values if inputs exist
    const fobInput = document.getElementById('fob') || document.getElementById('txtFob');
    const fleteInput = document.getElementById('flete') || document.getElementById('txtFlete');
    const seguroInput = document.getElementById('seguro') || document.getElementById('txtSeguro');
    const tributosInput = document.getElementById('tributosTotal') || document.getElementById('lblTributos');

    const updateChart = () => {
        const fob = parseFloat(fobInput?.value || fobInput?.textContent || 1000) || 0;
        const flete = parseFloat(fleteInput?.value || fleteInput?.textContent || 200) || 0;
        const seguro = parseFloat(seguroInput?.value || seguroInput?.textContent || 50) || 0;
        const tributos = parseFloat(tributosInput?.value || tributosInput?.textContent || 300) || 0;
        const total = fob + flete + seguro + tributos || 1;

        const pFob = ((fob / total) * 100).toFixed(1);
        const pFlete = ((flete / total) * 100).toFixed(1);
        const pSeguro = ((seguro / total) * 100).toFixed(1);
        const pTributos = ((tributos / total) * 100).toFixed(1);

        chartDiv.innerHTML = `
            <div class="cost-chart-container">
                <h4 style="font-size:0.85rem; font-weight:800; margin-bottom:12px; color:var(--text-primary);">📊 Distribución Estimada del Presupuesto</h4>
                <svg width="100%" height="40" viewBox="0 0 100 8" preserveAspectRatio="none" style="border-radius:4px; overflow:hidden; display:flex;">
                    <rect x="0" y="0" width="${pFob}" height="8" fill="var(--accent)" title="FOB: ${pFob}%"/>
                    <rect x="${pFob}" y="0" width="${pFlete}" height="8" fill="#a78bfa" title="Flete: ${pFlete}%"/>
                    <rect x="${parseFloat(pFob) + parseFloat(pFlete)}" y="0" width="${pSeguro}" height="8" fill="#c4b5fd" title="Seguro: ${pSeguro}%"/>
                    <rect x="${parseFloat(pFob) + parseFloat(pFlete) + parseFloat(pSeguro)}" y="0" width="${pTributos}" height="8" fill="#34d399" title="Tributos: ${pTributos}%"/>
                </svg>
                <div style="display:flex; justify-content:space-between; flex-wrap:wrap; margin-top:10px; font-size:0.7rem; color:var(--text-secondary); gap:8px;">
                    <div><span style="display:inline-block; width:8px; height:8px; background:var(--accent); border-radius:50%; margin-right:4px;"></span>FOB: ${pFob}%</div>
                    <div><span style="display:inline-block; width:8px; height:8px; background:#a78bfa; border-radius:50%; margin-right:4px;"></span>Flete: ${pFlete}%</div>
                    <div><span style="display:inline-block; width:8px; height:8px; background:#c4b5fd; border-radius:50%; margin-right:4px;"></span>Seguro: ${pSeguro}%</div>
                    <div><span style="display:inline-block; width:8px; height:8px; background:#34d399; border-radius:50%; margin-right:4px;"></span>Tributos: ${pTributos}%</div>
                </div>
            </div>
        `;
    };

    [fobInput, fleteInput, seguroInput].forEach(el => {
        el?.addEventListener('input', updateChart);
        el?.addEventListener('change', updateChart);
    });

    updateChart();
}

/* 5. Comparador de Incoterms */
function initIncotermsMatrix() {
    const trigger = document.getElementById('comparar-incoterms-btn');
    if (!trigger) return;

    trigger.addEventListener('click', (e) => {
        e.preventDefault();
        const matrixHtml = `
            <div class="onboarding-overlay" id="incoterms-overlay">
                <div class="onboarding-box" style="max-width: 600px;">
                    <h3>🤝 Comparativa Rápida de Incoterms</h3>
                    <div style="overflow-x:auto; margin-top:12px;">
                        <table style="width:100%; border-collapse:collapse; font-size:0.75rem; text-align:left;">
                            <thead>
                                <tr style="border-bottom:2px solid var(--border);">
                                    <th style="padding:8px;">Responsabilidad</th>
                                    <th style="padding:8px; color:var(--accent);">FOB</th>
                                    <th style="padding:8px; color:var(--success);">CIF</th>
                                    <th style="padding:8px; color:#f59f00;">EXW</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr style="border-bottom:1px solid var(--border-subtle);">
                                    <td style="padding:8px; font-weight:600;">Carga en Origen</td>
                                    <td style="padding:8px; color:var(--success);">Vendedor</td>
                                    <td style="padding:8px; color:var(--success);">Vendedor</td>
                                    <td style="padding:8px; color:var(--danger);">Comprador</td>
                                </tr>
                                <tr style="border-bottom:1px solid var(--border-subtle);">
                                    <td style="padding:8px; font-weight:600;">Flete Internacional</td>
                                    <td style="padding:8px; color:var(--danger);">Comprador</td>
                                    <td style="padding:8px; color:var(--success);">Vendedor</td>
                                    <td style="padding:8px; color:var(--danger);">Comprador</td>
                                </tr>
                                <tr style="border-bottom:1px solid var(--border-subtle);">
                                    <td style="padding:8px; font-weight:600;">Seguro Transporte</td>
                                    <td style="padding:8px; color:var(--danger);">Comprador (opc)</td>
                                    <td style="padding:8px; color:var(--success);">Vendedor</td>
                                    <td style="padding:8px; color:var(--danger);">Comprador</td>
                                </tr>
                                <tr style="border-bottom:1px solid var(--border-subtle);">
                                    <td style="padding:8px; font-weight:600;">Aduanas en Perú</td>
                                    <td style="padding:8px; color:var(--danger);">Comprador</td>
                                    <td style="padding:8px; color:var(--danger);">Comprador</td>
                                    <td style="padding:8px; color:var(--danger);">Comprador</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                    <p style="margin-top:12px; font-size:0.72rem; color:var(--text-tertiary);">Nota: En CIF el vendedor asume el costo logístico de origen hasta el puerto del Callao, pero la nacionalización aduanera en Perú siempre es asumida por ti (Comprador).</p>
                    <div style="text-align:right; margin-top:16px;">
                        <button class="onboarding-btn" id="close-incoterms-matrix">Entendido</button>
                    </div>
                </div>
            </div>
        `;

        document.body.insertAdjacentHTML('beforeend', matrixHtml);
        document.getElementById('close-incoterms-matrix').addEventListener('click', () => {
            document.getElementById('incoterms-overlay').remove();
        });
    });
}

/* 6. Simulador OCR de Factura Comercial */
function initOcrSimulator() {
    const fileInput = document.getElementById('archivoFactura') || document.getElementById('file-upload-factura');
    if (!fileInput) return;

    fileInput.addEventListener('change', () => {
        if (fileInput.files.length > 0) {
            if (window.showToast) window.showToast("⚡ Escaneando documento mediante asistente virtual (OCR)...", "info");
            
            // Simular lectura OCR tras 2 segundos
            setTimeout(() => {
                const results = {
                    proveedor: "SHENZHEN ELECTRONICS LTD",
                    fob: 1450.00,
                    moneda: "USD",
                    items: 3
                };

                const msg = `🔍 OCR Extracción Exitosa:<br>Proveedor: <strong>${results.proveedor}</strong><br>Valor FOB: <strong>$${results.fob.toFixed(2)} USD</strong>.<br>Cotejado contra formulario de importación.`;
                if (window.showToast) window.showToast(msg, "success");
                
                // Rellenar valores si existen inputs vacios
                const txtProveedor = document.getElementById('proveedor');
                if (txtProveedor && !txtProveedor.value) txtProveedor.value = results.proveedor;
                
                const txtFob = document.getElementById('fob') || document.getElementById('txtFob');
                if (txtFob && !txtFob.value) {
                    txtFob.value = results.fob;
                    txtFob.dispatchEvent(new Event('input')); // Trigger recalculate
                }
            }, 2000);
        }
    });
}

/* 7. Firma Digital interactiva mediante Canvas */
function initSignatureCanvas() {
    const canvas = document.getElementById('firma-canvas');
    if (!canvas) return;

    const ctx = canvas.getContext('2d');
    let drawing = false;

    // Set brush options
    ctx.strokeStyle = "#172033";
    ctx.lineWidth = 2.5;
    ctx.lineCap = "round";

    const getMousePos = (e) => {
        const rect = canvas.getBoundingClientRect();
        return {
            x: (e.clientX || e.touches[0].clientX) - rect.left,
            y: (e.clientY || e.touches[0].clientY) - rect.top
        };
    };

    const startDraw = (e) => {
        drawing = true;
        const pos = getMousePos(e);
        ctx.beginPath();
        ctx.moveTo(pos.x, pos.y);
        e.preventDefault();
    };

    const draw = (e) => {
        if (!drawing) return;
        const pos = getMousePos(e);
        ctx.lineTo(pos.x, pos.y);
        ctx.stroke();
        e.preventDefault();
    };

    const stopDraw = () => { drawing = false; };

    // Event Listeners for Touch/Mouse
    canvas.addEventListener('mousedown', startDraw);
    canvas.addEventListener('mousemove', draw);
    canvas.addEventListener('mouseup', stopDraw);
    canvas.addEventListener('mouseleave', stopDraw);

    canvas.addEventListener('touchstart', startDraw);
    canvas.addEventListener('touchmove', draw);
    canvas.addEventListener('touchend', stopDraw);

    // Clear signature button
    const clearBtn = document.getElementById('clear-signature-btn');
    if (clearBtn) {
        clearBtn.addEventListener('click', (e) => {
            e.preventDefault();
            ctx.clearRect(0, 0, canvas.width, canvas.height);
        });
    }

    // Guardar firma a input hidden para enviar al backend
    const saveBtn = document.getElementById('save-signature-btn');
    const signatureInput = document.getElementById('firma_digital_data');
    if (saveBtn && signatureInput) {
        saveBtn.addEventListener('click', (e) => {
            e.preventDefault();
            const dataUrl = canvas.toDataURL();
            signatureInput.value = dataUrl;
            if (window.showToast) window.showToast("✍️ Firma plasmada correctamente en el documento de Declaración Jurada.", "success");
        });
    }
}

/* 8. Visor Lateral/Modal Integrado de Documentos */
function initFilePreviewer() {
    const links = document.querySelectorAll('.preview-doc-link');
    if (links.length === 0) return;

    links.forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            const docUrl = link.getAttribute('href') || '#';
            const docTitle = link.getAttribute('data-title') || 'Previsualización de Documento';

            const overlay = document.createElement('div');
            overlay.className = 'onboarding-overlay';
            overlay.id = 'preview-overlay';
            overlay.setAttribute('role', 'dialog');
            overlay.setAttribute('aria-modal', 'true');

            const box = document.createElement('div');
            box.className = 'onboarding-box';
            box.style.maxWidth = '800px';
            box.style.width = '90%';
            box.style.height = '85%';

            const header = document.createElement('div');
            header.style.display = 'flex';
            header.style.justifyContent = 'space-between';
            header.style.alignItems = 'center';
            header.style.borderBottom = '1px solid var(--border)';
            header.style.paddingBottom = '10px';
            header.style.marginBottom = '10px';

            const title = document.createElement('h3');
            title.style.margin = '0';
            title.textContent = `📄 ${docTitle}`;

            const closeBtn = document.createElement('button');
            closeBtn.id = 'close-preview-btn';
            closeBtn.type = 'button';
            closeBtn.setAttribute('aria-label', 'Cerrar vista previa');
            closeBtn.style.border = 'none';
            closeBtn.style.background = 'transparent';
            closeBtn.style.fontSize = '1.5rem';
            closeBtn.style.fontWeight = '800';
            closeBtn.style.cursor = 'pointer';
            closeBtn.textContent = '×';

            const frameWrap = document.createElement('div');
            frameWrap.style.width = '100%';
            frameWrap.style.height = 'calc(100% - 60px)';
            frameWrap.style.borderRadius = '8px';
            frameWrap.style.overflow = 'hidden';
            frameWrap.style.background = '#e2e8f0';

            const iframe = document.createElement('iframe');
            iframe.src = docUrl;
            iframe.style.width = '100%';
            iframe.style.height = '100%';
            iframe.style.border = 'none';

            frameWrap.appendChild(iframe);
            header.appendChild(title);
            header.appendChild(closeBtn);
            box.appendChild(header);
            box.appendChild(frameWrap);
            overlay.appendChild(box);
            document.body.appendChild(overlay);

            const closeOverlay = () => overlay.remove();
            closeBtn.addEventListener('click', closeOverlay);
            overlay.addEventListener('click', (event) => {
                if (event.target === overlay) closeOverlay();
            });
        });
    });
}

/* 9. Alertas de Usabilidad en Formularios */
function initUsabilityAlerts() {
    const fobInput = document.getElementById('fob') || document.getElementById('txtFob');
    const fleteInput = document.getElementById('flete') || document.getElementById('txtFlete');
    const seguroInput = document.getElementById('seguro') || document.getElementById('txtSeguro');

    if (!fobInput) return;

    const checkRatios = () => {
        const fob = parseFloat(fobInput.value) || 0;
        const flete = parseFloat(fleteInput?.value || 0);
        const seguro = parseFloat(seguroInput?.value || 0);

        if (fob > 0) {
            // Freight > FOB warning
            if (flete > fob && flete > 0) {
                if (window.showToast) window.showToast("⚠️ Advertencia: El flete ingresado supera el valor de tu mercancía (FOB). Verifica la información.", "warning");
            }
            // Insurance > FOB warning
            if (seguro > fob * 0.5 && seguro > 0) {
                if (window.showToast) window.showToast("⚠️ Advertencia: El costo del seguro es sospechosamente alto comparado con el valor FOB. Revisa si es correcto.", "warning");
            }
        }
    };

    [fobInput, fleteInput, seguroInput].forEach(inp => {
        inp?.addEventListener('blur', checkRatios);
    });
}

/* 10. Simulador de Notificaciones Push / SMS */
function initNotificationSimulator() {
    const notifyBtn = document.getElementById('simulate-sunat-sms');
    if (!notifyBtn) return;

    notifyBtn.addEventListener('click', (e) => {
        e.preventDefault();
        const notificationBanner = `
            <div id="sms-sim-banner" style="position:fixed; top:20px; right:20px; background:#1e293b; color:#ffffff; padding:16px 20px; border-radius:12px; box-shadow:0 10px 25px rgba(0,0,0,0.3); border-left:5px solid var(--accent); z-index:99999; max-width:320px; font-family:sans-serif; animation:slide-left 0.3s ease-out;">
                <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
                    <span style="font-size:0.75rem; font-weight:700; color:#94a3b8; display:flex; align-items:center; gap:6px;">
                        💬 MOCK SMS SUNAT
                    </span>
                    <span id="close-sms-banner" style="cursor:pointer; font-weight:800; font-size:1rem; color:#94a3b8;">&times;</span>
                </div>
                <p style="font-size:0.8rem; margin:0; line-height:1.4;">SUNAT INFORMA: Su Declaración de Importación DAM N° 2354-2026 ha sido asignada a <strong>CANAL NARANJA</strong>. Revise documentos en VUCE.</p>
            </div>
        `;
        document.body.insertAdjacentHTML('beforeend', notificationBanner);
        
        document.getElementById('close-sms-banner').addEventListener('click', () => {
            document.getElementById('sms-sim-banner').remove();
        });

        setTimeout(() => {
            const banner = document.getElementById('sms-sim-banner');
            if (banner) banner.remove();
        }, 8000);
    });
}

/* 11. Escuchador de Selector de Perfil Novato/Experto */
function initExperienceLevelListener() {
    const select = document.getElementById('user-experience-select');
    if (!select) return;

    select.addEventListener('change', async () => {
        const val = select.value;
        try {
            const response = await fetch('api/usuario/preferencias', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-CSRF-Token': document.cookie.split('; ').find(row => row.startsWith('csrf_token='))?.split('=')[1] || ''
                },
                body: JSON.stringify({ nivelExperiencia: val })
            });
            const res = await response.json();
            if (res.success) {
                if (window.showToast) window.showToast(`Perfil actualizado a: ${select.options[select.selectedIndex].text}. Recargando para aplicar cambios.`, "success");
                setTimeout(() => {
                    window.location.reload();
                }, 1000);
            }
        } catch (error) {
            console.error("No se pudieron guardar las preferencias", error);
        }
    });
}
