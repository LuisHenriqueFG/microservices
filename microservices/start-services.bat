@echo off
echo ========================================
echo    Iniciando Microservicos
echo ========================================

echo.
echo [1/5] Iniciando Discovery Service (Eureka)...
start "Discovery Service" cmd /k "cd discovery-service && mvn spring-boot:run"
timeout /t 10 /nobreak > nul

echo.
echo [2/5] Iniciando Config Service...
start "Config Service" cmd /k "cd config-service && mvn spring-boot:run"
timeout /t 10 /nobreak > nul

echo.
echo [3/5] Iniciando Currency Service...
start "Currency Service" cmd /k "cd currency-service && mvn spring-boot:run"
timeout /t 10 /nobreak > nul

echo.
echo [4/5] Iniciando Product Service...
start "Product Service" cmd /k "cd product-service && mvn spring-boot:run"
timeout /t 10 /nobreak > nul

echo.
echo [5/5] Iniciando Greeting Service...
start "Greeting Service" cmd /k "cd greeting-service && mvn spring-boot:run"

echo.
echo ========================================
echo    Todos os servicos foram iniciados!
echo ========================================
echo.
echo Servicos disponiveis:
echo - Discovery Service: http://localhost:8761
echo - Currency Service: http://localhost:8100
echo - Product Service: http://localhost:8000
echo - Greeting Service: http://localhost:9000
echo.
echo Pressione qualquer tecla para continuar...
pause > nul
