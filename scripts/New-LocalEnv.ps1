$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
if (Test-Path .env) { throw '.env already exists. Not overwriting credentials.' }
function New-Secret {
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes); [Convert]::ToBase64String($bytes) } finally { $rng.Dispose() }
}
@(
    "JWT_SECRET=$(New-Secret)"
    "AUDIT_KEY=$(New-Secret)"
    "AUTH_DB_PASSWORD=$(New-Secret)"
    "KYC_DB_PASSWORD=$(New-Secret)"
    "AUDIT_DB_PASSWORD=$(New-Secret)"
    "DEMO_PASSWORD=$(New-Secret)"
    "REVIEWER_PASSWORD=$(New-Secret)"
) | Set-Content -Encoding ascii .env
Write-Host 'Created .env. Open it locally to find the generated demo passwords. Do not share or commit it.'
