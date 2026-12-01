# CaixaVerse Rewards — Active Record

Projeto Java 21 / Quarkus 4.0.1. Consulte [o roteiro completo](../../README.md) para os comandos de execução, testes e build.

## Iniciar

Com JDK 21+ e Maven 3.9.16, no diretório deste `pom.xml`:

```bash
mvn quarkus:dev
```

Dev Services usa PostgreSQL com Docker/Podman. Para um banco externo, veja o README principal. A porta HTTP padrão é 8080; rode apenas uma versão da API por vez, ou altere `QUARKUS_HTTP_PORT`. O banco do artefato empacotado desta variante usa `localhost:5433/rewards_active` no laboratório.

`GET /hello`, `POST /rewards`, `GET /rewards/{id}`, `GET /rewards?name=Caneca`. Swagger UI em `/q/swagger-ui/` no modo dev.
