# 🏗️ Microserviços - Projeto Acadêmico

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen.svg)](https://spring.io/projects/spring-boot)

Este é um projeto de microserviços desenvolvido para fins acadêmicos, demonstrando conceitos de **resiliência**, **cache** e **comunicação entre serviços**.

## 🎯 O que este projeto faz?

Imagine que você tem uma loja online e quer mostrar preços em diferentes moedas. Este projeto resolve isso com:

- **Currency Service**: Busca cotações reais do Banco Central do Brasil
- **Product Service**: Converte preços de produtos para diferentes moedas
- **Resiliência**: Se algo der errado, o sistema continua funcionando
- **Cache**: Consultas repetidas são mais rápidas

## 🚀 Como executar?

### Pré-requisitos
- Java 21
- Maven
- PostgreSQL

### Passo a passo

1. **Configure o banco de dados:**
   ```sql
   CREATE DATABASE db_currency;
   CREATE DATABASE db_product;
   ```

2. **Execute os serviços:**
   ```bash
   # Windows - Execute este arquivo
   start-services.bat
   
   # Ou manualmente, um por vez:
   cd discovery-service && mvn spring-boot:run
   cd currency-service && mvn spring-boot:run
   cd product-service && mvn spring-boot:run
   ```

3. **Teste:**
   ```bash
   # Teste automático
   test-services.bat
   
   # Ou teste manual
   curl "http://localhost:8100/currency/100/USD/BRL"
   curl "http://localhost:8000/products/1/USD"
   ```

## 🧪 Testando

### Endpoints principais:

| O que testar | URL | O que faz |
|--------------|-----|-----------|
| **Conversão de moeda** | `GET /currency/100/USD/BRL` | Converte 100 USD para BRL |
| **Produto com conversão** | `GET /products/1/USD` | Mostra produto 1 em USD |
| **Dashboard** | `http://localhost:8761` | Vê todos os serviços |

### Exemplos de teste:

```bash
# Conversão de moedas
curl "http://localhost:8100/currency/50/EUR/BRL"
curl "http://localhost:8100/currency/75/GBP/BRL"

# Produtos com conversão
curl "http://localhost:8000/products/1/EUR"
curl "http://localhost:8000/products/2/GBP"

# Teste de cache (segunda chamada é mais rápida)
curl "http://localhost:8100/currency/200/USD/BRL"
curl "http://localhost:8100/currency/200/USD/BRL"
```

## 🔧 O que acontece quando algo dá errado?

- **API do Banco Central fora do ar?** → Usa dados do banco local
- **Currency Service fora do ar?** → Product Service retorna preço -1
- **Consulta repetida?** → Resposta vem do cache (mais rápido)

## 📁 Estrutura do projeto

```
microservices/
├── discovery-service/     # Eureka - encontra os serviços
├── currency-service/      # Conversão de moedas
├── product-service/       # Produtos com conversão
├── config-service/        # Configurações centralizadas
├── greeting-service/      # Serviço simples
├── start-services.bat     # Script para iniciar tudo
└── test-services.bat      # Script para testar
```

## 🎓 Conceitos demonstrados

- **Circuit Breaker**: Protege contra falhas
- **Cache**: Acelera consultas repetidas
- **Fallback**: Plano B quando algo falha
- **Service Discovery**: Serviços se encontram automaticamente
- **API Externa**: Integração com Banco Central do Brasil

## 🚨 Problemas comuns

| Problema | Solução |
|----------|---------|
| Java não encontrado | Instale Java 21 |
| Maven não encontrado | Instale Maven |
| Erro de banco | Verifique se PostgreSQL está rodando |
| Porta ocupada | Pare outros serviços nas portas 8000, 8100, 8761 |

## 📞 Suporte

Se algo não funcionar:
1. Verifique se todos os pré-requisitos estão instalados
2. Confirme se os bancos de dados foram criados
3. Verifique se as portas estão livres
4. Consulte os logs dos serviços

---

**Desenvolvido para fins acadêmicos** 🎓

*Este projeto demonstra conceitos avançados de microserviços de forma prática e didática.*