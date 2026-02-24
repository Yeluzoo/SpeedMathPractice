@echo off
chcp 65001 >nul
set "output=project_code.txt"
set "project_dir=F:\project\myapplicant"

echo Exporting project code to %output%...
echo ======================================== > "%output%"
echo ANDROID STUDIO PROJECT: TOBE             >> "%output%"
echo Export Date: %date% %time%               >> "%output%"
echo ======================================== >> "%output%"
echo. >> "%output%"

REM 导出项目配置文件
echo ======================== >> "%output%"
echo PROJECT CONFIGURATION FILES >> "%output%"
echo ======================== >> "%output%"
echo. >> "%output%"

for %%f in (
  "%project_dir%\build.gradle.kts"
  "%project_dir%\app\build.gradle.kts"
  "%project_dir%\gradle.properties"
  "%project_dir%\settings.gradle.kts"
  "%project_dir%\local.properties"
  "%project_dir%\app\proguard-rules.pro"
  "%project_dir%\gradle\wrapper\gradle-wrapper.properties"
  "%project_dir%\gradle\libs.versions.toml"
) do (
  echo ========================== >> "%output%"
  echo FILE: %%f >> "%output%"
  echo ========================== >> "%output%"
  type "%%f" >> "%output%" 2>nul
  echo. >> "%output%"
  echo. >> "%output%"
)

REM 导出AndroidManifest.xml
echo ========================== >> "%output%"
echo FILE: %project_dir%\app\src\main\AndroidManifest.xml >> "%output%"
echo ========================== >> "%output%"
type "%project_dir%\app\src\main\AndroidManifest.xml" >> "%output%"
echo. >> "%output%"
echo. >> "%output%"

REM 导出Kotlin源代码
echo ========================== >> "%output%"
echo KOTLIN SOURCE FILES >> "%output%"
echo ========================== >> "%output%"
echo. >> "%output%"

for /r "%project_dir%\app\src\main\java" %%f in (*.kt) do (
  echo ========================== >> "%output%"
  echo FILE: %%f >> "%output%"
  echo ========================== >> "%output%"
  type "%%f" >> "%output%"
  echo. >> "%output%"
  echo. >> "%output%"
)

REM 导出测试文件
echo ========================== >> "%output%"
echo TEST FILES >> "%output%"
echo ========================== >> "%output%"
echo. >> "%output%"

for /r "%project_dir%\app\src\androidTest" %%f in (*.kt) do (
  echo ========================== >> "%output%"
  echo FILE: %%f >> "%output%"
  echo ========================== >> "%output%"
  type "%%f" >> "%output%"
  echo. >> "%output%"
  echo. >> "%output%"
)

for /r "%project_dir%\app\src\test" %%f in (*.kt) do (
  echo ========================== >> "%output%"
  echo FILE: %%f >> "%output%"
  echo ========================== >> "%output%"
  type "%%f" >> "%output%"
  echo. >> "%output%"
  echo. >> "%output%"
)

echo Export completed! File saved as: %output%
pause