@echo off
echo ========================================
echo    Testando Microservicos
echo ========================================

echo.
echo Aguardando servicos ficarem prontos...
timeout /t 30 /nobreak > nul

echo.
echo ========================================
echo    Teste 1: Conversao de Moeda (USD -> BRL)
echo ========================================
curl "http://localhost:8100/currency/100/USD/BRL"
echo.
echo.

echo ========================================
echo    Teste 2: Conversao de Moeda (EUR -> BRL)
echo ========================================
curl "http://localhost:8100/currency/50/EUR/BRL"
echo.
echo.

echo ========================================
echo    Teste 3: Produto com Conversao (ID: 1 -> USD)
echo ========================================
curl "http://localhost:8000/products/1/USD"
echo.
echo.

echo ========================================
echo    Teste 4: Produto com Conversao (ID: 2 -> EUR)
echo ========================================
curl "http://localhost:8000/products/2/EUR"
echo.
echo.

echo ========================================
echo    Teste 5: Teste de Cache (mesma consulta)
echo ========================================
echo Primeira consulta:
curl "http://localhost:8100/currency/200/USD/BRL"
echo.
echo Segunda consulta (deve vir do cache):
curl "http://localhost:8100/currency/200/USD/BRL"
echo.
echo.

echo ========================================
echo    Teste 6: Health Check dos Servicos
echo ========================================
echo Currency Service Health:
curl "http://localhost:8100/actuator/health"
echo.
echo.
echo Product Service Health:
curl "http://localhost:8000/actuator/health"
echo.
echo.

echo ========================================
echo    Testes Concluidos!
echo ========================================
echo.
echo Verifique os resultados acima para confirmar:
echo - Conversoes de moeda funcionando
echo - Produtos com conversao funcionando
echo - Cache funcionando (segunda consulta mais rapida)
echo - Health checks retornando UP
echo.
pause
