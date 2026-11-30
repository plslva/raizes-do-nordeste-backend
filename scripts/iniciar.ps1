Set-Location (Join-Path $PSScriptRoot '..')
if (!(Test-Path '.env')) { throw 'Copie .env.example para .env e configure os segredos' }
Get-Content '.env' | ForEach-Object {
  $linha = $_.Trim()
  if ($linha -and !$linha.StartsWith('#')) {
    $parts = $linha -split '=', 2
    if ($parts.Count -eq 2) {
      $v = $parts[1].Trim().Trim('"').Trim("'")
      Set-Item -Path "env:$($parts[0].Trim())" -Value $v
    }
  }
}
mvn spring-boot:run '-Dspring-boot.run.profiles=dev'
