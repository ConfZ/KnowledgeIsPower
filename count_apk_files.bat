@echo off
setlocal enabledelayedexpansion

set "folderPath=%~1"
set "fileType=*.apk"
set /a "count=0"

for /r "%folderPath%" %%f in (%fileType%) do (
    set /a "count+=1"
)

echo Number of %fileType% files in %folderPath%: !count!

endlocal