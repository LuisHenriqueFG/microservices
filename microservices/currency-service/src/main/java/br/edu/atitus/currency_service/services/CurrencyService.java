package br.edu.atitus.currency_service.services;

import br.edu.atitus.currency_service.clients.BcbClient;
import br.edu.atitus.currency_service.clients.BcbResponse;
import br.edu.atitus.currency_service.entities.CurrencyEntity;
import br.edu.atitus.currency_service.repositories.CurrencyRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class CurrencyService {

    private static final Logger logger = LoggerFactory.getLogger(CurrencyService.class);
    private static final String CIRCUIT_BREAKER_NAME = "bcb-api";
    private static final String CACHE_NAME = "currency-cache";

    @Autowired
    private BcbClient bcbClient;

    @Autowired
    private CurrencyRepository currencyRepository;

    @Cacheable(value = CACHE_NAME, key = "#source + '-' + #target")
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "getCurrencyFromDatabase")
    @Retry(name = CIRCUIT_BREAKER_NAME)
    public CurrencyEntity getCurrency(String source, String target) {
        logger.info("Buscando cotação da API BCB para {} -> {}", source, target);
        
        try {
            // Busca a cotação do último dia útil
            String dataCotacao = getLastBusinessDay();
            String moedaBcb = getBcbCurrencyCode(source);
            
            BcbResponse response = bcbClient.getCotacaoMoedaDia(moedaBcb, dataCotacao);
            
            if (response.getValue() != null && !response.getValue().isEmpty()) {
                BcbResponse.BcbCotacao cotacao = response.getValue().get(0);
                double taxaConversao = cotacao.getCotacaoCompra();
                
                CurrencyEntity currency = new CurrencyEntity();
                currency.setSource(source);
                currency.setTarget(target);
                currency.setConversionRate(taxaConversao);
                currency.setEnviroment("API BCB");
                
                logger.info("Cotação obtida da API BCB: {} -> {} = {}", source, target, taxaConversao);
                return currency;
            } else {
                logger.warn("API BCB não retornou dados para {} em {}", source, dataCotacao);
                throw new RuntimeException("API BCB não retornou dados");
            }
        } catch (Exception e) {
            logger.error("Erro ao buscar cotação da API BCB: {}", e.getMessage());
            throw e;
        }
    }

    public CurrencyEntity getCurrencyFromDatabase(String source, String target, Exception ex) {
        logger.info("Fallback: Buscando cotação no banco de dados local para {} -> {}", source, target);
        
        Optional<CurrencyEntity> currencyOpt = currencyRepository.findBySourceAndTarget(source, target);
        if (currencyOpt.isPresent()) {
            CurrencyEntity currency = currencyOpt.get();
            currency.setEnviroment("Local Database");
            logger.info("Cotação obtida do banco local: {} -> {} = {}", source, target, currency.getConversionRate());
            return currency;
        } else {
            logger.error("Cotação não encontrada nem na API BCB nem no banco local para {} -> {}", source, target);
            throw new RuntimeException("Cotação não disponível para " + source + " -> " + target);
        }
    }

    private String getLastBusinessDay() {
        LocalDate today = LocalDate.now();
        LocalDate lastBusinessDay = today;
        
        // Se hoje é fim de semana, volta para sexta-feira
        while (lastBusinessDay.getDayOfWeek().getValue() > 5) {
            lastBusinessDay = lastBusinessDay.minusDays(1);
        }
        
        // Se hoje é segunda-feira, volta para sexta-feira anterior
        if (today.getDayOfWeek().getValue() == 1) {
            lastBusinessDay = today.minusDays(3);
        }
        
        return lastBusinessDay.format(DateTimeFormatter.ofPattern("MM-dd-yyyy"));
    }

    private String getBcbCurrencyCode(String currency) {
        // Mapeamento de códigos de moeda para códigos do BCB
        switch (currency.toUpperCase()) {
            case "USD": return "'USD'";
            case "EUR": return "'EUR'";
            case "GBP": return "'GBP'";
            case "JPY": return "'JPY'";
            case "CAD": return "'CAD'";
            case "AUD": return "'AUD'";
            case "CHF": return "'CHF'";
            case "CNY": return "'CNY'";
            case "ARS": return "'ARS'";
            default: return "'" + currency + "'";
        }
    }
}
