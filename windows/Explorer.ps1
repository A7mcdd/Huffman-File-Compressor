param([Parameter(Mandatory=$true)][ValidateSet("Install","Remove")][string]$Action)
$ErrorActionPreference = "Stop"
$registry = [Microsoft.Win32.Registry]::CurrentUser
$prefix = "Software\Classes\*\shell\HUFF.BZU."
if ($Action -eq "Install") {
    $exe = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot "..\dist\HUFF\HUFF.exe")).Path
}
foreach ($mode in @("Compress","Decompress")) {
    $path = $prefix + $mode
    if ($Action -eq "Remove") {
        $registry.DeleteSubKeyTree($path, $false)
        continue
    }
    $verb = $registry.CreateSubKey($path)
    try {
        $verb.SetValue("", "$mode with HUFF")
        $verb.SetValue("Icon", ('"{0}",0' -f $exe))
        $verb.SetValue("MultiSelectModel", "Single")
        if ($mode -eq "Decompress") { $verb.SetValue("AppliesTo", 'System.FileExtension:=".huff"') }
        $command = $verb.CreateSubKey("command")
        try { $command.SetValue("", ('"{0}" --{1} "%1"' -f $exe, $mode.ToLowerInvariant())) }
        finally { $command.Close() }
    } finally { $verb.Close() }
}
Write-Host "HUFF Explorer menu operation completed."
