# Microserviços - Arquitetura Evoluída com Resiliência e Cache

Este projeto implementa uma arquitetura de microserviços evoluída com comunicação HTTP (Open Feign), Circuit Breaker (Resiliência), Cache e integração com API externa do Banco Central do Brasil (BCB).

## 🏗️ Arquitetura

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│  Product Service│    │ Currency Service│    │   Discovery     │
│   (Port: 8000)  │◄──►│   (Port: 8100)  │◄──►│   (Eureka)      │
│                 │    │                 │    │  (Port: 8761)   │
│ • Circuit Breaker│    │ • API BCB       │    │                 │
│ • Cache         │    │ • Circuit Breaker│    │                 │
│ • Fallback      │    │ • Cache         │    │                 │
└─────────────────┘    │ • Fallback      │    └─────────────────┘
                       └─────────────────┘
                                │
                                ▼
                       ┌─────────────────┐
                       │   API BCB       │
                       │ (Banco Central) │
                       └─────────────────┘
```

## 🚀 Funcionalidades Implementadas

### Currency Service (Port: 8100)
- ✅ **Integração com API BCB**: Busca cotações em tempo real do Banco Central do Brasil
- ✅ **Circuit Breaker**: Implementado com Resilience4j para resiliência
- ✅ **Fallback**: Em caso de falha na API BCB, busca no banco de dados local
- ✅ **Cache**: Implementado com Caffeine para otimizar performance
- ✅ **Algoritmo de Dias Úteis**: Busca automaticamente o último dia útil para cotações
- ✅ **Origem da Cotação**: Campo `environment` indica a origem (API BCB, Local Database, Cache)

### Product Service (Port: 8000)
- ✅ **Circuit Breaker**: Proteção contra falhas do currency-service
- ✅ **Fallback**: Retorna `convertedPrice = -1` quando currency-service está offline
- ✅ **Cache**: Armazena conversões de produtos para reduzir chamadas repetidas
- ✅ **Comunicação HTTP**: Via Open Feign com currency-service

### Discovery Service (Eureka - Port: 8761)
- ✅ **Service Discovery**: Registro e descoberta automática de serviços
- ✅ **Health Checks**: Monitoramento de saúde dos serviços

### Config Service (Port: 8888)
- ✅ **Centralized Configuration**: Configurações centralizadas para todos os serviços

### Greeting Service (Port: 9000)
- ✅ **Simple Service**: Serviço básico para demonstração

## 🛠️ Tecnologias Utilizadas

- **Spring Boot 3.5.6**
- **Spring Cloud 2025.0.0**
- **Open Feign** - Comunicação HTTP entre serviços
- **Resilience4j** - Circuit Breaker e Retry
- **Caffeine** - Cache em memória
- **Eureka** - Service Discovery
- **PostgreSQL** - Banco de dados
- **Flyway** - Migração de banco de dados
- **Jackson** - Processamento JSON

## 📋 Pré-requisitos

- Java 21+
- Maven 3.6+
- PostgreSQL 12+
- Git

## 🚀 Como Executar

### 1. Configurar Banco de Dados

```sql
-- Criar bancos de dados
CREATE DATABASE db_currency;
CREATE DATABASE db_product;

-- Usuário e senha: postgres/postgres
```

### 2. Executar os Serviços

Execute os serviços na seguinte ordem:

#### Discovery Service (Eureka)
```bash
cd discovery-service
mvn spring-boot:run
```
Acesse: http://localhost:8761

#### Config Service
```bash
cd config-service
mvn spring-boot:run
```

#### Currency Service
```bash
cd currency-service
mvn spring-boot:run
```

#### Product Service
```bash
cd product-service
mvn spring-boot:run
```

#### Greeting Service
```bash
cd greeting-service
mvn spring-boot:run
```

### 3. Testar as Funcionalidades

#### Teste de Conversão de Moeda
```bash
# Conversão USD para BRL
curl "http://localhost:8100/currency/100/USD/BRL"

# Conversão EUR para BRL
curl "http://localhost:8100/currency/50/EUR/BRL"
```

#### Teste de Produto com Conversão
```bash
# Produto 1 convertido para USD
curl "http://localhost:8000/products/1/USD"

# Produto 2 convertido para EUR
curl "http://localhost:8000/products/2/EUR"
```

## 🔧 Configurações Avançadas

### Circuit Breaker
- **Failure Rate Threshold**: 50%
- **Wait Duration**: 30 segundos
- **Sliding Window**: 10 chamadas
- **Minimum Calls**: 5 chamadas

### Cache
- **Currency Service**: 30 minutos de TTL
- **Product Service**: 15 minutos de TTL
- **Maximum Size**: 1000 entradas

### Retry
- **Max Attempts**: 3 tentativas
- **Wait Duration**: 2 segundos

## 📊 Monitoramento

### Actuator Endpoints
- **Health Check**: `/actuator/health`
- **Metrics**: `/actuator/metrics`
- **Circuit Breaker**: `/actuator/circuitbreakers`
- **Cache Stats**: `/actuator/caches`

### Eureka Dashboard
- **URL**: http://localhost:8761
- **Visualização**: Status dos serviços registrados

## 🧪 Cenários de Teste

### 1. Funcionamento Normal
- Currency service busca cotação da API BCB
- Product service converte preços normalmente
- Cache armazena resultados para próximas consultas

### 2. Falha da API BCB
- Currency service usa fallback para banco local
- Campo `environment` indica "Local Database"

### 3. Currency Service Offline
- Product service retorna `convertedPrice = -1`
- Campo `environment` indica "Currency service unavailable (fallback)"

### 4. Cache Hit
- Consultas repetidas são atendidas pelo cache
- Campo `environment` indica "Cache"

## 📝 Estrutura do Projeto

```
microservices/
├── discovery-service/          # Eureka Server
├── config-service/            # Config Server
├── currency-service/          # Serviço de Cotações
│   ├── clients/              # Clientes Feign (BCB)
│   ├── config/               # Configurações (Cache, Circuit Breaker)
│   ├── services/             # Lógica de negócio
│   └── ...
├── product-service/          # Serviço de Produtos
│   ├── clients/              # Clientes Feign (Currency)
│   ├── config/               # Configurações
│   ├── services/             # Lógica de negócio
│   └── ...
├── greeting-service/         # Serviço Simples
└── configs/                  # Configurações centralizadas
```

## 🎯 Melhorias Implementadas

### Currency Service
1. **Integração BCB**: Substituição de dados fixos por API real
2. **Resiliência**: Circuit Breaker com fallback para banco local
3. **Performance**: Cache com Caffeine para otimização
4. **Transparência**: Campo `environment` indica origem dos dados

### Product Service
1. **Resiliência**: Circuit Breaker para comunicação com currency-service
2. **Fallback**: Valor -1 quando currency-service está indisponível
3. **Performance**: Cache para conversões de produtos
4. **Eficiência**: Redução de chamadas desnecessárias

## 🔍 Logs e Debugging

Os serviços incluem logs detalhados para:
- Tentativas de chamada à API BCB
- Ativação de fallbacks
- Hits/misses do cache
- Estados do Circuit Breaker

## 📈 Próximos Passos

- [ ] Implementar métricas com Micrometer
- [ ] Adicionar tracing distribuído com Sleuth
- [ ] Implementar rate limiting
- [ ] Adicionar testes de integração
- [ ] Configurar CI/CD

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature
3. Commit suas mudanças
4. Push para a branch
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo LICENSE para mais detalhes.
