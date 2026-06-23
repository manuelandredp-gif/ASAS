package com.importease.admin.service.impl.dev;

import com.importease.admin.util.JsonUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class MockDatabase {
    private static final Map<String, List<Map<String, String>>> tables = new LinkedHashMap<>();
    private static int idCounter = 100;

    private MockDatabase() {}

    public static synchronized void initialize() {
        boolean empty = true;
        for (List<?> list : tables.values()) {
            if (list != null && !list.isEmpty()) {
                empty = false;
                break;
            }
        }
        if (!empty) return;
        tables.clear();
        System.out.println("🌱 [MockDatabase] Sembrando datos de prueba profesionales...");

        // 1. Usuarios
        List<Map<String, String>> usuarios = new ArrayList<>();
        usuarios.add(createRow("id", "1", "email", "admin@importease.com", "nombre", "Administrador General", "roles", "SUPER_ADMIN", "estado", "ACTIVO", "ultimoAcceso", "23/06/2026 08:15", "ruc", "20123456789", "password", "Admin123456*"));
        usuarios.add(createRow("id", "2", "email", "administrador@importease.com", "nombre", "Administrador Operativo", "roles", "ADMIN", "estado", "ACTIVO", "ultimoAcceso", "23/06/2026 08:10", "ruc", "20123456780", "password", "Admin123456*"));
        usuarios.add(createRow("id", "3", "email", "operador@importease.com", "nombre", "Operador Aduanero", "roles", "OPERADOR_ADUANERO", "estado", "ACTIVO", "ultimoAcceso", "23/06/2026 07:45", "ruc", "20123456781", "password", "Operador123456*"));
        usuarios.add(createRow("id", "4", "email", "documentos@importease.com", "nombre", "Revisor Documental", "roles", "REVISOR_DOCUMENTAL", "estado", "ACTIVO", "ultimoAcceso", "23/06/2026 08:02", "ruc", "20123456782", "password", "Documentos123456*"));
        usuarios.add(createRow("id", "5", "email", "catalogos@importease.com", "nombre", "Gestor de Catálogos", "roles", "GESTOR_CATALOGOS", "estado", "ACTIVO", "ultimoAcceso", "23/06/2026 06:12", "ruc", "20123456783", "password", "Catalogos123456*"));
        usuarios.add(createRow("id", "6", "email", "contenido@importease.com", "nombre", "Gestor de Contenido Web", "roles", "GESTOR_CONTENIDO", "estado", "ACTIVO", "ultimoAcceso", "23/06/2026 05:30", "ruc", "20123456784", "password", "Contenido123456*"));
        usuarios.add(createRow("id", "7", "email", "auditor@importease.com", "nombre", "Auditor de Operaciones", "roles", "AUDITOR", "estado", "ACTIVO", "ultimoAcceso", "23/06/2026 08:00", "ruc", "20123456785", "password", "Auditor123456*"));
        usuarios.add(createRow("id", "8", "email", "cliente@importease.com", "nombre", "Cliente Importador", "roles", "IMPORTADOR", "estado", "ACTIVO", "ultimoAcceso", "22/06/2026 19:40", "ruc", "20123456786", "password", "Cliente123456*"));
        tables.put("usuarios", usuarios);

        // 2. Roles
        List<Map<String, String>> roles = new ArrayList<>();
        roles.add(createRow("id", "R-1", "nombre", "SUPER_ADMIN", "descripcion", "Acceso total a todos los módulos administrativos y de seguridad.", "estado", "ACTIVO", "permisos", "USERS:VIEW,USERS:CREATE,USERS:UPDATE,USERS:DELETE,USERS:BLOCK,USERS:RESET_PASSWORD,USERS:ASSIGN_ROLES,ROLES:VIEW,ROLES:UPDATE,EXPEDIENTS:VIEW,EXPEDIENTS:CHANGE_STATUS,EXPEDIENTS:ADD_OBSERVATION,EXPEDIENTS:DOWNLOAD_PDF,DOCUMENTS:VIEW,DOCUMENTS:APPROVE,DOCUMENTS:OBSERVE,DOCUMENTS:REJECT,DOCUMENTS:DOWNLOAD,RESTRICTIONS:VIEW,RESTRICTIONS:CREATE,RESTRICTIONS:UPDATE,RESTRICTIONS:DISABLE,ENTITIES:VIEW,ENTITIES:CREATE,ENTITIES:UPDATE,SOURCES:VIEW,SOURCES:CREATE,SOURCES:UPDATE,CATALOGS:VIEW,CATALOGS:CREATE,CATALOGS:UPDATE,CATALOGS:IMPORT,CATALOGS:EXPORT,CONTENT:VIEW,CONTENT:CREATE,CONTENT:UPDATE,CONTENT:PUBLISH,AUDIT:VIEW,AUDIT:EXPORT,REPORTS:VIEW,REPORTS:EXPORT,CONFIG:VIEW,CONFIG:UPDATE,DASHBOARD:VIEW"));
        roles.add(createRow("id", "R-2", "nombre", "ADMIN", "descripcion", "Gestión de administración intermedia.", "estado", "ACTIVO", "permisos", "USERS:VIEW,USERS:CREATE,USERS:UPDATE,USERS:BLOCK,ROLES:VIEW,EXPEDIENTS:VIEW,EXPEDIENTS:CHANGE_STATUS,EXPEDIENTS:ADD_OBSERVATION,EXPEDIENTS:DOWNLOAD_PDF,DOCUMENTS:VIEW,DOCUMENTS:APPROVE,DOCUMENTS:OBSERVE,DOCUMENTS:REJECT,DOCUMENTS:DOWNLOAD,RESTRICTIONS:VIEW,RESTRICTIONS:CREATE,RESTRICTIONS:UPDATE,RESTRICTIONS:DISABLE,ENTITIES:VIEW,ENTITIES:CREATE,ENTITIES:UPDATE,SOURCES:VIEW,SOURCES:CREATE,SOURCES:UPDATE,CATALOGS:VIEW,CATALOGS:CREATE,CATALOGS:UPDATE,CATALOGS:IMPORT,CATALOGS:EXPORT,CONTENT:VIEW,CONTENT:CREATE,CONTENT:UPDATE,CONTENT:PUBLISH,AUDIT:VIEW,REPORTS:VIEW,REPORTS:EXPORT,CONFIG:VIEW,DASHBOARD:VIEW"));
        roles.add(createRow("id", "R-3", "nombre", "OPERADOR_ADUANERO", "descripcion", "Operación de expedientes de importación y enlace.", "estado", "ACTIVO", "permisos", "DASHBOARD:VIEW,EXPEDIENTS:VIEW,EXPEDIENTS:CHANGE_STATUS,EXPEDIENTS:ADD_OBSERVATION,EXPEDIENTS:DOWNLOAD_PDF"));
        roles.add(createRow("id", "R-4", "nombre", "REVISOR_DOCUMENTAL", "descripcion", "Aprobación u observación de facturas, BL y packing list.", "estado", "ACTIVO", "permisos", "DASHBOARD:VIEW,DOCUMENTS:VIEW,DOCUMENTS:APPROVE,DOCUMENTS:OBSERVE,DOCUMENTS:REJECT,DOCUMENTS:DOWNLOAD"));
        roles.add(createRow("id", "R-5", "nombre", "GESTOR_CATALOGOS", "descripcion", "Gestión de códigos arancelarios y tributos.", "estado", "ACTIVO", "permisos", "DASHBOARD:VIEW,CATALOGS:VIEW,CATALOGS:CREATE,CATALOGS:UPDATE,CATALOGS:IMPORT,CATALOGS:EXPORT"));
        roles.add(createRow("id", "R-6", "nombre", "GESTOR_CONTENIDO", "descripcion", "Creación y edición de preguntas frecuentes y manuales de ayuda.", "estado", "ACTIVO", "permisos", "DASHBOARD:VIEW,CONTENT:VIEW,CONTENT:CREATE,CONTENT:UPDATE,CONTENT:PUBLISH"));
        roles.add(createRow("id", "R-7", "nombre", "AUDITOR", "descripcion", "Inspección de las bitácoras de auditoría de seguridad.", "estado", "ACTIVO", "permisos", "DASHBOARD:VIEW,AUDIT:VIEW,AUDIT:EXPORT,REPORTS:VIEW,REPORTS:EXPORT"));
        tables.put("roles", roles);

        // 3. Expedientes
        List<Map<String, String>> expedientes = new ArrayList<>();
        expedientes.add(createRow("id", "EXP-001", "titulo", "Audífonos Bluetooth", "descripcion", "Importación de audífonos inalámbricos de consumo masivo.", "estado", "EN_PROCESO", "usuario", "admin@importease.com", "hscode", "8517.62.00.00"));
        expedientes.add(createRow("id", "EXP-002", "titulo", "Laptop Dell", "descripcion", "Laptops corporativas importadas para distribución de oficina.", "estado", "APROBADO", "usuario", "operador@importease.com", "hscode", "8471.30.00.00"));
        expedientes.add(createRow("id", "EXP-003", "titulo", "Dron DJI Mini", "descripcion", "Drones de fotografía aérea y recreación.", "estado", "EN_PROCESO", "usuario", "operador@importease.com", "hscode", "8806.21.00.00"));
        expedientes.add(createRow("id", "EXP-004", "titulo", "Perfume", "descripcion", "Perfumes y fragancias importadas.", "estado", "OBSERVADO", "usuario", "operador@importease.com", "hscode", "3303.00.00.00"));
        expedientes.add(createRow("id", "EXP-005", "titulo", "Lentes", "descripcion", "Lentes de sol deportivos polarizados.", "estado", "RECHAZADO", "usuario", "admin@importease.com", "hscode", "9004.10.00.00"));
        expedientes.add(createRow("id", "EXP-006", "titulo", "Producto regulado", "descripcion", "Medicamentos y sustancias químicas controladas.", "estado", "OBSERVADO", "usuario", "admin@importease.com", "hscode", "3004.90.00.00"));
        tables.put("expedientes", expedientes);

        // 4. Documentos
        List<Map<String, String>> documentos = new ArrayList<>();
        documentos.add(createRow("id", "DOC-001", "nombre", "Factura Comercial CI-889.pdf", "tipo", "Factura Comercial", "descripcion", "Factura oficial del fabricante en origen.", "estado", "APROBADO", "expedienteId", "EXP-001", "observacion", ""));
        documentos.add(createRow("id", "DOC-002", "nombre", "Packing List PK-889.pdf", "tipo", "Packing List", "descripcion", "Detalle completo de bultos y dimensiones de carga.", "estado", "APROBADO", "expedienteId", "EXP-001", "observacion", ""));
        documentos.add(createRow("id", "DOC-003", "nombre", "Bill of Lading BL-MTC90.pdf", "tipo", "Bill of Lading", "descripcion", "Conocimiento de embarque para transporte marítimo.", "estado", "OBSERVADO", "expedienteId", "EXP-001", "observacion", "Falta la firma del agente naviero en la sección de endoso."));
        documentos.add(createRow("id", "DOC-004", "nombre", "Certificado TLC CO-PE-US.pdf", "tipo", "Certificado de Origen", "descripcion", "Certificado para liberación arancelaria del TLC.", "estado", "APROBADO", "expedienteId", "EXP-002", "observacion", ""));
        documentos.add(createRow("id", "DOC-005", "nombre", "Permiso Sanitario RX-200.pdf", "tipo", "Permiso sectorial", "descripcion", "Certificado de importación sanitaria de DIGEMID.", "estado", "RECHAZADO", "expedienteId", "EXP-006", "observacion", "El lote del reactivo no coincide con el registro original."));
        documentos.add(createRow("id", "DOC-006", "nombre", "Documento observado", "tipo", "Factura Comercial", "descripcion", "Factura proforma temporal cargada por error.", "estado", "OBSERVADO", "expedienteId", "EXP-004", "observacion", "Falta indicar el Incoterm correcto en la factura."));
        documentos.add(createRow("id", "DOC-007", "nombre", "Documento rechazado", "tipo", "Permiso sectorial", "descripcion", "Permiso vencido o alterado.", "estado", "RECHAZADO", "expedienteId", "EXP-005", "observacion", "La fecha de vigencia del permiso expiró el mes pasado."));
        tables.put("documentos", documentos);

        // 5. Restricciones
        List<Map<String, String>> restricciones = new ArrayList<>();
        restricciones.add(createRow("id", "RES-001", "entidad", "MTC", "hscode", "8517.62.00.00", "descripcion", "Audífonos Bluetooth", "estado", "REVISION"));
        restricciones.add(createRow("id", "RES-002", "entidad", "DIGESA", "hscode", "3303.00.00.00", "descripcion", "Perfumes", "estado", "REVISION"));
        restricciones.add(createRow("id", "RES-003", "entidad", "DIGEMID", "hscode", "3004.90.00.00", "descripcion", "Medicamentos", "estado", "RESTRINGIDO"));
        restricciones.add(createRow("id", "RES-004", "entidad", "SENASA", "hscode", "0106.19.00.00", "descripcion", "Animales vivos", "estado", "RESTRINGIDO"));
        restricciones.add(createRow("id", "RES-005", "entidad", "INDECOPI", "hscode", "9004.10.00.00", "descripcion", "Lentes", "estado", "REVISION"));
        tables.put("restricciones", restricciones);

        // 6. Entidades
        List<Map<String, String>> entidades = new ArrayList<>();
        entidades.add(createRow("id", "ENT-001", "sigla", "DIGEMID", "nombre", "Dirección General de Medicamentos, Insumos y Drogas", "descripcion", "Regulación sobre medicamentos, insumos médicos y farmacias.", "tipo", "Salud", "webOficial", "https://www.digemid.minsa.gob.pe", "contacto", "soporte@digemid.gob.pe", "estado", "ACTIVO"));
        entidades.add(createRow("id", "ENT-002", "sigla", "DIGESA", "nombre", "Dirección General de Salud Ambiental", "descripcion", "Certificaciones sanitarias para alimentos, bebidas y juguetes.", "tipo", "Alimentos", "webOficial", "http://www.digesa.minsa.gob.pe", "contacto", "contacto@digesa.gob.pe", "estado", "ACTIVO"));
        entidades.add(createRow("id", "ENT-003", "sigla", "SENASA", "nombre", "Servicio Nacional de Sanidad Agraria", "descripcion", "Control fito y zoosanitario de importaciones agrícolas.", "tipo", "Sanidad", "webOficial", "https://www.senasa.gob.pe", "contacto", "senasa@senasa.gob.pe", "estado", "ACTIVO"));
        entidades.add(createRow("id", "ENT-004", "sigla", "MTC", "nombre", "Ministerio de Transportes y Comunicaciones", "descripcion", "Homologación y control de equipos de telecomunicaciones.", "tipo", "Telecomunicaciones", "webOficial", "https://www.gob.pe/mtc", "contacto", "soporte@mtc.gob.pe", "estado", "ACTIVO"));
        entidades.add(createRow("id", "ENT-005", "sigla", "INDECOPI", "nombre", "Instituto Nacional de Defensa de la Competencia", "descripcion", "Protección de propiedad intelectual y marcas de importación.", "tipo", "Competencia", "webOficial", "https://www.indecopi.gob.pe", "contacto", "marcas@indecopi.gob.pe", "estado", "ACTIVO"));
        entidades.add(createRow("id", "ENT-006", "sigla", "SUNAT", "nombre", "Superintendencia Nacional de Aduanas", "descripcion", "Recaudación de tributos, control aduanero y DAMs.", "tipo", "Tributación", "webOficial", "https://www.sunat.gob.pe", "contacto", "aduanas@sunat.gob.pe", "estado", "ACTIVO"));
        entidades.add(createRow("id", "ENT-007", "sigla", "VUCE", "nombre", "Ventanilla Única de Comercio Exterior", "descripcion", "Integración de trámites para operaciones aduaneras.", "tipo", "Comercio Exterior", "webOficial", "https://www.vuce.gob.pe", "contacto", "ayuda@vuce.gob.pe", "estado", "ACTIVO"));
        entidades.add(createRow("id", "ENT-008", "sigla", "MINCETUR", "nombre", "Ministerio de Comercio Exterior y Turismo", "descripcion", "Políticas nacionales de comercio exterior y promoción.", "tipo", "Comercio", "webOficial", "https://www.gob.pe/mincetur", "contacto", "mincetur@mincetur.gob.pe", "estado", "ACTIVO"));
        tables.put("entidades", entidades);

        // 7. Fuentes
        List<Map<String, String>> fuentes = new ArrayList<>();
        fuentes.add(createRow("id", "FUE-001", "nombre", "SUNAT Aduanas", "entidad", "SUNAT", "url", "https://www.sunat.gob.pe/operatividadaduanera", "tipoFuente", "Portal Web", "confiabilidad", "Alta", "estado", "ACTIVO"));
        fuentes.add(createRow("id", "FUE-002", "nombre", "VUCE", "entidad", "VUCE", "url", "https://www.vuce.gob.pe/vuce", "tipoFuente", "Portal Transaccional", "confiabilidad", "Alta", "estado", "ACTIVO"));
        fuentes.add(createRow("id", "FUE-003", "nombre", "MINCETUR", "entidad", "MINCETUR", "url", "https://www.gob.pe/mincetur/normativa", "tipoFuente", "Base Legal", "confiabilidad", "Alta", "estado", "ACTIVO"));
        fuentes.add(createRow("id", "FUE-004", "nombre", "DIGEMID", "entidad", "DIGEMID", "url", "https://www.digemid.minsa.gob.pe/consultas", "tipoFuente", "Vademécum", "confiabilidad", "Alta", "estado", "ACTIVO"));
        fuentes.add(createRow("id", "FUE-005", "nombre", "SENASA", "entidad", "SENASA", "url", "https://www.senasa.gob.pe/requisitos", "tipoFuente", "Portal de Requisitos", "confiabilidad", "Alta", "estado", "ACTIVO"));
        fuentes.add(createRow("id", "FUE-006", "nombre", "DIGESA", "entidad", "DIGESA", "url", "http://www.digesa.minsa.gob.pe/registro", "tipoFuente", "Portal Web", "confiabilidad", "Alta", "estado", "ACTIVO"));
        fuentes.add(createRow("id", "FUE-007", "nombre", "MEF", "entidad", "MINISTERIO_ECONOMIA", "url", "https://www.gob.pe/mef/leyes", "tipoFuente", "Decreto Supremo", "confiabilidad", "Alta", "estado", "ACTIVO"));
        tables.put("fuentes", fuentes);

        // 8. Catálogos
        List<Map<String, String>> catalogos = new ArrayList<>();
        catalogos.add(createRow("id", "CAT-001", "codigoHs", "8517.62.00.00", "descripcion", "Aparatos de telecomunicación digital (Routers/Smartphones)", "capitulo", "85", "adValorem", "0%", "igv", "16%", "ipm", "2%", "estado", "ACTIVO", "fuente", "SUNAT"));
        catalogos.add(createRow("id", "CAT-002", "codigoHs", "8471.30.00.00", "descripcion", "Máquinas portátiles de procesamiento de datos (Laptops)", "capitulo", "84", "adValorem", "0%", "igv", "16%", "ipm", "2%", "estado", "ACTIVO", "fuente", "SUNAT"));
        catalogos.add(createRow("id", "CAT-003", "codigoHs", "3303.00.00.00", "descripcion", "Perfumes y aguas de tocador", "capitulo", "33", "adValorem", "6%", "igv", "16%", "ipm", "2%", "estado", "ACTIVO", "fuente", "SUNAT"));
        catalogos.add(createRow("id", "CAT-004", "codigoHs", "9004.10.00.00", "descripcion", "Gafas (lentes) de sol", "capitulo", "90", "adValorem", "6%", "igv", "16%", "ipm", "2%", "estado", "ACTIVO", "fuente", "SUNAT"));
        catalogos.add(createRow("id", "CAT-005", "codigoHs", "9503.00.00.00", "descripcion", "Triciclos, patinetes, coches de pedal y juguetes similares", "capitulo", "95", "adValorem", "4%", "igv", "16%", "ipm", "2%", "estado", "ACTIVO", "fuente", "SUNAT"));
        catalogos.add(createRow("id", "CAT-006", "codigoHs", "4202.21.00.00", "descripcion", "Bolsos de mano con la superficie exterior de cuero natural", "capitulo", "42", "adValorem", "11%", "igv", "16%", "ipm", "2%", "estado", "ACTIVO", "fuente", "SUNAT"));
        tables.put("catalogos", catalogos);

        // 9. FAQs
        List<Map<String, String>> faqs = new ArrayList<>();
        faqs.add(createRow("id", "FAQ-001", "pregunta", "¿Qué documentos necesito?", "respuesta", "Para una importación estándar se requiere la Factura Comercial, el Packing List, el Documento de Transporte (B/L o AWB) y el Certificado de Origen.", "categoria", "Trámites", "estado", "ACTIVO"));
        faqs.add(createRow("id", "FAQ-002", "pregunta", "¿Qué es una partida arancelaria?", "respuesta", "Es un código numérico estándar internacional (Sistema Armonizado - HS Code) que clasifica la mercancía para tributar.", "categoria", "Clasificación", "estado", "ACTIVO"));
        faqs.add(createRow("id", "FAQ-003", "pregunta", "¿Cuánto demora importar?", "respuesta", "El tiempo varía según el origen: marítimo de Asia suele tardar 30-40 días, mientras que aéreo de EE.UU. tarda 3-7 días.", "categoria", "Tiempos", "estado", "ACTIVO"));
        faqs.add(createRow("id", "FAQ-004", "pregunta", "¿Qué es VUCE?", "respuesta", "Es la Ventanilla Única de Comercio Exterior que integra los permisos sanitarios y sectoriales en un solo portal.", "categoria", "Portales", "estado", "ACTIVO"));
        tables.put("faqs", faqs);

        // 10. Guías
        List<Map<String, String>> guias = new ArrayList<>();
        guias.add(createRow("id", "GUI-001", "titulo", "¿Cómo iniciar una importación?", "contenido", "Manual introductorio que detalla los pasos para registrarse como importador en SUNAT, elegir proveedores internacionales confiables y cotizar fletes marítimos.", "nivel", "Principiante", "estado", "ACTIVO"));
        guias.add(createRow("id", "GUI-002", "titulo", "Tributos de importación", "contenido", "Resumen técnico detallado sobre el cálculo del Ad Valorem, el IGV, el IPM y las tasas de percepción aplicadas al valor CIF.", "nivel", "Avanzado", "estado", "ACTIVO"));
        guias.add(createRow("id", "GUI-003", "titulo", "Documentos necesarios", "contenido", "Lista de cotejo obligatoria para el despacho aduanero incluyendo facturas consulares y vistos buenos de navieras.", "nivel", "Principiante", "estado", "ACTIVO"));
        guias.add(createRow("id", "GUI-004", "titulo", "Tiempos y plazos", "contenido", "Explicación de plazos máximos para destinación aduanera y plazos de almacenamiento en depósitos temporales.", "nivel", "Intermedio", "estado", "ACTIVO"));
        guias.add(createRow("id", "GUI-005", "titulo", "Costos y aranceles", "contenido", "Estrategia para costear importaciones consolidando gastos de terminal, corretaje de aduana y transporte local.", "nivel", "Avanzado", "estado", "ACTIVO"));
        tables.put("guias", guias);

        // 11. Glosario
        List<Map<String, String>> glosario = new ArrayList<>();
        glosario.add(createRow("id", "GLO-001", "termino", "FOB", "definicion", "Free On Board (Franco a Bordo) - Incoterm donde el vendedor entrega la mercancía sobre el buque en puerto de embarque.", "categoria", "Incoterms", "estado", "ACTIVO"));
        glosario.add(createRow("id", "GLO-002", "termino", "CIF", "definicion", "Cost, Insurance and Freight (Costo, Seguro y Flete) - Incoterm donde el vendedor paga flete y seguro hasta el puerto de destino.", "categoria", "Incoterms", "estado", "ACTIVO"));
        glosario.add(createRow("id", "GLO-003", "termino", "DUA", "definicion", "Declaración Única de Aduanas (Término antiguo para el documento oficial de despacho).", "categoria", "Documentos", "estado", "ACTIVO"));
        glosario.add(createRow("id", "GLO-004", "termino", "DAM", "definicion", "Declaración Aduanera de Mercancías - Nombre oficial vigente del documento de destinación.", "categoria", "Documentos", "estado", "ACTIVO"));
        glosario.add(createRow("id", "GLO-005", "termino", "IGV", "definicion", "Impuesto General a las Ventas (Tasa del 16% aplicada a bienes importados).", "categoria", "Tributación", "estado", "ACTIVO"));
        glosario.add(createRow("id", "GLO-006", "termino", "IPM", "definicion", "Impuesto de Promoción Municipal (Tasa del 2% cobrada junto al IGV).", "categoria", "Tributación", "estado", "ACTIVO"));
        glosario.add(createRow("id", "GLO-007", "termino", "Ad Valorem", "definicion", "Arancel porcentual aplicado sobre el valor CIF de importación (usualmente 0%, 6% u 11%).", "categoria", "Tributación", "estado", "ACTIVO"));
        glosario.add(createRow("id", "GLO-008", "termino", "Incoterm", "definicion", "Términos internacionales de comercio publicados por la CCI para delimitar costos y riesgos.", "categoria", "Incoterms", "estado", "ACTIVO"));
        tables.put("glosario", glosario);

        // 12. Avisos
        List<Map<String, String>> avisos = new ArrayList<>();
        avisos.add(createRow("id", "AVI-001", "titulo", "Mantenimiento programado VUCE", "contenido", "La Ventanilla Única de Comercio Exterior entrará en mantenimiento este sábado de 22:00 a 02:00 horas.", "categoria", "Sistemas", "estado", "Publicado", "fecha", "23/06/2026"));
        avisos.add(createRow("id", "AVI-002", "titulo", "Nueva tasa arancelaria para calzado", "contenido", "Se publica el Decreto Supremo que modifica las tasas de aranceles Ad Valorem para calzado deportivo importado.", "categoria", "Normativa", "estado", "Publicado", "fecha", "22/06/2026"));
        avisos.add(createRow("id", "AVI-003", "titulo", "Atención extendida en DIGEMID", "contenido", "Se informa la ampliación del horario de recepción de solicitudes de importación sectorial durante el periodo festivo.", "categoria", "Sectorial", "estado", "Borrador", "fecha", "21/06/2026"));
        tables.put("avisos", avisos);

        // 13. Auditoría
        List<Map<String, String>> auditoria = new ArrayList<>();
        auditoria.add(createRow("id", "AUD-001", "usuario", "admin@importease.com", "accion", "login exitoso", "ip", "127.0.0.1", "fecha", "2026-06-23 08:00:00"));
        auditoria.add(createRow("id", "AUD-002", "usuario", "cliente@importease.com", "accion", "login fallido", "ip", "127.0.0.1", "fecha", "2026-06-23 08:02:11"));
        auditoria.add(createRow("id", "AUD-003", "usuario", "admin@importease.com", "accion", "creación de usuario", "ip", "127.0.0.1", "fecha", "2026-06-23 08:05:43"));
        auditoria.add(createRow("id", "AUD-004", "usuario", "operador@importease.com", "accion", "cambio de estado expediente", "ip", "127.0.0.1", "fecha", "2026-06-23 08:08:15"));
        auditoria.add(createRow("id", "AUD-005", "usuario", "documentos@importease.com", "accion", "documento aprobado", "ip", "127.0.0.1", "fecha", "2026-06-23 08:10:02"));
        auditoria.add(createRow("id", "AUD-006", "usuario", "documentos@importease.com", "accion", "documento observado", "ip", "127.0.0.1", "fecha", "2026-06-23 08:11:10"));
        auditoria.add(createRow("id", "AUD-007", "usuario", "auditor@importease.com", "accion", "reporte exportado", "ip", "127.0.0.1", "fecha", "2026-06-23 08:12:00"));
        auditoria.add(createRow("id", "AUD-008", "usuario", "admin@importease.com", "accion", "cambio de configuración", "ip", "127.0.0.1", "fecha", "2026-06-23 08:14:22"));
        tables.put("auditoria", auditoria);
    }

    public static synchronized String getAll(String collection) {
        List<Map<String, String>> list = tables.get(collection);
        if (list == null) return "[]";
        return toJson(list);
    }

    public static synchronized String create(String collection, String json) {
        List<Map<String, String>> list = tables.get(collection);
        if (list == null) {
            list = new ArrayList<>();
            tables.put(collection, list);
        }
        Map<String, String> payload = JsonUtil.fields(json);
        String newId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        payload.put("id", newId);
        if (!payload.containsKey("estado")) {
            payload.put("estado", "ACTIVO"); // default status
        }
        
        validateRow(collection, payload, null);
        list.add(payload);
        
        // Registrar acción en Auditoría
        auditLog("Creación en " + collection + " (ID: " + newId + ")");
        return toJson(payload);
    }

    public static synchronized String update(String collection, String id, String json) {
        List<Map<String, String>> list = tables.get(collection);
        if (list == null) return "{\"message\":\"No encontrado\"}";
        
        Map<String, String> row = null;
        for (Map<String, String> r : list) {
            if (id.equals(r.get("id"))) {
                row = r;
                break;
            }
        }
        if (row == null) return "{\"message\":\"Registro no encontrado\"}";

        Map<String, String> tempMap = new LinkedHashMap<>(row);
        Map<String, String> updates = JsonUtil.fields(json);
        for (Map.Entry<String, String> entry : updates.entrySet()) {
            if (!"id".equalsIgnoreCase(entry.getKey())) {
                tempMap.put(entry.getKey(), entry.getValue());
            }
        }
        
        validateRow(collection, tempMap, id);
        
        // Validation passed, apply updates
        for (Map.Entry<String, String> entry : updates.entrySet()) {
            if (!"id".equalsIgnoreCase(entry.getKey())) {
                row.put(entry.getKey(), entry.getValue());
            }
        }
        
        // Registrar acción en Auditoría
        auditLog("Actualización en " + collection + " (ID: " + id + ")");
        return toJson(row);
    }

    private static void validateRow(String collection, Map<String, String> payload, String id) {
        if ("roles".equals(collection)) {
            String name = payload.get("nombre");
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del rol es obligatorio.");
            }
            if ("SUPER_ADMIN".equalsIgnoreCase(name)) {
                if (id != null) {
                    List<Map<String, String>> list = tables.get(collection);
                    if (list != null) {
                        for (Map<String, String> r : list) {
                            if (id.equals(r.get("id"))) {
                                String originalPerms = r.get("permisos");
                                String newPerms = payload.get("permisos");
                                if (originalPerms != null && !originalPerms.equals(newPerms)) {
                                    throw new IllegalArgumentException("Los permisos del SUPER_ADMIN no pueden ser modificados.");
                                }
                            }
                        }
                    }
                }
            }
        } else if ("usuarios".equals(collection)) {
            String email = payload.get("email");
            String nombre = payload.get("nombre");
            String roles = payload.get("roles");
            if (email == null || email.trim().isEmpty()) throw new IllegalArgumentException("El email es obligatorio.");
            if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("El nombre es obligatorio.");
            if (roles == null || roles.trim().isEmpty()) throw new IllegalArgumentException("El rol es obligatorio.");
            // check duplicate email
            List<Map<String, String>> list = tables.get(collection);
            if (list != null) {
                for (Map<String, String> r : list) {
                    if (email.trim().equalsIgnoreCase(r.get("email")) && !r.get("id").equals(id)) {
                        throw new IllegalArgumentException("El email ya está registrado.");
                    }
                }
            }
        } else if ("restricciones".equals(collection)) {
            String hscode = payload.get("hscode");
            String entidad = payload.get("entidad");
            String desc = payload.get("descripcion");
            if (hscode == null || hscode.trim().isEmpty()) throw new IllegalArgumentException("El HS Code es obligatorio.");
            if (entidad == null || entidad.trim().isEmpty()) throw new IllegalArgumentException("La entidad es obligatoria.");
            if (desc == null || desc.trim().isEmpty()) throw new IllegalArgumentException("La descripción es obligatoria.");
            // check duplicate hscode + entidad
            List<Map<String, String>> list = tables.get(collection);
            if (list != null) {
                for (Map<String, String> r : list) {
                    if (hscode.trim().equals(r.get("hscode")) && entidad.trim().equalsIgnoreCase(r.get("entidad")) && !r.get("id").equals(id)) {
                        throw new IllegalArgumentException("Ya existe una regla para este HS Code y entidad.");
                    }
                }
            }
        } else if ("entidades".equals(collection)) {
            String sigla = payload.get("sigla");
            String nombre = payload.get("nombre");
            String web = payload.get("webOficial");
            if (sigla == null || sigla.trim().isEmpty()) throw new IllegalArgumentException("La sigla es obligatoria.");
            if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("El nombre es obligatorio.");
            if (web != null && !web.trim().isEmpty() && !web.startsWith("http://") && !web.startsWith("https://")) {
                throw new IllegalArgumentException("La URL de la web oficial debe comenzar con http:// o https://");
            }
            // check duplicate sigla
            List<Map<String, String>> list = tables.get(collection);
            if (list != null) {
                for (Map<String, String> r : list) {
                    if (sigla.trim().equalsIgnoreCase(r.get("sigla")) && !r.get("id").equals(id)) {
                        throw new IllegalArgumentException("La sigla de la entidad ya existe.");
                    }
                }
            }
        } else if ("fuentes".equals(collection)) {
            String nombre = payload.get("nombre");
            String entidad = payload.get("entidad");
            String url = payload.get("url");
            String tipo = payload.get("tipoFuente");
            String conf = payload.get("confiabilidad");
            if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("El nombre es obligatorio.");
            if (entidad == null || entidad.trim().isEmpty()) throw new IllegalArgumentException("La entidad es obligatoria.");
            if (url == null || url.trim().isEmpty()) throw new IllegalArgumentException("La URL es obligatoria.");
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                throw new IllegalArgumentException("La URL debe comenzar con http:// o https://");
            }
            if (tipo == null || tipo.trim().isEmpty()) throw new IllegalArgumentException("El tipo de fuente es obligatorio.");
            if (conf == null || conf.trim().isEmpty()) throw new IllegalArgumentException("La confiabilidad es obligatoria.");
        } else if ("catalogos".equals(collection)) {
            String code = payload.get("codigoHs");
            String desc = payload.get("descripcion");
            String igvStr = payload.get("igv");
            String advStr = payload.get("adValorem");
            String ipmStr = payload.get("ipm");
            if (code == null || code.trim().isEmpty()) throw new IllegalArgumentException("El código HS es obligatorio.");
            if (desc == null || desc.trim().isEmpty()) throw new IllegalArgumentException("La descripción es obligatoria.");
            
            double igvVal = parsePercentage(igvStr, "IGV");
            double advVal = parsePercentage(advStr, "Ad Valorem");
            double ipmVal = parsePercentage(ipmStr, "IPM");
            if (igvVal < 0 || advVal < 0 || ipmVal < 0) {
                throw new IllegalArgumentException("Los porcentajes tributarios no pueden ser negativos.");
            }
            // check duplicate code
            List<Map<String, String>> list = tables.get(collection);
            if (list != null) {
                for (Map<String, String> r : list) {
                    if (code.trim().equals(r.get("codigoHs")) && !r.get("id").equals(id)) {
                        throw new IllegalArgumentException("El código HS ya está registrado.");
                    }
                }
            }
        } else if ("guias".equals(collection)) {
            String title = payload.get("titulo");
            String content = payload.get("contenido");
            if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("El título es obligatorio.");
            if (content == null || content.trim().isEmpty()) throw new IllegalArgumentException("El contenido es obligatorio.");
        } else if ("faqs".equals(collection)) {
            String question = payload.get("pregunta");
            String answer = payload.get("respuesta");
            String cat = payload.get("categoria");
            if (question == null || question.trim().isEmpty()) throw new IllegalArgumentException("La pregunta es obligatoria.");
            if (answer == null || answer.trim().isEmpty()) throw new IllegalArgumentException("La respuesta es obligatoria.");
            if (cat == null || cat.trim().isEmpty()) throw new IllegalArgumentException("La categoría es obligatoria.");
        } else if ("glosario".equals(collection)) {
            String term = payload.get("termino");
            String def = payload.get("definicion");
            String cat = payload.get("categoria");
            if (term == null || term.trim().isEmpty()) throw new IllegalArgumentException("El término es obligatorio.");
            if (def == null || def.trim().isEmpty()) throw new IllegalArgumentException("La definición es obligatoria.");
            if (cat == null || cat.trim().isEmpty()) throw new IllegalArgumentException("La categoría es obligatoria.");
        } else if ("avisos".equals(collection)) {
            String title = payload.get("titulo");
            String content = payload.get("contenido");
            String cat = payload.get("categoria");
            if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("El título es obligatorio.");
            if (content == null || content.trim().isEmpty()) throw new IllegalArgumentException("El contenido es obligatorio.");
            if (cat == null || cat.trim().isEmpty()) throw new IllegalArgumentException("La categoría es obligatoria.");
        } else if ("documentos".equals(collection)) {
            String estado = payload.get("estado");
            String obs = payload.get("observacion");
            if (("OBSERVADO".equalsIgnoreCase(estado) || "RECHAZADO".equalsIgnoreCase(estado)) && (obs == null || obs.trim().isEmpty())) {
                throw new IllegalArgumentException("Se requiere especificar un motivo/observación.");
            }
        } else if ("expedientes".equals(collection)) {
            String estado = payload.get("estado");
            String obs = payload.get("observacion");
            if ("OBSERVADO".equalsIgnoreCase(estado) && (obs == null || obs.trim().isEmpty())) {
                throw new IllegalArgumentException("Se requiere una observación cuando el estado es OBSERVADO.");
            }
        }
    }

    private static double parsePercentage(String val, String name) {
        if (val == null || val.trim().isEmpty()) return 0.0;
        try {
            String clean = val.replace("%", "").trim();
            return Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El valor de " + name + " debe ser un número válido.");
        }
    }

    public static synchronized String delete(String collection, String id) {
        List<Map<String, String>> list = tables.get(collection);
        if (list == null) return "false";
        
        boolean removed = list.removeIf(r -> id.equals(r.get("id")));
        if (removed) {
            auditLog("Eliminación en " + collection + " (ID: " + id + ")");
        }
        return String.valueOf(removed);
    }

    public static synchronized List<Map<String, String>> getRawList(String collection) {
        return tables.computeIfAbsent(collection, k -> new ArrayList<>());
    }

    private static String currentSessionEmail = null;

    public static synchronized void setCurrentSessionEmail(String email) {
        currentSessionEmail = email;
    }

    public static synchronized void auditLog(String action) {
        auditLog(action, currentSessionEmail);
    }

    public static synchronized void auditLog(String action, String actorEmail) {
        List<Map<String, String>> list = tables.get("auditoria");
        if (list == null) return;
        
        String newId = "AUD-" + (++idCounter);
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        list.add(createRow(
            "id", newId,
            "usuario", actorEmail != null ? actorEmail : (currentSessionEmail != null ? currentSessionEmail : "sistema@importease.com"),
            "accion", action,
            "ip", "127.0.0.1",
            "fecha", dateStr
        ));
    }

    private static Map<String, String> createRow(String... keyValues) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i+1]);
        }
        return map;
    }

    public static String toJson(List<Map<String, String>> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(list.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String toJson(Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        int count = 0;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (count > 0) sb.append(",");
            sb.append("\"").append(escapeJson(entry.getKey())).append("\":");
            if (entry.getValue() == null) {
                sb.append("null");
            } else {
                sb.append("\"").append(escapeJson(entry.getValue())).append("\"");
            }
            count++;
        }
        sb.append("}");
        return sb.toString();
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
