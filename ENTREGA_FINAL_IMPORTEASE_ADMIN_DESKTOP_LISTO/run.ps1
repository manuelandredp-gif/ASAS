# Detectar Maven en el PATH del sistema
$Maven = "mvn"

# Intentar ubicar Maven de NetBeans si no está en el PATH
$NetBeansPaths = @(
  "$env:ProgramFiles\NetBeans-25\netbeans\java\maven\bin\mvn.cmd",
  "$env:ProgramFiles\Apache NetBeans\java\maven\bin\mvn.cmd"
)
foreach ($path in $NetBeansPaths) {
  if (Test-Path $path) {
    $Maven = $path
    Write-Host "Maven encontrado en: $Maven"
    break
  }
}

Write-Host "Compilando ImportEase Admin Desktop..."
& $Maven clean compile package -DskipTests
Write-Host "Iniciando aplicación..."
& $Maven javafx:run
