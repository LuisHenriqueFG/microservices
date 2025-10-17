package br.edu.atitus.product_service.services;

import br.edu.atitus.product_service.clients.CurrencyClient;
import br.edu.atitus.product_service.clients.CurrencyResponse;
import br.edu.atitus.product_service.entities.ProductEntity;
import br.edu.atitus.product_service.repositories.ProductRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    private static final String CIRCUIT_BREAKER_NAME = "currency-service";
    private static final String CACHE_NAME = "product-cache";

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CurrencyClient currencyClient;

    @Cacheable(value = CACHE_NAME, key = "#idProduct + '-' + #targetCurrency")
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "getProductWithFallback")
    @Retry(name = CIRCUIT_BREAKER_NAME)
    public ProductEntity getProductWithConversion(Long idProduct, String targetCurrency) {
        logger.info("Buscando produto {} com conversão para {}", idProduct, targetCurrency);
        
        ProductEntity product = productRepository.findById(idProduct)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        if (targetCurrency.equalsIgnoreCase(product.getCurrency())) {
            product.setConvertedPrice(product.getPrice());
            logger.info("Produto {} já está na moeda de destino {}", idProduct, targetCurrency);
        } else {
            try {
                CurrencyResponse currency = currencyClient.getCurrency(
                        product.getPrice(), 
                        product.getCurrency(), 
                        targetCurrency);
                product.setConvertedPrice(currency.getConvertedValue());
                product.setEnviroment(product.getEnviroment() + " - " + currency.getEnviroment());
                logger.info("Conversão realizada para produto {}: {} {} -> {} {}", 
                    idProduct, product.getPrice(), product.getCurrency(), 
                    currency.getConvertedValue(), targetCurrency);
            } catch (Exception e) {
                logger.error("Erro ao converter moeda para produto {}: {}", idProduct, e.getMessage());
                throw e;
            }
        }
        
        return product;
    }

    public ProductEntity getProductWithFallback(Long idProduct, String targetCurrency, Exception ex) {
        logger.warn("Fallback: Produto {} sem conversão devido a erro no currency-service: {}", idProduct, ex.getMessage());
        
        ProductEntity product = productRepository.findById(idProduct)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        // Define -1 como valor de fallback conforme especificado
        product.setConvertedPrice(-1);
        product.setEnviroment(product.getEnviroment() + " - Currency service unavailable (fallback)");
        
        logger.info("Produto {} retornado com valor -1 devido a falha no currency-service", idProduct);
        return product;
    }
}
