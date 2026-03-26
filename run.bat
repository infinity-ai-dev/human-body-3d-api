@echo off
echo ========================================================
echo    LIDFE Human Body 3D API - Iniciando...
echo ========================================================
echo.

REM Verificar se o Java está instalado
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo X Java nao encontrado. Instale Java 17+ primeiro.
    pause
    exit /b 1
)

echo OK Java encontrado

REM Verificar se o Maven está instalado
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo X Maven nao encontrado. Instale Maven 3.6+ primeiro.
    pause
    exit /b 1
)

echo OK Maven encontrado

REM Criar diretórios de storage
echo.
echo Criando diretorios de storage...
mkdir "%USERPROFILE%\lidfe-3d-models\temp" 2>nul
mkdir "%USERPROFILE%\lidfe-3d-models\thumbnails" 2>nul

REM Compilar projeto
echo.
echo Compilando projeto...
call mvn clean package -DskipTests

if %errorlevel% neq 0 (
    echo X Erro ao compilar projeto
    pause
    exit /b 1
)

echo OK Compilacao concluida

REM Executar aplicação
echo.
echo Iniciando aplicacao...
echo.

java -jar target\human-body-3d-api-1.0.0.jar
pause


