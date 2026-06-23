<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" isELIgnored="true" %>
<%!
    private String escapeJs(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("<", "\\u003C").replace(">", "\\u003E").replace("&", "\\u0026");
    }

    private String escapeHtml(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    if (session.getAttribute("usuarioId") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String ctx = request.getContextPath();
    String csrfToken = request.getAttribute("csrfToken") != null ? String.valueOf(request.getAttribute("csrfToken")) : "";
    String csrfHeader = request.getAttribute("csrfHeader") != null ? String.valueOf(request.getAttribute("csrfHeader")) : "X-CSRF-TOKEN";
    String usuarioNombre = session.getAttribute("usuarioNombre") != null ? String.valueOf(session.getAttribute("usuarioNombre")) : "Importador";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="color-scheme" content="light">
    <title>ImportEase - Guía para principiantes</title>
    <meta name="description" content="Onboarding guiado de ImportEase para empezar tu primera importación en Perú.">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link href="css/main.css" rel="stylesheet">
    <style>
        body.onboarding-page {
            margin: 0;
            min-height: 100vh;
            font-family: 'Outfit', sans-serif;
            color: #f8fafc;
            background: linear-gradient(180deg, #0b0f19 0%, #060910 100%);
        }

        :root {
            --surface-0: transparent;
            --surface-1: rgba(17, 24, 39, 0.6);
            --surface-2: rgba(15, 23, 42, 0.6);
            --border: #1f2d47;
            --text-primary: #f8fafc;
            --text-secondary: #94a3b8;
            --text-tertiary: #64748b;
            --accent: #3b82f6;
        }

        .onboarding-section, .hero-visual, .feature-strip, .product-input,
        .result-hero, .requirement-card, .metric-card,
        .result-product-art, .onboarding-user {
            background: rgba(17, 24, 39, 0.6) !important;
            border-color: #1f2d47 !important;
            color: #f8fafc !important;
            backdrop-filter: blur(12px) !important;
            box-shadow: 0 18px 42px rgba(0, 0, 0, 0.5) !important;
        }

        .product-input {
            background: rgba(15, 23, 42, 0.6) !important;
            box-shadow: none !important;
        }

        .hero-title, .section-title, .feature-title, .result-title, .req-title,
        .metric-value, .onboarding-brand {
            color: #f8fafc !important;
        }

        .hero-text, .section-text, .feature-copy, .result-desc, .req-desc, .metric-label {
            color: #94a3b8 !important;
        }

        .feature:not(:last-child) {
            border-right-color: #1f2d47 !important;
        }

        .hero-visual::before {
            opacity: 0.15;
            filter: invert(1);
        }

        .onboarding-btn--primary, .step-badge {
            background: linear-gradient(135deg, #3b82f6, #2563eb) !important;
            color: #ffffff !important;
            border-color: transparent !important;
        }

        .onboarding-btn--outline, .popular-chip, .eyebrow, .feature-icon, .result-icon, .req-icon {
            background: rgba(30, 41, 59, 0.6) !important;
            border-color: #334155 !important;
            color: #60a5fa !important;
        }
        
        .onboarding-btn--ghost {
            color: #94a3b8 !important;
        }

        .onboarding-shell {
            width: min(1500px, calc(100% - 42px));
            margin: 28px auto 42px;
        }

        .onboarding-topbar {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 16px;
            margin-bottom: 22px;
        }

        .onboarding-brand,
        .onboarding-user {
            display: inline-flex;
            align-items: center;
            gap: 12px;
            color: #07164a;
            text-decoration: none;
            font-weight: 900;
        }

        .brand-mark {
            width: 44px;
            height: 44px;
            border-radius: 16px;
            display: grid;
            place-items: center;
            background: linear-gradient(135deg, #0b63f6, #1d4ed8);
            color: #fff;
            box-shadow: 0 18px 36px rgba(37, 99, 235, 0.24);
        }

        .brand-mark svg {
            width: 27px;
            height: 27px;
        }

        .onboarding-user {
            border: 1px solid #d6e4f5;
            border-radius: 999px;
            padding: 8px 14px;
            background: rgba(255, 255, 255, 0.78);
            box-shadow: 0 12px 28px rgba(15, 23, 42, 0.05);
            font-size: 0.88rem;
        }

        .onboarding-section {
            border: 1px solid #d9e6f5;
            border-radius: 30px;
            background: rgba(255, 255, 255, 0.94);
            box-shadow: 0 24px 70px rgba(15, 23, 42, 0.08);
            overflow: hidden;
            margin-bottom: 22px;
        }

        .hero-card {
            min-height: 610px;
            display: grid;
            grid-template-columns: minmax(0, 0.95fr) minmax(430px, 1.05fr);
            align-items: center;
            padding: clamp(30px, 4vw, 70px);
            gap: clamp(22px, 4vw, 56px);
        }

        .hero-copy {
            max-width: 580px;
        }

        .eyebrow {
            display: inline-flex;
            align-items: center;
            gap: 10px;
            border-radius: 999px;
            background: #eaf2ff;
            color: #0b63f6;
            padding: 8px 14px;
            font-size: 0.75rem;
            font-weight: 900;
            letter-spacing: 0.12em;
            text-transform: uppercase;
        }

        .step-badge {
            width: 44px;
            height: 44px;
            border-radius: 999px;
            display: inline-grid;
            place-items: center;
            background: #075df0;
            color: #fff;
            font-size: 1.2rem;
            font-weight: 900;
            box-shadow: 0 14px 26px rgba(37, 99, 235, 0.25);
        }

        .hero-title {
            margin: 30px 0 20px;
            font-size: clamp(3rem, 5.6vw, 5.8rem);
            line-height: 0.98;
            letter-spacing: -0.06em;
            font-weight: 900;
            color: #061339;
        }

        .hero-title span {
            color: #0b63f6;
        }

        .hero-text,
        .section-text {
            color: #41547b;
            font-size: clamp(1.05rem, 1.45vw, 1.38rem);
            line-height: 1.55;
            font-weight: 500;
        }

        .hero-actions,
        .section-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 16px;
            margin-top: 30px;
        }

        .onboarding-btn {
            min-height: 64px;
            border-radius: 16px;
            border: 1.5px solid #cfe0f5;
            padding: 0 28px;
            font: inherit;
            font-weight: 900;
            cursor: pointer;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
            text-decoration: none;
            transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease, background 0.18s ease;
        }

        .onboarding-btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 16px 34px rgba(15, 23, 42, 0.10);
        }

        .onboarding-btn--primary {
            background: linear-gradient(135deg, #0b63f6, #0348db);
            border-color: transparent;
            color: #fff;
            box-shadow: 0 18px 34px rgba(37, 99, 235, 0.25);
        }

        .onboarding-btn--outline {
            background: #fff;
            color: #075df0;
        }

        .onboarding-btn--ghost {
            background: transparent;
            color: #62708d;
            min-height: 48px;
            padding-inline: 16px;
        }

        .hero-visual {
            min-height: 520px;
            border-radius: 28px;
            position: relative;
            display: grid;
            place-items: center;
            background:
                radial-gradient(circle at 50% 22%, rgba(37, 99, 235, 0.12), transparent 42%),
                linear-gradient(180deg, #eef6ff 0%, #ffffff 86%);
            overflow: hidden;
        }

        .hero-visual::before {
            content: "";
            position: absolute;
            inset: 28px;
            background: url('css/cyber_world_map.png') center 8% / 84% auto no-repeat;
            opacity: 0.55;
        }

        .hero-visual img {
            position: relative;
            z-index: 1;
            width: min(88%, 720px);
            max-height: 520px;
            object-fit: contain;
            filter: drop-shadow(0 28px 32px rgba(15, 23, 42, 0.16));
        }

        .feature-strip {
            margin: 0 clamp(20px, 3vw, 44px) clamp(24px, 3vw, 46px);
            border: 1px solid #dce8f6;
            border-radius: 26px;
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            background: rgba(255, 255, 255, 0.86);
            box-shadow: 0 16px 44px rgba(15, 23, 42, 0.05);
        }

        .feature {
            display: flex;
            align-items: center;
            gap: 18px;
            padding: 26px;
            border-right: 1px solid #dce8f6;
        }

        .feature:last-child {
            border-right: 0;
        }

        .feature-icon,
        .result-icon {
            width: 58px;
            height: 58px;
            border-radius: 20px;
            display: grid;
            place-items: center;
            background: #eaf2ff;
            color: #075df0;
            font-weight: 900;
            flex: 0 0 auto;
        }

        .feature-title {
            font-weight: 900;
            color: #07164a;
        }

        .feature-copy {
            color: #506181;
            font-weight: 600;
            margin-top: 4px;
        }

        .analysis-card {
            padding: clamp(28px, 4vw, 64px);
            display: grid;
            grid-template-columns: minmax(0, 1.05fr) minmax(320px, 0.7fr);
            gap: clamp(22px, 4vw, 58px);
            align-items: center;
        }

        .section-title {
            margin: 26px 0 14px;
            color: #061339;
            font-size: clamp(2.3rem, 4.6vw, 4.3rem);
            line-height: 1.02;
            letter-spacing: -0.05em;
            font-weight: 900;
        }

        .product-search {
            margin-top: 34px;
            position: relative;
        }

        .product-input {
            width: 100%;
            height: 74px;
            border-radius: 18px;
            border: 2px solid #cfe0f5;
            padding: 0 72px 0 28px;
            font: inherit;
            font-size: clamp(1.05rem, 1.65vw, 1.45rem);
            font-weight: 700;
            color: #07164a;
            outline: none;
            background: #fff;
            box-sizing: border-box;
        }

        .product-input:focus {
            border-color: #0b63f6;
            box-shadow: 0 0 0 5px rgba(37, 99, 235, 0.12);
        }

        .search-glyph {
            position: absolute;
            right: 24px;
            top: 50%;
            transform: translateY(-50%);
            color: #526487;
            font-size: 2rem;
        }

        .analysis-image {
            display: grid;
            place-items: center;
            min-height: 380px;
            border-radius: 999px;
            background: radial-gradient(circle, #edf5ff 0%, #f8fbff 60%, transparent 72%);
        }

        .analysis-image img {
            width: min(94%, 420px);
            filter: drop-shadow(0 28px 36px rgba(15, 23, 42, 0.12));
        }

        .popular-grid {
            display: flex;
            flex-wrap: wrap;
            gap: 16px;
            margin-top: 22px;
        }

        .popular-chip {
            border: 1.5px solid #d6e4f5;
            border-radius: 16px;
            background: #fff;
            color: #075df0;
            min-height: 56px;
            padding: 0 24px;
            font: inherit;
            font-weight: 900;
            cursor: pointer;
        }

        .result-card {
            padding: clamp(26px, 4vw, 54px);
        }

        .result-card[hidden] {
            display: none;
        }

        .result-hero {
            border: 1px solid #d9e6f5;
            border-radius: 26px;
            display: grid;
            grid-template-columns: minmax(220px, 0.32fr) minmax(0, 1fr);
            gap: 26px;
            align-items: center;
            padding: 26px;
            background: linear-gradient(135deg, #fff, #f7fbff);
        }

        .result-product-art {
            min-height: 230px;
            border-radius: 24px;
            background: #f0f6ff;
            display: grid;
            place-items: center;
            font-size: 5rem;
        }

        .result-title {
            font-size: clamp(2.2rem, 4vw, 4rem);
            line-height: 1.05;
            font-weight: 900;
            letter-spacing: -0.05em;
            margin: 0 0 20px;
        }

        .success-pill {
            display: inline-flex;
            align-items: center;
            gap: 10px;
            border: 1px solid #a7e4bd;
            border-radius: 14px;
            background: #ecfdf3;
            color: #087a34;
            padding: 13px 18px;
            font-size: 1.15rem;
            font-weight: 900;
        }

        .result-grid {
            margin-top: 28px;
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            gap: 20px;
        }

        .result-metric {
            border: 1px solid #d9e6f5;
            border-radius: 22px;
            background: #fff;
            padding: 24px;
            min-height: 170px;
        }

        .result-metric__label {
            color: #07164a;
            font-weight: 900;
            font-size: 1.05rem;
        }

        .result-metric__value {
            margin-top: 20px;
            color: #07164a;
            font-size: clamp(1.5rem, 2vw, 2rem);
            font-weight: 900;
        }

        .result-metric__hint {
            margin-top: 12px;
            color: #526487;
            font-weight: 700;
        }

        .reference-note {
            margin-top: 28px;
            display: flex;
            gap: 18px;
            align-items: center;
            border: 1px solid #b7efd0;
            border-radius: 20px;
            background: linear-gradient(135deg, #ecfdf5, #f8fffb);
            color: #24466d;
            padding: 24px;
            font-weight: 700;
            font-size: 1.1rem;
        }

        .guide-card {
            padding: clamp(28px, 4vw, 56px);
        }

        .guide-steps {
            margin-top: 30px;
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 18px;
        }

        .guide-step {
            border: 1px solid #d9e6f5;
            border-radius: 22px;
            background: #fff;
            padding: 24px;
        }

        .guide-step__number {
            width: 42px;
            height: 42px;
            border-radius: 999px;
            background: #eaf2ff;
            color: #075df0;
            display: grid;
            place-items: center;
            font-weight: 900;
            margin-bottom: 16px;
        }

        .guide-step__title {
            color: #07164a;
            font-weight: 900;
            font-size: 1.18rem;
        }

        .guide-step__copy {
            margin-top: 8px;
            color: #526487;
            font-weight: 600;
            line-height: 1.5;
        }

        .onboarding-feedback {
            margin-top: 18px;
            color: #b45309;
            font-weight: 800;
        }

        @media (max-width: 1100px) {
            .hero-card,
            .analysis-card,
            .result-hero {
                grid-template-columns: 1fr;
            }

            .feature-strip,
            .result-grid,
            .guide-steps {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }

            .feature:nth-child(2) {
                border-right: 0;
            }

            .hero-visual {
                min-height: 420px;
            }
        }

        @media (max-width: 720px) {
            .onboarding-shell {
                width: min(100% - 24px, 1500px);
                margin-top: 14px;
            }

            .onboarding-topbar {
                align-items: flex-start;
                flex-direction: column;
            }

            .hero-card,
            .analysis-card,
            .result-card,
            .guide-card {
                padding: 24px;
            }

            .feature-strip,
            .result-grid,
            .guide-steps {
                grid-template-columns: 1fr;
            }

            .feature {
                border-right: 0;
                border-bottom: 1px solid #dce8f6;
            }

            .feature:last-child {
                border-bottom: 0;
            }

            .onboarding-btn,
            .popular-chip {
                width: 100%;
            }
        }
    </style>
</head>
<body class="onboarding-page">
<main class="onboarding-shell">
    <header class="onboarding-topbar">
        <a class="onboarding-brand" href="<%= ctx %>/dashboard.jsp" aria-label="Ir al inicio de ImportEase">
            <span class="brand-mark" aria-hidden="true">
                <svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="4" stroke-linejoin="round">
                    <path d="M32 4 54 16v32L32 60 10 48V16z"/>
                    <path d="M20 18v26M32 14v34M44 22v18" stroke-linecap="round"/>
                    <path d="M20 18 32 24l12-6M20 44l12 6 12-6"/>
                </svg>
            </span>
            <span style="font-size:1.45rem;">ImportEase</span>
        </a>

        <div class="onboarding-user" aria-label="Usuario conectado">
            <span><%= escapeHtml(usuarioNombre) %></span>
            <button type="button" class="onboarding-btn onboarding-btn--ghost" id="skipOnboardingTop">Omitir por ahora</button>
        </div>
    </header>

    <section class="onboarding-section" id="intro">
        <div class="hero-card">
            <div class="hero-copy">
                <span class="eyebrow"><span class="step-badge">1</span> Guia inicial</span>
                <h1 class="hero-title">Importar a Perú nunca fue tan <span>fácil</span></h1>
                <p class="hero-text">
                    Te guiamos paso a paso para que puedas importar cualquier producto de forma sencilla,
                    segura y con sustento normativo.
                </p>
                <div class="hero-actions">
                    <button type="button" class="onboarding-btn onboarding-btn--primary" id="startImportTop">Comenzar mi primera importación -></button>
                    <button type="button" class="onboarding-btn onboarding-btn--outline" id="learnHowBtn">Ver cómo funciona -></button>
                </div>
            </div>
            <div class="hero-visual" aria-hidden="true">
                <img src="css/hero_ship.png" alt="">
            </div>
        </div>

        <div class="feature-strip" aria-label="Beneficios de ImportEase">
            <div class="feature">
                <div class="feature-icon">1</div>
                <div>
                    <div class="feature-title">Guía paso a paso</div>
                    <div class="feature-copy">para principiantes</div>
                </div>
            </div>
            <div class="feature">
                <div class="feature-icon">2</div>
                <div>
                    <div class="feature-title">Información actualizada</div>
                    <div class="feature-copy">de entidades oficiales</div>
                </div>
            </div>
            <div class="feature">
                <div class="feature-icon">3</div>
                <div>
                    <div class="feature-title">Cálculos automáticos</div>
                    <div class="feature-copy">de tributos y costos</div>
                </div>
            </div>
            <div class="feature">
                <div class="feature-icon">4</div>
                <div>
                    <div class="feature-title">Expediente preliminar</div>
                    <div class="feature-copy">y checklist documental</div>
                </div>
            </div>
        </div>
    </section>

    <section class="onboarding-section" id="analizar">
        <div class="analysis-card">
            <div>
                <span class="eyebrow"><span class="step-badge">2</span> Analizar producto</span>
                <h2 class="section-title">¿Qué deseas importar?</h2>
                <p class="section-text">
                    Escribe el producto que deseas importar y lo analizaremos con el catálogo arancelario,
                    simulación tributaria y riesgo referencial de ImportEase.
                </p>

                <div class="product-search">
                    <input id="productInput" class="product-input" type="text" maxlength="120"
                           placeholder="Ejemplo: Audífonos Bluetooth, Laptop, Dron, Ropa, etc.">
                    <span class="search-glyph" aria-hidden="true">⌕</span>
                </div>

                <div class="section-actions">
                    <button type="button" class="onboarding-btn onboarding-btn--primary" id="analyzeProductBtn">Analizar mi producto</button>
                </div>

                <div class="onboarding-feedback" id="onboardingFeedback" role="status" aria-live="polite"></div>

                <h3 style="margin-top:34px;font-size:1.4rem;font-weight:900;color:#07164a;">Ejemplos populares:</h3>
                <div class="popular-grid">
                    <button class="popular-chip" type="button" data-product-example="Audífonos Bluetooth">Audífonos Bluetooth</button>
                    <button class="popular-chip" type="button" data-product-example="Laptop">Laptop</button>
                    <button class="popular-chip" type="button" data-product-example="Dron">Dron</button>
                    <button class="popular-chip" type="button" data-product-example="Perfume">Perfume</button>
                    <button class="popular-chip" type="button" data-product-example="Ropa">Ropa</button>
                    <button class="popular-chip" type="button" data-product-example="Cámara">Cámara</button>
                </div>
            </div>

            <div class="analysis-image" aria-hidden="true">
                <img src="css/buscador_hero_illustration.png" alt="">
            </div>
        </div>
    </section>

    <section class="onboarding-section result-card" id="quickResult" hidden>
        <span class="eyebrow"><span class="step-badge">3</span> Resultado rápido</span>
        <div class="result-hero">
            <div class="result-product-art" aria-hidden="true">□</div>
            <div>
                <h2 class="result-title" id="resultProduct">Producto analizado</h2>
                <span class="success-pill">✓ Puedo importarlo</span>
            </div>
        </div>

        <div class="result-grid">
            <article class="result-metric">
                <div class="result-metric__label">Partida sugerida</div>
                <div class="result-metric__value" id="resultHsCode">-</div>
                <div class="result-metric__hint">Confianza: <strong id="resultConfidence">-</strong></div>
            </article>
            <article class="result-metric">
                <div class="result-metric__label">Tributos estimados</div>
                <div class="result-metric__value">S/ <span id="resultTaxes">0.00</span></div>
                <div class="result-metric__hint">Cálculo referencial</div>
            </article>
            <article class="result-metric">
                <div class="result-metric__label">Nivel de riesgo</div>
                <div class="result-metric__value" id="resultRisk">Bajo</div>
                <div class="result-metric__hint" id="resultRestriction">Sin alerta directa</div>
            </article>
            <article class="result-metric">
                <div class="result-metric__label">Documentos</div>
                <div class="result-metric__value"><span id="resultDocsCount">0</span> necesarios</div>
                <div class="result-metric__hint" id="resultDocs">Checklist documental</div>
            </article>
        </div>

        <div class="reference-note">
            <div class="result-icon">i</div>
            <div>Este análisis es referencial. Los requisitos finales pueden variar según producto, proveedor y normativa vigente.</div>
        </div>

        <div class="section-actions" style="justify-content:center;">
            <button type="button" class="onboarding-btn onboarding-btn--primary" id="startGuideBtn">Iniciar guía paso a paso -></button>
        </div>
    </section>

    <section class="onboarding-section guide-card" id="como-funciona">
        <span class="eyebrow"><span class="step-badge">4</span> Cómo funciona</span>
        <h2 class="section-title" style="max-width:980px;">Tu primera importación paso a paso</h2>
        <p class="section-text" style="max-width:920px;">
            ImportEase convierte el proceso técnico en una ruta clara: producto, restricciones,
            documentos, costos, riesgo y expediente PDF.
        </p>

        <div class="guide-steps">
            <div class="guide-step">
                <div class="guide-step__number">1</div>
                <div class="guide-step__title">Producto</div>
                <div class="guide-step__copy">Cuéntanos qué quieres importar y guardamos tu avance.</div>
            </div>
            <div class="guide-step">
                <div class="guide-step__number">2</div>
                <div class="guide-step__title">Restricciones</div>
                <div class="guide-step__copy">Revisamos entidades como DIGEMID, DIGESA, SENASA, MTC y PRODUCE.</div>
            </div>
            <div class="guide-step">
                <div class="guide-step__number">3</div>
                <div class="guide-step__title">Documentos</div>
                <div class="guide-step__copy">Armamos un checklist con factura, packing list, certificados, permisos y BL/AWB.</div>
            </div>
            <div class="guide-step">
                <div class="guide-step__number">4</div>
                <div class="guide-step__title">Costos</div>
                <div class="guide-step__copy">Simulamos FOB, flete, seguro, Ad Valorem, IGV, IPM y total referencial.</div>
            </div>
            <div class="guide-step">
                <div class="guide-step__number">5</div>
                <div class="guide-step__title">Riesgo</div>
                <div class="guide-step__copy">Mostramos un indicador bajo, medio o alto con motivos comprensibles.</div>
            </div>
            <div class="guide-step">
                <div class="guide-step__number">6</div>
                <div class="guide-step__title">Expediente PDF</div>
                <div class="guide-step__copy">Generamos un expediente preliminar para que tengas claridad del caso.</div>
            </div>
        </div>

        <div class="section-actions">
            <button type="button" class="onboarding-btn onboarding-btn--primary" id="startImportBottom">Comenzar ahora -></button>
            <button type="button" class="onboarding-btn onboarding-btn--outline" id="skipOnboardingBottom">Ir al inicio</button>
        </div>
    </section>
</main>

<script nonce="<%= request.getAttribute("csp_nonce") %>">
    window.ImportEase = window.ImportEase || {};
    window.ImportEase.ctx = '<%= escapeJs(ctx) %>';
    window.ImportEase.csrfToken = '<%= escapeJs(csrfToken) %>';
    window.ImportEase.csrfHeader = '<%= escapeJs(csrfHeader) %>';
    window.csrfToken = window.ImportEase.csrfToken;
</script>
<script nonce="<%= request.getAttribute("csp_nonce") %>" src="js/onboarding.js" defer></script>
</body>
</html>
