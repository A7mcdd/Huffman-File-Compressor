@echo off
setlocal
powershell.exe -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop'; $user=[Microsoft.Win32.Registry]::CurrentUser; $user.DeleteSubKeyTree('Software\Classes\*\shell\HUFF.BZU.Compress',$false); $user.DeleteSubKeyTree('Software\Classes\SystemFileAssociations\.huff\shell\HUFF.BZU.Extract',$false)"
if errorlevel 1 exit /b 1
echo HUFF Explorer commands removed for the current user.
