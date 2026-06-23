package com.importease.proyecto.service;

import java.util.LinkedHashMap;
import java.util.Map;

public class TupaDataSeed {
    public static final Map<String, Map<String, String>> TUPA_SEED = new LinkedHashMap<>();

    static {
        // DIGESA
        Map<String, String> d = new LinkedHashMap<>();
        d.put("nombre", "DIGESA");
        d.put("nombre_completo", "Dirección General de Salud Ambiental e Inocuidad Alimentaria");
        d.put("permiso", "Registro Sanitario de Alimentos y Bebidas");
        d.put("base_legal", "D.S. N° 007-98-SA, Ley N° 26842");
        d.put("url_tramite", "https://www.digesa.minsa.gob.pe/expedientes/login.aspx");
        d.put("url_entidad", "https://www.digesa.minsa.gob.pe/");
        d.put("url_formulario", "https://www.vuce.gob.pe/paginas/manuales/Manual_Uso_VUCE_Mercancias_Restringidas.pdf");
        d.put("complejidad", "MEDIA");
        d.put("costo_tupa", "S/ 390.00");
        d.put("tiempo_dias", "7 días hábiles");
        d.put("checklist_1", "Formulario único SUCE (solicitud electrónica en VUCE)");
        d.put("checklist_2", "Análisis físico-químico y microbiológico de laboratorio acreditado INACAL");
        d.put("checklist_3", "Lista de ingredientes y aditivos con código SIN");
        d.put("checklist_4", "Condiciones de conservación y almacenamiento del producto");
        d.put("checklist_5", "Vida útil (shelf life) en condiciones normales");
        d.put("checklist_6", "Certificado de Libre Comercialización del país de origen (solo importados)");
        d.put("checklist_7", "Declaración Jurada de etiquetado conforme al Art. 117 D.S. 007-98-SA");
        TUPA_SEED.put("DIGESA", d);

        // MTC
        d = new LinkedHashMap<>();
        d.put("nombre", "MTC");
        d.put("nombre_completo", "Ministerio de Transportes y Comunicaciones");
        d.put("permiso", "Certificado de Homologación de Equipos de Telecomunicaciones");
        d.put("base_legal", "Ley N° 28737, D.S. N° 020-2007-MTC");
        d.put("url_tramite", "https://portal.mtc.gob.pe/comunicaciones/homologacion/index.html");
        d.put("url_entidad", "https://portal.mtc.gob.pe/");
        d.put("url_formulario", "https://portal.mtc.gob.pe/comunicaciones/homologacion/homologacion_general.html");
        d.put("complejidad", "MEDIA");
        d.put("costo_tupa", "Gratuito (tramitado vía VUCE)");
        d.put("tiempo_dias", "15 días hábiles");
        d.put("checklist_1", "Declaración de conformidad del fabricante (DoC)");
        d.put("checklist_2", "Informe de pruebas de laboratorio acreditado (IEC/ETSI/FCC)");
        d.put("checklist_3", "Manual técnico del equipo en español");
        d.put("checklist_4", "Ficha técnica con especificaciones de frecuencias");
        TUPA_SEED.put("MTC", d);

        // DIGEMID
        d = new LinkedHashMap<>();
        d.put("nombre", "DIGEMID");
        d.put("nombre_completo", "Dirección General de Medicamentos, Insumos y Drogas");
        d.put("permiso", "Registro Sanitario / Notificación Sanitaria Obligatoria (NSO)");
        d.put("base_legal", "Ley N° 29459, D.S. N° 016-2011-SA");
        d.put("url_tramite", "https://www.digemid.minsa.gob.pe/main.asp?Seccion=470");
        d.put("url_entidad", "https://www.digemid.minsa.gob.pe/");
        d.put("url_formulario", "https://www.vuce.gob.pe/paginas/manuales/Manual_Uso_VUCE_Mercancias_Restringidas.pdf");
        d.put("complejidad", "ALTA");
        d.put("costo_tupa", "S/ 602.00 (Registro) / S/ 151.00 (NSO)");
        d.put("tiempo_dias", "90 días calendario (Registro) / 30 días (NSO)");
        d.put("checklist_1", "Certificado de Buenas Prácticas de Manufactura (BPM) del fabricante");
        d.put("checklist_2", "Certificado de Análisis del producto por lote");
        d.put("checklist_3", "Estudios de estabilidad acelerada del producto");
        d.put("checklist_4", "Registro de marca ante INDECOPI");
        d.put("checklist_5", "Certificado de origen del país fabricante");
        TUPA_SEED.put("DIGEMID", d);

        // SENASA
        d = new LinkedHashMap<>();
        d.put("nombre", "SENASA");
        d.put("nombre_completo", "Servicio Nacional de Sanidad Agraria");
        d.put("permiso", "Permiso Fitosanitario / Zoosanitario de Importación");
        d.put("base_legal", "Ley N° 27322, D.Leg N° 1059");
        d.put("url_tramite", "https://servicios.senasa.gob.pe/consultaPublica/");
        d.put("url_entidad", "https://www.gob.pe/senasa");
        d.put("url_formulario", "https://www.senasa.gob.pe/senasa/descargaarchivo/2016/06/solicitud-permiso-importacion.pdf");
        d.put("complejidad", "BAJA");
        d.put("costo_tupa", "S/ 45.30 (Permiso Fitosanitario)");
        d.put("tiempo_dias", "5 días hábiles");
        d.put("checklist_1", "Certificado Fitosanitario del país de origen (original)");
        d.put("checklist_2", "Declaración de especie y variedad del producto");
        d.put("checklist_3", "Lista de empaque (packing list) detallada");
        TUPA_SEED.put("SENASA", d);

        // SUCAMEC
        d = new LinkedHashMap<>();
        d.put("nombre", "SUCAMEC");
        d.put("nombre_completo", "Superintendencia Nacional de Control de Servicios de Seguridad, Armas, Municiones y Explosivos de Uso Civil");
        d.put("permiso", "Autorización de Importación de Armas, Municiones y Explosivos");
        d.put("base_legal", "D.Leg N° 1127, Ley N° 30299");
        d.put("url_tramite", "https://www.sucamec.gob.pe/web/index.php/tramites");
        d.put("url_entidad", "https://www.sucamec.gob.pe/");
        d.put("url_formulario", "https://www.vuce.gob.pe/paginas/manuales/Manual_Uso_VUCE_Mercancias_Restringidas.pdf");
        d.put("complejidad", "ALTA");
        d.put("costo_tupa", "S/ 340.00+");
        d.put("tiempo_dias", "30-60 días");
        d.put("checklist_1", "Autorización especial del Ministerio del Interior");
        d.put("checklist_2", "Certificado de usuario final");
        d.put("checklist_3", "Documentación de empresa de seguridad habilitada por SUCAMEC");
        TUPA_SEED.put("SUCAMEC", d);

        // SANIPES
        d = new LinkedHashMap<>();
        d.put("nombre", "SANIPES");
        d.put("nombre_completo", "Organismo Nacional de Sanidad Pesquera");
        d.put("permiso", "Permiso de Importación de Recursos Pesqueros");
        d.put("base_legal", "Ley N° 30063, D.S. N° 012-2013-PRODUCE");
        d.put("url_tramite", "https://www.sanipes.gob.pe/procedimientos/index.php");
        d.put("url_entidad", "https://www.sanipes.gob.pe/");
        d.put("url_formulario", "https://www.vuce.gob.pe/paginas/manuales/Manual_Uso_VUCE_Mercancias_Restringidas.pdf");
        d.put("complejidad", "MEDIA");
        d.put("costo_tupa", "S/ 120.00 aprox.");
        d.put("tiempo_dias", "7-15 días hábiles");
        d.put("checklist_1", "Certificado sanitario del país de origen (original)");
        d.put("checklist_2", "Análisis microbiológico del producto (lab. acreditado)");
        d.put("checklist_3", "Declaración de especie pesquera");
        TUPA_SEED.put("SANIPES", d);

        // OSINERGMIN
        d = new LinkedHashMap<>();
        d.put("nombre", "OSINERGMIN");
        d.put("nombre_completo", "Organismo Supervisor de la Inversión en Energía y Minería");
        d.put("permiso", "Autorización de Importación de Hidrocarburos y Sustancias Peligrosas");
        d.put("base_legal", "Ley N° 28976, Ley del OSINERGMIN");
        d.put("url_entidad", "https://www.osinergmin.gob.pe/");
        d.put("complejidad", "ALTA");
        d.put("costo_tupa", "Consultar TUPA vigente");
        d.put("tiempo_dias", "15-30 días hábiles");
        d.put("checklist_1", "Ficha técnica del producto");
        d.put("checklist_2", "Hoja de seguridad MSDS");
        d.put("checklist_3", "Certificado de análisis del lote");
        TUPA_SEED.put("OSINERGMIN", d);

        // MINAGRI
        d = new LinkedHashMap<>();
        d.put("nombre", "MINAGRI");
        d.put("nombre_completo", "Ministerio de Agricultura y Riego");
        d.put("permiso", "Autorización de Importación de Productos Agropecuarios");
        d.put("url_entidad", "https://www.gob.pe/minagri");
        d.put("complejidad", "MEDIA");
        TUPA_SEED.put("MINAGRI", d);

        // MINAM
        d = new LinkedHashMap<>();
        d.put("nombre", "MINAM");
        d.put("nombre_completo", "Ministerio del Ambiente");
        d.put("permiso", "Autorización de Importación de Sustancias Agotadoras de la Capa de Ozono (SAO)");
        d.put("base_legal", "Ley N° 28611, Ley General del Ambiente");
        d.put("url_entidad", "https://www.gob.pe/minam");
        d.put("complejidad", "ALTA");
        d.put("checklist_1", "Declaración jurada de uso");
        d.put("checklist_2", "Ficha técnica del producto");
        TUPA_SEED.put("MINAM", d);

        // CULTURA
        d = new LinkedHashMap<>();
        d.put("nombre", "CULTURA");
        d.put("nombre_completo", "Ministerio de Cultura");
        d.put("permiso", "Autorización de Importación de Bienes Culturales");
        d.put("url_entidad", "https://www.gob.pe/cultura");
        d.put("complejidad", "MEDIA");
        TUPA_SEED.put("CULTURA", d);

        // PRODUCE
        d = new LinkedHashMap<>();
        d.put("nombre", "PRODUCE");
        d.put("nombre_completo", "Ministerio de la Producción");
        d.put("permiso", "Autorización de Importación de Productos Pesqueros Industriales");
        d.put("url_entidad", "https://www.gob.pe/produce");
        d.put("complejidad", "MEDIA");
        TUPA_SEED.put("PRODUCE", d);
    }
}
