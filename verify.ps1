
param(
    [switch]$Full,
    [string]$TlcJar,
    [string]$TlcConfig
)

$ErrorActionPreference = "Stop"

Write-Host "===================================="
Write-Host " AI CODE VERIFICATION WORKFLOW"
Write-Host "===================================="

# Проверяем, что Maven доступен
$maven = Get-Command mvn -ErrorAction SilentlyContinue

if ($maven) {
    $MavenCommand = $maven.Source
} else {
    $ideaMaven = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.3.1\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"

    if (Test-Path $ideaMaven) {
        $MavenCommand = $ideaMaven
    } else {
        Write-Error "Maven не найден. Проверьте путь к Maven в IntelliJ IDEA."
        exit 1
    }
}

# Проверяем корневую папку проекта
if (-not (Test-Path "pom.xml")) {
    Write-Error "Файл pom.xml не найден. Запустите скрипт из корня проекта."
    exit 1
}

function Invoke-Check {
    param(
        [string]$Title,
        [string[]]$Arguments
    )

    Write-Host ""
    Write-Host ">>> $Title" -ForegroundColor Cyan

    & $MavenCommand @Arguments

    if ($LASTEXITCODE -ne 0) {
        Write-Error "Проверка завершилась с ошибкой: $Title"
        exit 1
    }

    Write-Host "Проверка завершена успешно: $Title" -ForegroundColor Green
}

# 1. Сборка и тестирование
# Включает JUnit и jqwik
Invoke-Check "Сборка и тестирование" @(
    "clean",
    "verify"
)

# 2. Статический анализ SpotBugs
Invoke-Check "Статический анализ SpotBugs" @(
    "spotbugs:check"
)

# 3. Анализ сторонних зависимостей
Invoke-Check "OWASP Dependency-Check" @(
    "org.owasp:dependency-check-maven:12.1.0:check"
)

# 4. Дополнительные проверки полного режима
if ($Full) {

    # 4.1. Мутационное тестирование PIT
    Invoke-Check "Мутационное тестирование PIT" @(
        "org.pitest:pitest-maven:1.17.3:mutationCoverage"
    )

    # 4.2. Формальная проверка TLA+ через TLC
    if ([string]::IsNullOrWhiteSpace($TlcJar) -or
        [string]::IsNullOrWhiteSpace($TlcConfig)) {
        Write-Error "Для полного режима необходимо указать -TlcJar и -TlcConfig."
        exit 1
    }

    if (-not (Test-Path $TlcJar)) {
        Write-Error "Не найден tla2tools.jar: $TlcJar"
        exit 1
    }

    if (-not (Test-Path $TlcConfig)) {
        Write-Error "Не найден конфигурационный файл TLC: $TlcConfig"
        exit 1
    }

    Write-Host ""
    Write-Host ">>> Формальная проверка модели TLC" -ForegroundColor Cyan

    & java -jar $TlcJar -config $TlcConfig BoundedQueue

    if ($LASTEXITCODE -ne 0) {
        Write-Error "Проверка TLC завершилась с ошибкой."
        exit 1
    }
}

Write-Host ""
Write-Host "===================================="
Write-Host " WORKFLOW COMPLETED SUCCESSFULLY"
Write-Host "====================================" -ForegroundColor Green
