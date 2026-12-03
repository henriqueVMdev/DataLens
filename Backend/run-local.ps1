$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$envFile = Join-Path $PSScriptRoot '.env'
if (-not (Test-Path -LiteralPath $envFile)) {
    throw 'Arquivo Backend/.env não encontrado. Copie .env.example para .env e preencha as variáveis.'
}

foreach ($line in Get-Content -LiteralPath $envFile) {
    $entry = $line.Trim()
    if (-not $entry -or $entry.StartsWith('#')) { continue }
    if ($entry -notmatch '^([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*)$') { continue }

    $name = $matches[1]
    $value = $matches[2].Trim()
    if ($value.Length -ge 2 -and (($value.StartsWith('"') -and $value.EndsWith('"')) -or ($value.StartsWith("'") -and $value.EndsWith("'")))) {
        $value = $value.Substring(1, $value.Length - 2)
    }
    [Environment]::SetEnvironmentVariable($name, $value, 'Process')
}

if ([string]::IsNullOrWhiteSpace($env:DB_HOST)) {
    throw 'DB_HOST não foi definido em Backend/.env.'
}
if ([string]::IsNullOrWhiteSpace($env:JWT_SEGREDO)) {
    throw 'JWT_SEGREDO não foi definido em Backend/.env.'
}

& .\mvnw.cmd spring-boot:run
exit $LASTEXITCODE
