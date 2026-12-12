param([switch]$Demo)

$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath (Join-Path (Join-Path $PSScriptRoot '..') 'backend')
Write-Host 'Truoc tien, hay tao database house_rental_finder trong MySQL Workbench theo README.'
$mysqlAccount = Read-Host 'Ten tai khoan MySQL (Enter de dung root)'
if ([string]::IsNullOrWhiteSpace($mysqlAccount)) { $mysqlAccount = 'root' }
$mysqlSecret = Read-Host 'Mat khau MySQL' -AsSecureString
$env:DB_USERNAME = $mysqlAccount
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $mysqlSecret).Password

if ($Demo) {
    mvn spring-boot:run '-Dspring-boot.run.profiles=demo'
} else {
    mvn spring-boot:run
}
