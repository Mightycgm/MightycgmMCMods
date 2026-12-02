@echo off
setlocal
title Universal Enchants - Unlock All Incompatible Enchantments
cd /d "%~dp0"

echo ============================================================
echo   Universal Enchants - Clear All Incompatible Enchantments
echo ============================================================
echo Working directory: "%CD%"
echo.

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$root = Get-Location;" ^
  "$target = $root.Path;" ^
  "if (Test-Path (Join-Path $target 'config\universalenchants')) { $target = Join-Path $target 'config\universalenchants' }" ^
  "elseif (Test-Path (Join-Path $target 'universalenchants')) { $target = Join-Path $target 'universalenchants' }" ^
  "Write-Host ('Scanning: ' + $target);" ^
  "$files = Get-ChildItem -Path $target -Filter '*.json' -Recurse -File;" ^
  "$scanned = 0; $updated = 0; $cleared = 0; $errors = 0;" ^
  "foreach ($f in $files) {" ^
  "  $scanned++;" ^
  "  try {" ^
  "    $raw = [System.IO.File]::ReadAllText($f.FullName, [System.Text.Encoding]::UTF8);" ^
  "    $json = $raw | ConvertFrom-Json;" ^
  "    if ($null -ne $json.PSObject.Properties['incompatible']) {" ^
  "      $count = @($json.incompatible).Count;" ^
  "      if ($count -gt 0) {" ^
  "        $json.incompatible = @();" ^
  "        $out = ($json | ConvertTo-Json -Depth 10);" ^
  "        $out = $out -replace '\"incompatible\":\s*\[\s*\]', '\"incompatible\": []';" ^
  "        [System.IO.File]::WriteAllText($f.FullName, $out + [Environment]::NewLine, (New-Object System.Text.UTF8Encoding($false)));" ^
  "        $updated++; $cleared += $count;" ^
  "        Write-Host ('  [UPDATED] ' + $f.FullName.Substring($target.Length).TrimStart('\') + ' (cleared ' + $count + ')');" ^
  "      }" ^
  "    }" ^
  "  } catch {" ^
  "    $errors++;" ^
  "    Write-Warning ('  [ERROR] ' + $f.FullName + ': ' + $_.Exception.Message);" ^
  "  }" ^
  "}" ^
  "Write-Host '';" ^
  "Write-Host ('Done! Scanned: ' + $scanned + ' files | Updated: ' + $updated + ' files | Cleared entries: ' + $cleared + ' | Errors: ' + $errors);"

echo.
pause
