const IMPORTEASE_KNOWLEDGE = {
    dam: {
        titulo: '¿Qué es la DAM?',
        subtitulo: 'Es la declaración formal que se usa cuando la importación ya está lista para presentarse.',
        queEs: 'Resume quién importa, qué producto entra, cuánto vale, qué código de producto usa y qué impuestos le corresponden.',
        paraQueSirve: 'Sirve para sustentar la declaración de la mercancía y permitir el control, cálculo tributario y levante aduanero.',
        quienLoEmite: 'La preparan el importador o su agente de aduanas y se presenta ante SUNAT Aduanas.',
        cuandoAparece: 'Aparece cuando la operación ya está lista para declararse. Antes de eso, el sistema puede mostrar una vista interna solo para orientarte.',
        queDebesRevisar: 'Revisa número de declaración, importador, código de producto, base de cálculo, impuestos estimados y estado de revisión.',
        errorComun: 'Confundir una vista referencial con una declaración oficial presentada. La vista interna solo te ayuda a entender la estructura.',
        relacionConTuCaso: 'Si todavía estás evaluando producto, permisos o documentos, tómalo como una referencia didáctica y no como un trámite concluido.',
        etapa: 'Antes de declarar',
        recuerda: 'Si hoy solo recuerdas una cosa: la declaración oficial aparece cuando la operación ya está lista, no desde la etapa de curiosidad.'
    },
    declaracion_aduanera: {
        titulo: 'Declaración aduanera',
        subtitulo: 'Es el acto formal de informar a aduanas que va a entrar una mercancía al país.',
        queEs: 'Incluye datos del importador, la mercancía, los documentos comerciales, el valor y los tributos.',
        paraQueSirve: 'Permite que la autoridad aduanera revise la operación y determine el tratamiento que le corresponde.',
        quienLoEmite: 'La presenta el importador o su representante.',
        cuandoAparece: 'Cuando ya existe mercancía, documentos y una decisión de importar en firme.',
        queDebesRevisar: 'Que la descripción, el valor y el código HS correspondan de verdad al producto.',
        errorComun: 'Pensar que es solo un PDF. En realidad es una declaración formal con efectos tributarios y de control.',
        relacionConTuCaso: 'Tu sistema te enseña esta lógica antes para que no llegues perdido a la etapa formal.',
        etapa: 'Antes de declarar',
        recuerda: 'Lo importante no es memorizar el formato: es entender que la declaración debe coincidir con tus documentos y con el producto real.'
    },
    factura_comercial: {
        titulo: 'Factura comercial',
        subtitulo: 'Es el documento base de la compra internacional.',
        queEs: 'Prueba que hubo una venta entre tu proveedor y tu empresa o tu persona importadora.',
        paraQueSirve: 'Sustenta el valor FOB, la descripción comercial y los datos del proveedor.',
        quienLoEmite: 'La emite el proveedor o exportador.',
        cuandoAparece: 'Debes pedirla antes del embarque y revisarla antes de pagar el saldo final.',
        queDebesRevisar: 'Nombre del comprador, descripción del producto, cantidades, precio unitario, total, moneda e incoterm.',
        errorComun: 'Aceptar una factura genérica que no coincide con el producto real o con el valor negociado.',
        relacionConTuCaso: 'Sin una buena factura comercial, tu valor declarado y tu expediente quedan débiles.',
        etapa: 'Antes de embarcar',
        recuerda: 'Si hoy solo recuerdas una cosa: la factura comercial debe describir exactamente lo que de verdad vas a importar.'
    },
    bill_of_lading: {
        titulo: 'BL / AWB',
        subtitulo: 'Es el documento de transporte internacional.',
        queEs: 'BL es Bill of Lading para carga marítima. AWB es Air Waybill para carga aérea.',
        paraQueSirve: 'Prueba que la carga fue embarcada y relaciona remitente, consignatario, bultos y ruta.',
        quienLoEmite: 'La naviera, aerolinea o su operador logístico.',
        cuandoAparece: 'Después del embarque, cuando la carga ya fue recibida por el transportista.',
        queDebesRevisar: 'Consignatario, puerto o aeropuerto, número de bultos, peso, descripción general y fechas.',
        errorComun: 'No revisar que el consignatario sea correcto o que el documento coincida con la factura comercial.',
        relacionConTuCaso: 'Este documento conecta tu compra con el movimiento físico de la mercancía.',
        etapa: 'Antes de declarar',
        recuerda: 'Sin documento de transporte, tu expediente no demuestra bien cómo entra la carga.'
    },
    certificado_origen: {
        titulo: 'Certificado de origen',
        subtitulo: 'Sirve para probar desde qué país califica el producto para beneficios de TLC.',
        queEs: 'Acredita el origen preferencial de la mercancía cuando quieres usar un tratado comercial.',
        paraQueSirve: 'Puede ayudarte a reducir o eliminar aranceles si el tratado aplica.',
        quienLoEmite: 'Lo emite la entidad habilitada en el país exportador, según el tratado.',
        cuandoAparece: 'Se pide cuando el proveedor exporta desde un país con TLC aplicable y quieres usar ese beneficio.',
        queDebesRevisar: 'País, productor/exportador, referencia de factura, mercancía y formato correcto del tratado.',
        errorComun: 'Creer que siempre es obligatorio. Solo hace falta si quieres sustentar beneficio arancelario o si tu caso lo exige.',
        relacionConTuCaso: 'Si tu compra depende de un arancel reducido, este documento puede cambiar bastante tu costo final.',
        etapa: 'Antes de declarar',
        recuerda: 'No pidas este documento por costumbre: pidelo cuando de verdad te ayude a sustentar origen preferencial.'
    },
    permiso_autorizacion: {
        titulo: 'Permiso o autorización',
        subtitulo: 'Es la validación previa que algunas entidades exigen antes de importar ciertos productos.',
        queEs: 'No todos los productos lo necesitan. Se usa para mercancías reguladas por salud, telecomunicaciones, agricultura, faúna, flora u otras materias.',
        paraQueSirve: 'Demuestra que tu producto puede entrar legalmente al país bajo reglas especiales.',
        quienLoEmite: 'La entidad competente, como MTC, DIGEMID, DIGESA, SENASA o SERFOR.',
        cuandoAparece: 'Antes de embarcar o antes de declarar, según el tipo de mercancía.',
        queDebesRevisar: 'Entidad correcta, nombre del trámite, requisitos, vigencia y datos del producto.',
        errorComun: 'Comprar o embarcar primero y revisar el permiso después.',
        relacionConTuCaso: 'Si tu producto es sensible, este punto puede definir si puedes importar o no.',
        etapa: 'Antes de comprar',
        recuerda: 'Lo clave es saber si tu producto cae en una entidad reguladora antes de comprometer dinero.'
    },
    importar: {
        titulo: '¿Qué es importar?',
        subtitulo: 'Importar es traer mercancías desde otro país para usarlas, venderlas o incorporarlas a una actividad económica.',
        queEs: 'Es el proceso de comprar o traer un producto desde el exterior para ingresarlo al Perú bajo reglas aduaneras y tributarias.',
        paraQueSirve: 'Te permite acceder a mercancías que no se producen localmente o conseguir mejores precios, variedad o tecnología.',
        quienLoEmite: 'No lo emite una entidad. Es una decisión comercial que luego pasa por control aduanero y regulatorio.',
        cuandoAparece: 'Desde el momento en que eliges un producto y decides analizar si realmente puedes traerlo al país.',
        queDebesRevisar: 'Producto, proveedor, restricciones, documentos, costos, tiempos y permisos antes de comprometer dinero.',
        errorComun: 'Creer que importar es solo comprar por internet. En realidad involucra logística, clasificación, tributos y control.',
        relacionConTuCaso: 'Si entiendes bien este paso, todo el flujo guiado de ImportEase te resultará mucho más claro.',
        etapa: 'Antes de comprar',
        recuerda: 'Importar no es solo traer algo del exterior: también significa hacerlo de forma legal, ordenada y con costos controlados.',
        actionLabel: 'Empezar guía',
        actionHref: 'evaluacion.jsp?step=1'
    },
    suce: {
        titulo: 'SUCE',
        subtitulo: 'Es el número de trámite o correlativo de una gestión regulatoria en la ventanilla correspondiente.',
        queEs: 'Te ayuda a identificar y seguir un expediente regulatorio en curso.',
        paraQueSirve: 'Sirve para vincular tu trámite con la operación y mantener trazabilidad documental.',
        quienLoEmite: 'Lo genera la plataforma o flujo regulatorio que procesa tu solicitud.',
        cuandoAparece: 'Cuando ya registraste o iniciaste un expediente de permiso.',
        queDebesRevisar: 'Que el número corresponda a la operación correcta y que la entidad sea la esperada.',
        errorComun: 'Guardar un número sin relacionarlo con el producto, la operación y la entidad.',
        relacionConTuCaso: 'En el sistema lo usarás para saber si tu expediente regulatorio ya avanzó o sigue pendiente.',
        etapa: 'Antes de declarar',
        recuerda: 'El número SUCE no reemplaza el permiso: solo te ayuda a rastrear el trámite.'
    },
    vuce: {
        titulo: '¿Qué es la VUCE?',
        subtitulo: 'Es la ventanilla digital donde varias entidades gestionan permisos, vistos buenos y trámites vinculados al comercio exterior.',
        queEs: 'Es la plataforma que centraliza solicitudes y autorizaciones que pueden ser necesarias antes de importar ciertos productos.',
        paraQueSirve: 'Te ayuda a pedir, revisar y seguir permisos sin ir entidad por entidad de manera manual.',
        quienLoEmite: 'La administra el Estado peruano y cada entidad competente resuelve el trámite que le corresponde.',
        cuandoAparece: 'Cuando tu producto necesita autorizaciones previas, registros, certificaciones o vistos buenos.',
        queDebesRevisar: 'La entidad correcta, el formulario adecuado, los anexos, la vigencia y el estado del trámite.',
        errorComun: 'Pensar que la VUCE reemplaza el permiso. En realidad es la ventanilla para gestionarlo y hacerle seguimiento.',
        relacionConTuCaso: 'Si tu producto está restringido, ImportEase te ayuda a identificar si la VUCE entra en el camino.',
        etapa: 'Antes de comprar',
        recuerda: 'VUCE no es el permiso: es la puerta digital para gestionarlo.'
    },
    igv: {
        titulo: '¿Qué es el IGV?',
        subtitulo: 'Es el impuesto que normalmente se suma a la importación cuando la mercancía ingresa al Perú.',
        queEs: 'Es el Impuesto General a las Ventas aplicado a la importación, junto con el IPM cuando corresponde.',
        paraQueSirve: 'Permite completar el cálculo de tributos que deberás pagar para nacionalizar la mercancía.',
        quienLoEmite: 'Lo determina SUNAT al liquidar la operación y revisar la base imponible.',
        cuandoAparece: 'En la etapa de costeo y al momento de presentar o regularizar la declaración aduanera.',
        queDebesRevisar: 'La base imponible, la tasa aplicada y que el cálculo se haga sobre el valor correcto.',
        errorComun: 'Pensar que el IGV solo existe en ventas locales. También forma parte del costo de importar.',
        relacionConTuCaso: 'Es una de las partidas más importantes para estimar el costo final de tu producto.',
        etapa: 'Antes de declarar',
        recuerda: 'Si la base de cálculo cambia, el IGV también cambia.'
    },
    ad_valorem: {
        titulo: '¿Qué es el Ad Valorem?',
        subtitulo: 'Es el arancel que se paga por ingresar mercancías al país según su partida arancelaria.',
        queEs: 'Es el derecho arancelario que SUNAT aplica según la clasificación del producto y su tratamiento vigente.',
        paraQueSirve: 'Forma parte del costo tributario y te ayuda a calcular cuánto pagarás por importar.',
        quienLoEmite: 'Lo liquida la aduana de acuerdo con la partida y la normativa aplicable.',
        cuandoAparece: 'Al estimar costos antes de importar y al liquidar la declaración aduanera.',
        queDebesRevisar: 'La partida arancelaria, la tasa aplicable y si existen beneficios por origen o tratados.',
        errorComun: 'Suponer que todos los productos pagan lo mismo. La tasa depende del producto y de su origen.',
        relacionConTuCaso: 'Una clasificación correcta puede cambiar mucho el costo total de tu importación.',
        etapa: 'Antes de declarar',
        recuerda: 'Clasificar bien el producto puede cambiar tu costo final de forma importante.'
    },
    codigo_hs: {
        titulo: '¿Qué es una partida arancelaria?',
        subtitulo: 'Es la forma en que aduanas clasifica tu producto.',
        queEs: 'Es el código oficial que aduanas usa para reconocer tu producto.',
        paraQueSirve: 'Ayuda a definir impuestos, permisos y tratamiento aduanero.',
        quienLoEmite: 'No lo emite el proveedor. Se determina según la clasificación aduanera del producto.',
        cuandoAparece: 'Desde la etapa temprana de análisis, antes de calcular costos o permisos.',
        queDebesRevisar: 'Uso real, material, función, conectividad y diferencias entre modelos.',
        errorComun: 'Elegir un código solo por parecido de nombre y no por la función real del producto.',
        relacionConTuCaso: 'Si el código cambia, también pueden cambiar permisos, impuestos y documentos.',
        etapa: 'Antes de comprar',
        recuerda: 'Clasificar bien al inicio evita errores en casi todo lo demás.'
    },
    valor_fob: {
        titulo: '¿Qué es FOB?',
        subtitulo: 'Es el valor del producto antes de sumar envío y seguro internacional.',
        queEs: 'Representa el costo de la mercancía en origen, sin sumar flete ni seguro internacional.',
        paraQueSirve: 'Es una base clave para costear la importación y revisar la factura comercial.',
        quienLoEmite: 'Lo acuerdan comprador y proveedor en la negociación comercial.',
        cuandoAparece: 'Desde la cotización inicial y luego en la factura comercial.',
        queDebesRevisar: 'Que el FOB coincida con la oferta, la factura y el incoterm elegido.',
        errorComun: 'Confundir FOB con CIF o con el costo total puesto en Perú.',
        relacionConTuCaso: 'Te ayuda a separar el valor de la mercancía del costo logístico.',
        etapa: 'Antes de comprar',
        recuerda: 'FOB es producto en origen; aún no es el costo total de importar.'
    },
    valor_cif: {
        titulo: '¿Qué es CIF?',
        subtitulo: 'Es el valor que suma producto, envío y seguro internacional.',
        queEs: 'Es una base de cálculo usada para estimar los impuestos de ingreso.',
        paraQueSirve: 'Permite calcular de forma más completa el costo de importar.',
        quienLoEmite: 'Se construye con la información del proveedor y la logística.',
        cuandoAparece: 'En la etapa de costeo y validación tributaria.',
        queDebesRevisar: 'Precio del producto, envío, seguro y tipo de cambio usados en la simulación.',
        errorComun: 'Pensar que CIF ya incluye todos los costos locales o toda la rentabilidad.',
        relacionConTuCaso: 'Tu sistema usa CIF para darte un escenario más cercano al costo real de importación.',
        etapa: 'Antes de declarar',
        recuerda: 'Esta base no es ganancia ni precio de venta: sirve para entender mejor tus impuestos.'
    }
};

function getVisualDocumentMockup(key) {
    if (key === 'factura_comercial') {
        return `
            <div style="background:#f8fafc; border:1.5px dashed #cbd5e1; border-radius:12px; padding:16px; font-family:'Courier New', monospace; font-size:10px; color:#334155; box-shadow:inset 0 2px 4px rgba(0,0,0,0.02);">
                <div style="display:flex; justify-content:space-between; border-bottom:1px solid #e2e8f0; padding-bottom:8px; margin-bottom:8px;">
                    <div>
                        <strong style="color:#1e293b; font-size:11px;">COMMERCIAL INVOICE</strong><br>
                        <span>No: INV-2026-089</span>
                    </div>
                    <div style="text-align:right;">
                        <strong>Date:</strong> 12 Jun 2026
                    </div>
                </div>
                <div style="display:grid; grid-template-columns:1fr 1fr; gap:8px; margin-bottom:8px; border-bottom:1px solid #e2e8f0; padding-bottom:8px;">
                    <div>
                        <strong style="color:#5b50f0; text-transform:uppercase; font-size:9px; font-family:sans-serif; display:block; margin-bottom:2px;">Seller (Proveedor/Exportador)</strong>
                        <span style="font-weight:bold; color:#1e293b;">SHENZHEN TECH CO., LTD</span><br>
                        <span>Futian District, Shenzhen, China</span>
                    </div>
                    <div>
                        <strong style="color:#5b50f0; text-transform:uppercase; font-size:9px; font-family:sans-serif; display:block; margin-bottom:2px;">Buyer (Tú / Importador)</strong>
                        <span style="font-weight:bold; color:#1e293b; border-bottom:2px double #ef4444; padding-bottom:1px;">IMPORTACIONES PERÚ S.A.C.</span><br>
                        <span>RUC: 20123456789 (Verificar exacto)</span>
                    </div>
                </div>
                <div style="margin-bottom:8px;">
                    <table style="width:100%; border-collapse:collapse; text-align:left;">
                        <thead>
                            <tr style="border-bottom:1px solid #e2e8f0; font-family:sans-serif; font-size:9px; color:#64748b;">
                                <th style="padding:4px 0;">Item Description</th>
                                <th style="text-align:right; padding:4px 0;">Qty</th>
                                <th style="text-align:right; padding:4px 0;">Unit ($)</th>
                                <th style="text-align:right; padding:4px 0;">Total ($)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td style="padding:4px 0; font-weight:bold; color:#1e293b;">Smart Watch Mod. T800</td>
                                <td style="text-align:right; padding:4px 0;">500</td>
                                <td style="text-align:right; padding:4px 0;">10.00</td>
                                <td style="text-align:right; padding:4px 0; font-weight:bold; color:#1e293b;">5,000.00</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
                <div style="border-top:1px solid #e2e8f0; padding-top:8px; display:flex; flex-direction:column; align-items:flex-end; gap:2px;">
                    <div><strong>TOTAL FOB VALUE:</strong> <span style="font-weight:bold; color:#1e293b; background:#fef08a; padding:1px 4px; border-radius:4px;">$ 5,000.00 USD</span></div>
                    <div style="font-size:9px; font-family:sans-serif; color:#4f46e5; font-weight:bold; margin-top:2px;">
                        Terms of Delivery: <span style="background:#e0d9ff; padding:1px 4px; border-radius:4px;">FOB SHENZHEN PORT</span>
                    </div>
                </div>
            </div>
            <div style="margin-top:8px; padding:10px; background:#eff6ff; border:1px solid #bfdbfe; border-radius:8px; font-size:10.5px; color:#1e40af; font-weight:600; line-height:1.4;">
                <span style="font-size:12px;">🔍</span> <strong>Campos Críticos a revisar:</strong>
                <ul style="margin:4px 0 0 16px; padding:0; list-style-type:disc;">
                    <li>El <strong>nombre y RUC</strong> deben coincidir exactamente con tu empresa en SUNAT.</li>
                    <li>El <strong>Incoterm</strong> debe declararse explícitamente (ej: FOB Shenzhen).</li>
                    <li>Cada producto debe detallar su <strong>precio unitario</strong> y total real.</li>
                </ul>
            </div>
        `;
    }
    if (key === 'bill_of_lading') {
        return `
            <div style="background:#f8fafc; border:1.5px dashed #cbd5e1; border-radius:12px; padding:16px; font-family:'Courier New', monospace; font-size:9.5px; color:#334155; box-shadow:inset 0 2px 4px rgba(0,0,0,0.02);">
                <div style="display:flex; justify-content:space-between; border-bottom:1px solid #e2e8f0; padding-bottom:8px; margin-bottom:8px;">
                    <div>
                        <strong style="color:#1e293b; font-size:11px;">BILL OF LADING (B/L)</strong><br>
                        <span>B/L No: COSU623456789</span>
                    </div>
                    <div style="text-align:right;">
                        <span style="background:#e2e8f0; color:#475569; font-weight:bold; padding:1px 4px; border-radius:4px; font-family:sans-serif; font-size:8px;">ORIGINAL</span>
                    </div>
                </div>
                <div style="display:grid; grid-template-columns:1fr; gap:6px; margin-bottom:8px; border-bottom:1px solid #e2e8f0; padding-bottom:8px;">
                    <div style="border-bottom:1px dashed #e2e8f0; padding-bottom:4px;">
                        <strong style="color:#5b50f0; text-transform:uppercase; font-size:8px; font-family:sans-serif; display:block;">Shipper (Remitente / Proveedor)</strong>
                        <span style="font-weight:bold; color:#1e293b;">SHENZHEN TECH CO., LTD</span>
                    </div>
                    <div style="border-bottom:1px dashed #e2e8f0; padding-bottom:4px;">
                        <strong style="color:#5b50f0; text-transform:uppercase; font-size:8px; font-family:sans-serif; display:block;">Consignee (Consignatario - ¡TÚ!)</strong>
                        <span style="font-weight:bold; color:#ef4444;">IMPORTACIONES PERÚ S.A.C.</span><br>
                        <span>Av. Larco 123, Miraflores, Lima - RUC: 20123456789</span>
                    </div>
                    <div>
                        <strong style="color:#5b50f0; text-transform:uppercase; font-size:8px; font-family:sans-serif; display:block;">Notify Party (A quién notificar)</strong>
                        <span>SAME AS CONSIGNEE (o tu Agente de Aduanas)</span>
                    </div>
                </div>
                <div style="display:grid; grid-template-columns:1fr 1fr; gap:6px; margin-bottom:8px; border-bottom:1px solid #e2e8f0; padding-bottom:8px;">
                    <div>
                        <strong>Port of Loading:</strong> SHENZHEN, CHINA<br>
                        <strong>Port of Discharge:</strong> CALLAO, PERÚ
                    </div>
                    <div>
                        <strong>Vessel/Voyage:</strong> COSCO SHIPPING / V-024W<br>
                        <strong>Place of Delivery:</strong> CALLAO PORT
                    </div>
                </div>
                <div style="display:grid; grid-template-columns:2fr 1fr 1fr; gap:6px;">
                    <div>
                        <strong>Description of Packages & Goods:</strong><br>
                        <span style="font-weight:bold; color:#1e293b;">500 PCS SMART WATCHES T800</span><br>
                        <span>S.T.C: 10 CARTONS ON 1 PALLET</span>
                    </div>
                    <div style="text-align:right;">
                        <strong>Gross Weight:</strong><br>
                        <span>180.00 KGS</span>
                    </div>
                    <div style="text-align:right;">
                        <strong>Measurement:</strong><br>
                        <span>1.25 CBM</span>
                    </div>
                </div>
            </div>
            <div style="margin-top:8px; padding:10px; background:#eff6ff; border:1px solid #bfdbfe; border-radius:8px; font-size:10.5px; color:#1e40af; font-weight:600; line-height:1.4;">
                <span style="font-size:12px;">🔍</span> <strong>Campos Críticos a revisar:</strong>
                <ul style="margin:4px 0 0 16px; padding:0; list-style-type:disc;">
                    <li>El <strong>Consignee</strong> debe figurar a tu nombre exacto y RUC. Es el dueño legal de la carga.</li>
                    <li>El <strong>Peso Bruto (Gross Weight)</strong> y los <strong>Bultos</strong> deben cuadrar exactamente con lo que declare el almacén de aduanas.</li>
                    <li>Debe indicar si el flete es <strong>Prepaid</strong> (Pagado en origen, ej. Incoterms CFR/CIF) o <strong>Collect</strong> (Por pagar en destino, ej. FOB).</li>
                </ul>
            </div>
        `;
    }
    if (key === 'certificado_origen') {
        return `
            <div style="background:#f8fafc; border:1.5px dashed #cbd5e1; border-radius:12px; padding:16px; font-family:'Courier New', monospace; font-size:9.5px; color:#334155; box-shadow:inset 0 2px 4px rgba(0,0,0,0.02);">
                <div style="text-align:center; border-bottom:1px solid #e2e8f0; padding-bottom:8px; margin-bottom:8px;">
                    <strong style="color:#1e293b; font-size:11px; text-transform:uppercase;">CERTIFICATE OF ORIGIN</strong><br>
                    <span style="font-size:8.5px; font-family:sans-serif; color:#475569;">Free Trade Agreement between Peru and China</span>
                </div>
                <div style="display:grid; grid-template-columns:1fr 1fr; gap:8px; margin-bottom:8px; border-bottom:1px solid #e2e8f0; padding-bottom:8px;">
                    <div>
                        <strong style="color:#5b50f0; text-transform:uppercase; font-size:8px; font-family:sans-serif; display:block;">1. Exporter</strong>
                        <span>SHENZHEN TECH CO., LTD<br>Shenzhen, China</span>
                    </div>
                    <div>
                        <strong style="color:#5b50f0; text-transform:uppercase; font-size:8px; font-family:sans-serif; display:block;">2. Consignee (Importador)</strong>
                        <span>IMPORTACIONES PERÚ S.A.C.<br>Lima, Perú</span>
                    </div>
                </div>
                <div style="margin-bottom:8px; border-bottom:1px solid #e2e8f0; padding-bottom:8px;">
                    <table style="width:100%; border-collapse:collapse; text-align:left;">
                        <thead>
                            <tr style="border-bottom:1px solid #e2e8f0; font-family:sans-serif; font-size:8.5px; color:#64748b;">
                                <th style="padding:4px 0;">HS Code</th>
                                <th style="padding:4px 0;">Description</th>
                                <th style="padding:4px 0; text-align:center;">Criterion</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td style="padding:4px 0; font-weight:bold; color:#1e293b;">8517.62.20.00</td>
                                <td style="padding:4px 0;">Smart Watch Mod. T800</td>
                                <td style="padding:4px 0; text-align:center; font-weight:bold; color:#10b981; background:#ecfdf5; border-radius:4px;">"WP" (Totalmente Producido)</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
                <div style="display:grid; grid-template-columns:1fr 1fr; gap:8px; font-size:8.5px; font-family:sans-serif;">
                    <div>
                        <strong>8. Commercial Invoice:</strong><br>
                        <span>No. INV-2026-089 / Value: $5,000.00</span>
                    </div>
                    <div style="border-left:1px solid #e2e8f0; padding-left:8px;">
                        <strong>9. Authority Certification:</strong><br>
                        <span style="color:#10b981; font-weight:bold;">✓ CCIC / SUNAT APPROVED SEAL</span>
                    </div>
                </div>
            </div>
            <div style="margin-top:8px; padding:10px; background:#eff6ff; border:1px solid #bfdbfe; border-radius:8px; font-size:10.5px; color:#1e40af; font-weight:600; line-height:1.4;">
                <span style="font-size:12px;">🔍</span> <strong>Campos Críticos a revisar:</strong>
                <ul style="margin:4px 0 0 16px; padding:0; list-style-type:disc;">
                    <li>El <strong>Código HS (Partida)</strong> declarado en el certificado debe coincidir exactamente con los primeros 6 dígitos de la Partida Arancelaria nacional peruana.</li>
                    <li>Debe hacer referencia al número exacto de la <strong>Factura comercial</strong> de tu proveedor.</li>
                    <li>Debe contar con la <strong>firma y sello oficial</strong> de la entidad certificadora en origen.</li>
                </ul>
            </div>
        `;
    }
    if (key === 'dam') {
        return `
            <div style="background:#f8fafc; border:1.5px dashed #cbd5e1; border-radius:12px; padding:16px; font-family:'Courier New', monospace; font-size:9px; color:#334155; box-shadow:inset 0 2px 4px rgba(0,0,0,0.02);">
                <div style="display:flex; justify-content:space-between; border-bottom:1px solid #e2e8f0; padding-bottom:8px; margin-bottom:8px;">
                    <div>
                        <strong style="color:#1e293b; font-size:10.5px;">DECLARACIÓN ADUANERA DE MERCANCÍAS (DAM)</strong><br>
                        <span>Aduana: Callao (118) / Régimen: Importación para el Consumo (10)</span>
                    </div>
                    <div style="text-align:right;">
                        <strong>Code:</strong> 118-2026-10-123456
                    </div>
                </div>
                <div style="display:grid; grid-template-columns:2fr 1fr; gap:8px; margin-bottom:8px; border-bottom:1px solid #e2e8f0; padding-bottom:8px;">
                    <div>
                        <strong style="color:#5b50f0; text-transform:uppercase; font-size:8px; font-family:sans-serif; display:block;">Importador</strong>
                        <span style="font-weight:bold; color:#1e293b;">IMPORTACIONES PERÚ S.A.C.</span><br>
                        <span>RUC: 20123456789</span>
                    </div>
                    <div>
                        <strong style="color:#5b50f0; text-transform:uppercase; font-size:8px; font-family:sans-serif; display:block;">Despachador</strong>
                        <span>AGENCIA DE ADUANAS S.A.</span>
                    </div>
                </div>
                <div style="display:grid; grid-template-columns:1fr 1fr 1fr; gap:6px; margin-bottom:8px; border-bottom:1px solid #e2e8f0; padding-bottom:8px;">
                    <div>
                        <strong>Valor FOB USD:</strong><br>
                        <span style="font-weight:bold; color:#1e293b;">$ 5,000.00</span>
                    </div>
                    <div>
                        <strong>Valor Flete USD:</strong><br>
                        <span>$ 350.00</span>
                    </div>
                    <div>
                        <strong>Valor CIF USD:</strong><br>
                        <span style="font-weight:bold; color:#1e293b;">$ 5,385.50</span>
                    </div>
                </div>
                <div>
                    <strong style="color:#5b50f0; text-transform:uppercase; font-size:8px; font-family:sans-serif; display:block; margin-bottom:2px;">Liquidación de Tributos</strong>
                    <div style="display:grid; grid-template-columns:2fr 1fr; gap:4px; font-size:8.5px;">
                        <span>Ad-Valorem (4%):</span><span style="text-align:right; font-weight:bold;">S/ 801.40</span>
                        <span>IGV + IPM (18% total):</span><span style="text-align:right; font-weight:bold;">S/ 3,750.60</span>
                        <span>Percepción SUNAT (3.5%):</span><span style="text-align:right; font-weight:bold;">S/ 862.30</span>
                        <span style="font-weight:bold; border-top:1px solid #cbd5e1; padding-top:2px;">TOTAL LIQUIDADO:</span>
                        <span style="text-align:right; font-weight:bold; border-top:1px solid #cbd5e1; padding-top:2px; color:#10b981; background:#ecfdf5; padding-left:4px; border-radius:3px;">S/ 5,414.30 PEN</span>
                    </div>
                </div>
            </div>
            <div style="margin-top:8px; padding:10px; background:#eff6ff; border:1px solid #bfdbfe; border-radius:8px; font-size:10.5px; color:#1e40af; font-weight:600; line-height:1.4;">
                <span style="font-size:12px;">🔍</span> <strong>Campos Críticos a revisar:</strong>
                <ul style="margin:4px 0 0 16px; padding:0; list-style-type:disc;">
                    <li>El canal asignado por SUNAT: <strong>Verde</strong> (levante automático), <strong>Naranja</strong> (revisión de documentos) o <strong>Rojo</strong> (inspección física).</li>
                    <li>Que las cantidades y pesos coincidan exactamente con la Declaración del Almacén.</li>
                </ul>
            </div>
        `;
    }
    if (key === 'codigo_hs') {
        return `
            <div style="background:#f8fafc; border:1.5px solid #e2e8f0; border-radius:12px; padding:16px; font-family:sans-serif; text-align:center; box-shadow:inset 0 2px 4px rgba(0,0,0,0.02);">
                <strong style="color:#1e293b; font-size:11px; display:block; margin-bottom:8px; text-transform:uppercase;">Estructura de la Partida Arancelaria</strong>
                <div style="display:flex; justify-content:center; align-items:center; gap:2px; font-family:'Courier New', monospace; font-size:16px; font-weight:bold; margin-bottom:12px;">
                    <span style="background:#fee2e2; color:#ef4444; padding:4px 6px; border-radius:4px;" title="Capítulo (Categoría general)">85</span>
                    <span style="background:#fef3c7; color:#d97706; padding:4px 6px; border-radius:4px;" title="Partida (Subcategoría)">17</span>
                    <span style="background:#dbeafe; color:#2563eb; padding:4px 6px; border-radius:4px;" title="Subpartida del Sistema Armonizado">.62</span>
                    <span style="background:#e0f2fe; color:#0284c7; padding:4px 6px; border-radius:4px;" title="Subpartida NANDINA (Comunidad Andina)">.20</span>
                    <span style="background:#dcfce7; color:#16a34a; padding:4px 6px; border-radius:4px;" title="Subpartida Nacional (Perú)">.00</span>
                </div>
                <div style="display:grid; grid-template-columns:1fr; gap:6px; text-align:left; font-size:9.5px; color:#475569; border-top:1px solid #e2e8f0; padding-top:10px;">
                    <div><span style="display:inline-block; width:12px; height:12px; background:#fee2e2; border-radius:3px; vertical-align:middle; margin-right:4px;"></span> <strong>Capítulo 85:</strong> Máquinas, aparatos y material eléctrico; grabadores...</div>
                    <div><span style="display:inline-block; width:12px; height:12px; background:#fef3c7; border-radius:3px; vertical-align:middle; margin-right:4px;"></span> <strong>Partida 17:</strong> Teléfonos, incluidos los teléfonos móviles...</div>
                    <div><span style="display:inline-block; width:12px; height:12px; background:#dbeafe; border-radius:3px; vertical-align:middle; margin-right:4px;"></span> <strong>Subpartida 8517.62:</strong> Aparatos para la recepción, conversión y transmisión...</div>
                    <div><span style="display:inline-block; width:12px; height:12px; background:#dcfce7; border-radius:3px; vertical-align:middle; margin-right:4px;"></span> <strong>Subpartida Nacional:</strong> Smartwatches y equipos de comunicación específicos.</div>
                </div>
            </div>
            <div style="margin-top:8px; padding:10px; background:#eff6ff; border:1px solid #bfdbfe; border-radius:8px; font-size:10.5px; color:#1e40af; font-weight:600; line-height:1.4;">
                <span style="font-size:12px;">💡</span> <strong>Importante:</strong>
                <p style="margin:4px 0 0 0; font-weight:500;">
                    Aduanas clasifica el producto con este código de 10 dígitos. Un solo dígito de diferencia puede cambiar los aranceles del 0% al 6% o exigir permisos sanitarios o de telecomunicaciones.
                </p>
            </div>
        `;
    }
    if (key === 'permiso_autorizacion' || key === 'suce') {
        return `
            <div style="background:#f8fafc; border:1.5px dashed #cbd5e1; border-radius:12px; padding:16px; font-family:'Courier New', monospace; font-size:9.5px; color:#334155; box-shadow:inset 0 2px 4px rgba(0,0,0,0.02);">
                <div style="text-align:center; border-bottom:1px solid #e2e8f0; padding-bottom:8px; margin-bottom:8px;">
                    <strong style="color:#1e293b; font-size:10.5px; text-transform:uppercase;">VUCE - EXPEDIENTE REQUISITO</strong><br>
                    <span style="font-size:8.5px; font-family:sans-serif; color:#475569;">Trámite de Mercancía Restringida</span>
                </div>
                <div style="display:grid; grid-template-columns:1fr; gap:6px; font-size:9px;">
                    <div><strong>Nro. Solicitud (SUCE):</strong> <span style="font-weight:bold; color:#1e293b;">2026-089-012345</span></div>
                    <div><strong>Entidad Destino:</strong> <span style="font-weight:bold; color:#2563eb;">MTC / DIGEMID / SENASA</span></div>
                    <div><strong>Estado del Trámite:</strong> <span style="font-weight:bold; color:#d97706; background:#fffbeb; padding:1px 4px; border-radius:4px;">APROBADO / AUTORIZADO</span></div>
                </div>
            </div>
        `;
    }
    return '';
}

function ensureKnowledgePanel() {
    if (document.getElementById('knowledgeDrawer')) return;
    const wrapper = document.createElement('div');
    wrapper.innerHTML = `
        <div id="knowledgeOverlay" class="knowledge-overlay hidden"></div>
        <aside id="knowledgeDrawer" class="knowledge-drawer hidden" role="dialog" aria-modal="true" aria-labelledby="knowledgeTitle" aria-describedby="knowledgeSubtitle" aria-hidden="true">
            <div class="knowledge-drawer__header">
                <div>
                    <p id="knowledgeStage" class="knowledge-stage">Antes de comprar</p>
                    <h3 id="knowledgeTitle" class="knowledge-title">Guía de importación</h3>
                    <p id="knowledgeSubtitle" class="knowledge-subtitle">Explicacion simple para avanzar con criterio.</p>
                </div>
                <button type="button" class="knowledge-close" aria-label="Cerrar ayuda">×</button>
            </div>
            <div class="knowledge-remember">
                <span class="knowledge-remember__label">Si hoy solo recuerdas una cosa</span>
                <p id="knowledgeRemember" class="knowledge-remember__text"></p>
            </div>
            <div class="knowledge-drawer__body">
                <section class="knowledge-section"><h4>Que es</h4><p id="knowledgeWhat"></p></section>
                <section class="knowledge-section"><h4>Para que sirve</h4><p id="knowledgeWhy"></p></section>
                <section class="knowledge-grid">
                    <section class="knowledge-section"><h4>Quien lo emite</h4><p id="knowledgeIssuer"></p></section>
                    <section class="knowledge-section"><h4>Cuando aparece</h4><p id="knowledgeWhen"></p></section>
                </section>
                <section class="knowledge-section"><h4>Que debes revisar</h4><p id="knowledgeCheck"></p></section>
                <section class="knowledge-grid">
                    <section class="knowledge-section knowledge-warning"><h4>Error comun</h4><p id="knowledgeError"></p></section>
                    <section class="knowledge-section knowledge-impact"><h4>Cómo afecta tu importación</h4><p id="knowledgeImpact"></p></section>
                </section>
                <section id="knowledgeVisualSection" class="knowledge-section hidden mt-4">
                    <h4>Estructura del Documento (Campos Clave)</h4>
                    <div id="knowledgeVisualContainer" class="mt-2"></div>
                </section>
            </div>
            <div class="knowledge-drawer__footer">
                <button id="knowledgeSecondaryAction" type="button" class="knowledge-btn knowledge-btn--secondary hidden"></button>
                <button type="button" class="knowledge-btn knowledge-btn--primary">Entendido</button>
            </div>
        </aside>
    `;
    document.body.appendChild(wrapper);
    document.getElementById('knowledgeOverlay').addEventListener('click', closeKnowledgePanel);
    const drawer = document.getElementById('knowledgeDrawer');
    drawer.querySelector('.knowledge-close').addEventListener('click', closeKnowledgePanel);
    drawer.querySelector('.knowledge-btn--primary').addEventListener('click', closeKnowledgePanel);
}

function fillKnowledgePanel(item, overrides = {}, key = '') {
    const merged = Object.assign({}, item, overrides);
    document.getElementById('knowledgeStage').textContent = merged.etapa || 'Ruta guiada';
    document.getElementById('knowledgeTitle').textContent = merged.titulo || 'Guía de importación';
    document.getElementById('knowledgeSubtitle').textContent = merged.subtitulo || '';
    document.getElementById('knowledgeRemember').textContent = merged.recuerda || '';
    document.getElementById('knowledgeWhat').textContent = merged.queEs || '';
    document.getElementById('knowledgeWhy').textContent = merged.paraQueSirve || '';
    document.getElementById('knowledgeIssuer').textContent = merged.quienLoEmite || '';
    document.getElementById('knowledgeWhen').textContent = merged.cuandoAparece || '';
    document.getElementById('knowledgeCheck').textContent = merged.queDebesRevisar || '';
    document.getElementById('knowledgeError').textContent = merged.errorComun || '';
    document.getElementById('knowledgeImpact').textContent = merged.relacionConTuCaso || '';

    // Render physical document visual mockup if applicable
    const visualSection = document.getElementById('knowledgeVisualSection');
    const visualContainer = document.getElementById('knowledgeVisualContainer');
    if (visualSection && visualContainer) {
        const mockupHtml = getVisualDocumentMockup(key);
        if (mockupHtml) {
            visualContainer.innerHTML = mockupHtml;
            visualSection.classList.remove('hidden');
        } else {
            visualContainer.innerHTML = '';
            visualSection.classList.add('hidden');
        }
    }

    const secondary = document.getElementById('knowledgeSecondaryAction');
    secondary.classList.add('hidden');
    secondary.onclick = null;
    secondary.removeAttribute('href');

    if (merged.actionLabel && (merged.actionHref || merged.actionCallback)) {
        secondary.textContent = merged.actionLabel;
        secondary.classList.remove('hidden');
        if (merged.actionCallback) {
            secondary.onclick = merged.actionCallback;
        } else if (merged.actionHref) {
            secondary.onclick = () => {
                window.location.href = merged.actionHref;
            };
        }
    }
}

function openKnowledgePanel(key, overrides = {}) {
    const item = IMPORTEASE_KNOWLEDGE[key];
    if (!item) return;
    ensureKnowledgePanel();
    fillKnowledgePanel(item, overrides, key);
    document.body.classList.add('knowledge-modal-open');
    document.getElementById('knowledgeOverlay').classList.remove('hidden');
    const drawer = document.getElementById('knowledgeDrawer');
    drawer.classList.remove('hidden');
    drawer.setAttribute('aria-hidden', 'false');
    requestAnimationFrame(() => drawer.classList.add('is-open'));
}

function closeKnowledgePanel() {
    const overlay = document.getElementById('knowledgeOverlay');
    const drawer = document.getElementById('knowledgeDrawer');
    if (!overlay || !drawer) return;
    overlay.classList.add('hidden');
    drawer.classList.remove('is-open');
    document.body.classList.remove('knowledge-modal-open');
    window.setTimeout(() => {
        drawer.classList.add('hidden');
        drawer.setAttribute('aria-hidden', 'true');
    }, 180);
}

function readKnowledgeOverrides(trigger) {
    if (!trigger || !trigger.dataset) return {};
    const overrides = {};
    const mappings = {
        knowledgeEtapa: 'etapa',
        knowledgeSubtitulo: 'subtitulo',
        knowledgeRelacion: 'relacionConTuCaso',
        knowledgeTitulo: 'titulo',
        knowledgeRecuerda: 'recuerda',
        knowledgeQueEs: 'queEs',
        knowledgeParaQueSirve: 'paraQueSirve',
        knowledgeActionLabel: 'actionLabel',
        knowledgeActionHref: 'actionHref'
    };

    Object.keys(mappings).forEach((dataKey) => {
        const value = trigger.dataset[dataKey];
        if (value !== undefined && value !== null && value !== '') {
            overrides[mappings[dataKey]] = value;
        }
    });

    return overrides;
}

function handleKnowledgeTriggerClick(event) {
    const trigger = event.target && event.target.closest ? event.target.closest('[data-knowledge-key]') : null;
    if (!trigger) return;

    const key = trigger.dataset.knowledgeKey;
    if (!key) return;

    event.preventDefault();
    openKnowledgePanel(key, readKnowledgeOverrides(trigger));
}

function initKnowledgeBase() {
    ensureKnowledgePanel();
    document.addEventListener('click', handleKnowledgeTriggerClick);
}

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initKnowledgeBase);
} else {
    initKnowledgeBase();
}

window.openKnowledgePanel = openKnowledgePanel;
window.closeKnowledgePanel = closeKnowledgePanel;
