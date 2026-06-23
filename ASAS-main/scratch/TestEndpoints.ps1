$baseUrl = "http://localhost:8082/Importease"
$session = New-Object Microsoft.PowerShell.Commands.WebRequestSession

# Helper function to print results
function Log-Result($method, $endpoint, $status, $responseStr, $auditRegistered) {
    if ($responseStr -eq $null) {
        $responseStr = ""
    }
    if ($responseStr -is [System.Byte[]]) {
        $responseStr = "[Binary/Stream Content]"
    }
    $summaryLen = [Math]::Min(120, $responseStr.Length)
    [PSCustomObject]@{
        Method = $method
        Endpoint = $endpoint
        HTTPCode = $status
        Audit = $auditRegistered
        ResponseSummary = $responseStr.Substring(0, $summaryLen)
    }
}

$results = @()

# 1. POST /api/admin/auth/login
$loginBody = @{ email = "admin@importease.local"; password = "Demo1234!" } | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/auth/login" -Method Post -Body $loginBody -ContentType "application/json" -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "POST" "/api/admin/auth/login" $res.StatusCode $res.Content "Si (Auth)"

# Extract CSRF token from cookie
$cookie = $session.Cookies.GetCookies($baseUrl) | Where-Object { $_.Name -eq "csrf_token" }
$csrfVal = if ($cookie) { $cookie.Value } else { "" }
Write-Host "Extracted CSRF Token: $csrfVal"
$headers = @{ "X-CSRF-TOKEN" = $csrfVal }

# 2. GET /api/admin/auth/me
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/auth/me" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/auth/me" $res.StatusCode $res.Content "No"

# 3. GET /api/admin/dashboard
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/dashboard" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/dashboard" $res.StatusCode $res.Content "No"

# 4. GET /api/admin/sistema/health (Public)
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/sistema/health" -Method Get -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/sistema/health" $res.StatusCode $res.Content "No"

# 5. GET /api/admin/sistema/ping (Public)
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/sistema/ping" -Method Get -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/sistema/ping" $res.StatusCode $res.Content "No"

# 6. GET /api/admin/usuarios
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/usuarios" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/usuarios" $res.StatusCode $res.Content "No"

# 7. POST /api/admin/usuarios
$newUserBody = @{
    ruc = "20000000001"
    razonSocial = "Test User Admin Created"
    email = "created.user@importease.local"
    passwordHash = "CreatedUser123!"
    perfil = "IMPORTADOR"
} | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/usuarios" -Method Post -Body $newUserBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "POST" "/api/admin/usuarios" $res.StatusCode $res.Content "Si (Log/Audit)"

# 8. PUT /api/admin/usuarios/{id} (using ID 1)
$updateUserBody = @{
    razonSocial = "Test User Modified Razon"
    ruc = "20601234567"
    email = "importador.demo@importease.local"
    perfil = "IMPORTADOR"
} | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/usuarios/1" -Method Put -Body $updateUserBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "PUT" "/api/admin/usuarios/1" $res.StatusCode $res.Content "Si (Audit)"

# 9. PATCH /api/admin/usuarios/{id}/estado (using ID 1)
$statusUserBody = @{ estado = "ACTIVA" } | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/usuarios/1/estado" -Method Patch -Body $statusUserBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "PATCH" "/api/admin/usuarios/1/estado" $res.StatusCode $res.Content "Si (Audit)"

# 10. GET /api/admin/expedientes
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/expedientes" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/expedientes" $res.StatusCode $res.Content "No"

# 11. PATCH /api/admin/expedientes/{id}/estado (using ID 101)
$statusBody = @{ estado = "COTIZACION" } | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/expedientes/101/estado" -Method Patch -Body $statusBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "PATCH" "/api/admin/expedientes/101/estado" $res.StatusCode $res.Content "Si (Audit)"

# 12. GET /api/admin/expedientes/{id}/pdf (using ID 101)
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/expedientes/101/pdf" -Method Get -WebSession $session -ErrorAction SilentlyContinue
if ($res.StatusCode -eq 200) {
    $results += Log-Result "GET" "/api/admin/expedientes/101/pdf" $res.StatusCode "[Binary PDF Content]" "No"
} else {
    $results += Log-Result "GET" "/api/admin/expedientes/101/pdf" $res.StatusCode $res.Content "No"
}

# 13. GET /api/admin/documentos
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/documentos" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/documentos" $res.StatusCode $res.Content "No"

# 14. PATCH /api/admin/documentos/{id}/aprobar (using ID 1)
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/documentos/1/aprobar" -Method Patch -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "PATCH" "/api/admin/documentos/1/aprobar" $res.StatusCode $res.Content "Si (Audit)"

# 15. PATCH /api/admin/documentos/{id}/observar (using ID 1)
$obsBody = @{ comentario = "Falta firma y RUC en la factura" } | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/documentos/1/observar" -Method Patch -Body $obsBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "PATCH" "/api/admin/documentos/1/observar" $res.StatusCode $res.Content "Si (Audit)"

# 16. PATCH /api/admin/documentos/{id}/rechazar (using ID 1)
$rejBody = @{ motivo = "Documento incorrecto o vencido" } | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/documentos/1/rechazar" -Method Patch -Body $rejBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "PATCH" "/api/admin/documentos/1/rechazar" $res.StatusCode $res.Content "Si (Audit)"

# 17. GET /api/admin/documentos/{id}/download (using ID 1)
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/documentos/1/download" -Method Get -WebSession $session -ErrorAction SilentlyContinue
if ($res.StatusCode -eq 200) {
    $results += Log-Result "GET" "/api/admin/documentos/1/download" $res.StatusCode "[Binary/Text Document Content]" "No"
} else {
    $results += Log-Result "GET" "/api/admin/documentos/1/download" $res.StatusCode $res.Content "No"
}

# 18. GET /api/admin/contenido/guias
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/contenido/guias" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/contenido/guias" $res.StatusCode $res.Content "No"

# 19. POST /api/admin/contenido/guias
$newGuideBody = @{
    titulo = "Guia de Integracion E2E"
    contenido = "Paso 1. Levantar backend\nPaso 2. Configurar base de datos\nPaso 3. Correr test"
    categoria = "Desarrollo"
    publicado = $true
    orden = 5
} | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/contenido/guias" -Method Post -Body $newGuideBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "POST" "/api/admin/contenido/guias" $res.StatusCode $res.Content "Si (Audit)"

# 20. GET /api/admin/contenido/faqs
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/contenido/faqs" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/contenido/faqs" $res.StatusCode $res.Content "No"

# 21. POST /api/admin/contenido/faqs
$newFaqBody = @{
    titulo = "Pregunta Frecuente Creada desde Script"
    contenido = "Esta es una respuesta autogenerada para validar que se refleja en la web ayuda.jsp."
    categoria = "cuenta"
    publicado = $true
    orden = 8
} | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/contenido/faqs" -Method Post -Body $newFaqBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "POST" "/api/admin/contenido/faqs" $res.StatusCode $res.Content "Si (Audit)"

# 22. GET /api/admin/contenido/glosario
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/contenido/glosario" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/contenido/glosario" $res.StatusCode $res.Content "No"

# 23. POST /api/admin/contenido/glosario
$newGlosBody = @{
    titulo = "ScriptTerm"
    contenido = "Definición creada en la prueba de integración."
    categoria = "Tributo"
    publicado = $true
    orden = 3
} | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/contenido/glosario" -Method Post -Body $newGlosBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "POST" "/api/admin/contenido/glosario" $res.StatusCode $res.Content "Si (Audit)"

# 24. GET /api/admin/auditoria
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/auditoria" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/auditoria" $res.StatusCode $res.Content "No"

# 25. GET /api/admin/reportes/exportar
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/reportes/exportar" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/reportes/exportar" $res.StatusCode $res.Content "No"

# 26. GET /api/admin/configuracion
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/configuracion" -Method Get -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "GET" "/api/admin/configuracion" $res.StatusCode $res.Content "No"

# 27. PUT /api/admin/configuracion
$confBody = @{
    correo_soporte = "soporte@importease.local"
    canal_contacto = "Mesa de Ayuda Web"
    horario_atencion = "Lunes a Viernes 8am a 6pm"
} | ConvertTo-Json
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/configuracion" -Method Put -Body $confBody -ContentType "application/json" -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "PUT" "/api/admin/configuracion" $res.StatusCode $res.Content "Si (Audit)"

# 28. POST /api/admin/auth/logout
$res = Invoke-WebRequest -Uri "$baseUrl/api/admin/auth/logout" -Method Post -Headers $headers -WebSession $session -ErrorAction SilentlyContinue
$results += Log-Result "POST" "/api/admin/auth/logout" $res.StatusCode $res.Content "Si (Auth)"

$results | Format-Table -AutoSize
