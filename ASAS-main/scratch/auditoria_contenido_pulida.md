# Auditoría profunda de contenido para ImportEase Aduanero
**Versión revisada y pulida**  
**Fecha:** 17 de junio de 2026

## Resumen ejecutivo
He revisado el paquete entregado como una aplicación web basada en JSP, con foco en los textos visibles de autenticación, dashboard, buscador, evaluación, expediente aduanero, observatorio HS, seguimiento y política de privacidad. El diagnóstico general es claro: el producto tiene una propuesta útil y pedagógica, pero hoy pierde confianza en cuatro frentes críticos: ortografía y codificación, consistencia de voz, precisión regulatoria y tributaria, y accesibilidad semántica.

En positivo, ya existen decisiones bien encaminadas. El dashboard organiza el proceso en etapas comprensibles, la ayuda contextual traduce conceptos complejos a lenguaje simple y varios módulos advierten cuando un dato es solo referencial o depende de credenciales externas. Esa base vale mucho. La prioridad no es rehacer la aplicación desde cero, sino depurar, ordenar y estandarizar lo que ya funciona.

Los problemas más sensibles son de confianza y riesgo. La interfaz mezcla español con inglés sin un criterio claro, arrastra tildes omitidas en títulos y preguntas clave, presenta mojibake en pantallas centrales, muestra métricas comerciales sin fuente visible y contiene inconsistencias tributarias relevantes. Además, la política de privacidad está redactada con una lógica más cercana al RGPD europeo que al marco peruano vigente y no aterriza con suficiente precisión quién es el responsable, cómo se ejercen los derechos ni qué datos se tratan y para qué.

**Conclusión ejecutiva:** el producto ya tiene valor funcional y una buena intención pedagógica, pero antes de escalarlo o publicarlo como interfaz de confianza conviene cerrar un paquete de remediación P1 centrado en corrección lingüística, codificación UTF-8, consistencia tributaria, privacidad y accesibilidad básica. Si ese paquete se ejecuta bien, la percepción de calidad puede subir de forma notable sin necesidad de rehacer toda la aplicación.

## Alcance y criterio de evaluación
El contenido auditado corresponde, por inferencia técnica, a una aplicación web de acompañamiento aduanero. El idioma base es español, aunque la interfaz mezcla segmentos en inglés. El público objetivo exacto no está documentado; sin embargo, el producto parece dirigirse a la vez a usuarios primerizos, importadores frecuentes y un tono corporativo de tipo enterprise. El canal de publicación también es parcialmente inferido: varias pantallas son privadas o transaccionales, mientras que `login.jsp` y `privacy.jsp` sí podrían funcionar como puntos de entrada públicos.

Por esa razón, las recomendaciones se presentan como adaptables cuando la prioridad dependa del carácter público o privado de cada vista. La revisión se basó en el código fuente y en el texto visible. No se auditó una instancia en ejecución con lector de pantalla, checkers de contraste, pruebas de indexación ni validación legal formal.

## Diagnóstico transversal
La plataforma muestra tres fortalezas importantes.

La primera es pedagógica: el dashboard ordena la importación en una secuencia inteligible de etapas y baja conceptos complejos a preguntas concretas, por ejemplo "¿Qué es un HS Code?" o "¿Necesito permisos?".

La segunda es de prudencia comunicacional: varios módulos sí intentan no sobrerrepresentar datos, usando expresiones como "cálculo referencial", "no lo presenta como dato oficial" o "pendiente de credenciales".

La tercera es de accesibilidad incipiente: `dashboard.jsp` incluye una skip link visible al foco, una práctica valiosa que debería replicarse en más vistas.

El problema es que esas fortalezas conviven con señales que erosionan autoridad. En una herramienta aduanera, la confianza depende tanto de la precisión lingüística como de la precisión operativa. Cuando un usuario ve "Codigo", "Que pasara con el producto?", "Quien paga el envio" o cadenas corruptas como `críticas`, la percepción ya no es la de una plataforma robusta, sino la de un prototipo no cerrado. Eso es especialmente delicado en pantallas donde se pide al usuario confiar en cálculos, permisos y decisiones.

## Hallazgos prioritarios
Para ordenar la remediación, conviene priorizar lo que más afecta comprensión, confianza, cumplimiento y accesibilidad.

| Dimensión | Hallazgo | Severidad | Acción recomendada | Prioridad |
|---|---|---:|---|---:|
| Claridad y ortografía | Faltan tildes y signos en títulos, preguntas y CTAs clave: "Codigo", "Que pasara", "Quien paga el envio", "PRE-DAM", "importacion", "Explicame". | Alta | Hacer un barrido editorial completo y fijar un glosario. | P1 |
| Codificación | Hay mojibake en una pantalla central y otros indicios de contenido mal codificado. | Alta | Normalizar UTF-8 en archivos, propiedades y pipeline de build; regrabar lo corrupto. | P1 |
| Voz e idioma | Mezcla arbitraria de español e inglés: "Enterprise Registration", "Logistics Intelligence.", "INPUT ...". | Alta | Definir una política "español primero" y traducir o justificar cada anglicismo. | P1 |
| Veracidad y confianza | Se muestran métricas fuertes sin fuente, periodo ni metodología: "98.7 %", "100 %", "24h", "+12,450". | Alta | Retirar los KPIs hasta documentarlos o reescribirlos con fuente visible. | P1 |
| Exactitud factual | Inconsistencia tributaria entre módulos: una vista muestra IGV 16 % + IPM 2 %, otra IGV 18 % + IPM 2.4 %. | Alta | Unificar el motor, la fórmula visible y el copy; publicar fecha de actualización. | P1 |
| Citas y fuentes | Aparecen etiquetas como "Fuente oficial" o "Fuente confirmada" sin metodología ni trazabilidad suficiente. | Alta | Estandarizar fuente, fecha/hora, estado del dato y fallback explícito. | P1 |
| Privacidad y cumplimiento | La política no identifica con suficiente precisión al responsable ni aterriza bien el ejercicio de derechos. | Alta | Reescribir la política en clave peruana: responsable, finalidades, destinatarios, conservación y ARCO. | P1 |
| Accesibilidad semántica | Hay etiquetas visuales sin asociación programática suficiente, headings irregulares y algunos botones sin nombre accesible. | Alta | Añadir `for/id`, `fieldset/legend`, jerarquía de headings y QA con lector de pantalla. | P1 |
| Movimiento y foco | Las pantallas de autenticación priorizan animación y ornamento sobre la tarea principal. | Media | Respetar `prefers-reduced-motion` y simplificar la decoración animada. | P2 |
| Estructura de contenido | Algunas pantallas concentran demasiadas acciones y conceptos técnicos sin progresión suficiente. | Media | Reordenar por objetivos del usuario y usar divulgación progresiva. | P2 |
| SEO y legibilidad | Los `title`, `h1` y `meta description` no están alineados de forma consistente en vistas públicas. | Media | Corregir metadatos y canonical en páginas indexables. | P2 |
| Diseño visual | Login y registro priorizan ornamento y KPIs sobre la acción principal. | Media | Simplificar hero, reducir métricas decorativas y enfatizar la propuesta de valor. | P3 |

## Reescrituras prioritarias
Las siguientes propuestas corrigen ortografía, tono y claridad sin cambiar la intención del mensaje.

| Evidencia | Original | Propuesta |
|---|---|---|
| `registro.jsp:12` | `ImportEase - Enterprise Registration` | `ImportEase - Registro de empresa importadora` |
| `login.jsp:102-105` | `Logistics Intelligence.` | `Inteligencia logística para tu primera importación` |
| `login.jsp:227` | `INPUT ...` | `Escribe el código` |
| `buscador.jsp:22,38` | `Codigo de producto` | `Código de producto` |
| `expediente-aduanero.jsp:19,34` | `Revision final` | `Revisión final` |
| `expediente-aduanero.jsp:113` | `Que pasara con el producto?` | `¿Qué pasará con el producto?` |
| `expediente-aduanero.jsp:115` | `Explicame la decision` | `Explícame la decisión` |
| `expediente-aduanero.jsp:119-120` | `Se queda en Peru / Se vendera o usara aqui` | `Se queda en Perú / Se venderá o usará aquí` |
| `observatorio-hs.jsp:97` | `Top paises proveedores` | `Principales países proveedores` |
| `observatorio-hs.jsp:125` | `El observatorio conectara tu busqueda HS...` | `El observatorio conectará tu búsqueda HS con datos comerciales y mostrará de forma explícita si el origen es oficial, referencial o pendiente de credenciales.` |
| `buscador.jsp:369` | `Hola. Escribeme que producto deseas importar...` | `Hola. Escríbeme qué producto deseas importar en lenguaje natural. Te ayudaré a identificar un código probable, los impuestos referenciales y los permisos que podrían aplicar.` |
| `privacy.jsp:69-79` | `Tienes derecho a: ... derecho al olvido, limitar el tratamiento, portabilidad...` | `Puedes ejercer tus derechos ARCO: acceso, rectificación, cancelación y oposición. Para hacerlo, escríbenos por el canal formal, indicando tu identidad, el derecho que deseas ejercer y la información necesaria para ubicar tus datos.` |
| `buscador.jsp:133` | `Última verificación: Hoy, 10:35 a.m.` | `Última verificación: 17 de junio de 2026, 10:35 a. m. (fuente: SUNAT / catálogo interno / revisión manual)` |
| `incoterms-lab.jsp:12,36` | `Quien paga el envio` | `Quién paga el envío` |

## Criterios normativos que conviene reflejar mejor
Para no dejar dudas sobre el sustento del informe, hay dos puntos que vale la pena anclar con fuentes oficiales:

- Para importación, SUNAT mantiene como regla general IGV 16 % e IPM 2 %.
- La Autoridad Nacional de Protección de Datos Personales (ANPD) centraliza los derechos ARCO y el Reglamento de la Ley N.° 29733 fue aprobado por el D.S. N.° 016-2024-JUS, con entrada en vigencia el 31 de marzo de 2025.

Eso significa que cualquier pantalla que muestre tasas diferentes sin explicar un caso especial debería corregirse, y que la política de privacidad debe hablar el idioma normativo peruano con precisión, no con fórmulas genéricas importadas de otro marco legal.

## Plan de acción recomendado
La ruta óptima no es corregir primero lo visualmente bonito, sino lo que más reduce riesgo y aumenta confianza en menos tiempo.

1. Corregir ortografía, signos y mojibake en toda la interfaz.
2. Unificar el motor tributario y la capa de fuentes.
3. Reescribir la política de privacidad con enfoque peruano y operacional.
4. Asociar labels, headings, botones y foco contextual.
5. Definir una política de idioma: español por defecto, anglicismos solo si están justificados.
6. Introducir una capa estándar para fuente, fecha, nivel de confianza y estado del dato.
7. Reducir animación decorativa y respetar `prefers-reduced-motion`.
8. Revisar `title`, `h1`, `meta description` y `canonical` en páginas públicas.
9. Hacer QA editorial, tributario, legal, accesible y SEO antes de publicar.

## Checklist mínimo
- Crear un glosario maestro con términos aprobados: HS, partida arancelaria, subpartida, VUCE, DAM/PRE-DAM, percepción, tributos, courier, importación personal y comercial.
- Ejecutar una pasada completa de tildes, signos y mayúsculas en títulos, botones, tabs, ayudas, placeholders y mensajes.
- Corregir los archivos con mojibake y fijar una verificación de UTF-8 en el pipeline.
- Eliminar o documentar con fuente visible todos los KPIs sin metodología.
- Unificar en una sola fuente la lógica tributaria y publicar la fecha de actualización.
- Reescribir la política de privacidad con identificación del responsable, finalidad, base jurídica, destinatarios, conservación, transferencias y derechos ARCO.
- Asociar todos los labels con sus controles mediante `for/id` o estructuras equivalentes.
- Asegurar al menos un `h1` claro por pantalla y una jerarquía de headings consistente.
- Implementar nombres accesibles en botones iconográficos, modales y estados dinámicos.
- Simplificar la animación decorativa en login y registro.
- Definir segmentos de experiencia por perfil de usuario: principiante, intermedio y frecuente.

## Fuentes de referencia normativas
- [SUNAT - Tributos que gravan la importación](https://www.sunat.gob.pe/orientacionaduanera/pagosgarantias/index.html)
- [ANPD - Derechos ARCO](https://www.gob.pe/institucion/anpd/tema/derechos-arco)
- [ANPD - Nuevo Reglamento de Protección de Datos Personales](https://www.gob.pe/institucion/anpd/campa%C3%B1as/128319-nuevo-reglamento-de-proteccion-de-datos-personales)
- [ANPD - D. S. N.° 016-2024-JUS](https://www.gob.pe/institucion/anpd/normas-legales/6554453-n-016-2024-jus)

## Cierre
Si tuviera que resumir la prioridad máxima en una sola frase, sería esta: primero corregir lo que hoy pone en duda la autoridad del producto; después optimizar lo que mejora descubrimiento y sofisticación. En una herramienta que promete guía aduanera, la confianza no se gana con más funciones, sino con lenguaje impecable, cifras trazables, semántica accesible y criterios regulatorios consistentes.
