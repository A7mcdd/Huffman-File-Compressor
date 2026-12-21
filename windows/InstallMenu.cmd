@echo off
setlocal
cd /d "%~dp0.."
set "HUFF_EXE=%CD%\dist\HUFF\HUFF.exe"
if not exist "%HUFF_EXE%" (
 echo Run windows\Build.cmd first.
 exit /b 1
)
powershell.exe -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop'; $user=[Microsoft.Win32.Registry]::CurrentUser; $q=[string][char]34; $app=$q+$env:HUFF_EXE+$q; $file=$q+[char]37+'1'+$q; function AddMenu($key,$title,$mode) { $v=$user.CreateSubKey('Software\Classes\'+$key); try { $v.SetValue('',$title); $v.SetValue('Icon',$app+',0'); $v.SetValue('MultiSelectModel','Single'); $c=$v.CreateSubKey('command'); try {$c.SetValue('',$app+' '+$mode+' '+$file)} finally {$c.Close()} } finally {$v.Close()} }; AddMenu '*\shell\HUFF.BZU.Compress' 'Compress with HUFF' '--compress'; AddMenu 'SystemFileAssociations\.huff\shell\HUFF.BZU.Extract' 'Extract with HUFF' '--decompress'"
if errorlevel 1 exit /b 1
echo HUFF Explorer commands installed for the current user.
