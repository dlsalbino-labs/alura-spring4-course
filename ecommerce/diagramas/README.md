# Diagramas PlantUML

Esta pasta contém diagramas que documentam a arquitetura e os fluxos principais do sistema de e-commerce.

## Como visualizar

1. **VS Code**: instale a extensão [PlantUML](https://marketplace.visualstudio.com/items?itemName=jebbs.plantuml)
2. **IntelliJ/IDEA**: plugin PlantUML Integration
3. **Online**: cole o conteúdo em [plantuml.com](https://www.plantuml.com/plantuml/uml/)
4. **CLI**: `java -jar plantuml.jar *.puml` (gera PNG/SVG)

## Diagramas

| Arquivo | Tipo | Descrição |
|---------|------|-----------|
| `diagrama-arquitetura.puml` | Arquitetura | Visão geral dos componentes (App, PostgreSQL, Kafka, serviços externos, Keycloak) |
| `diagrama-classes.puml` | Classes | Estrutura detalhada de entidades, repositórios, services, controllers e clients |
| `sequencia-criar-pedido.puml` | Sequência | Fluxo completo de criação de pedido (POST /api/v1/pedidos) |
| `sequencia-integracao-frete-precificacao.puml` | Sequência | Integração com serviços de frete e precificação |
| `sequencia-autenticacao-jwt.puml` | Sequência | Fluxo de autenticação OAuth2/JWT com Keycloak |