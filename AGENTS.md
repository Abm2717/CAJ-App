# AGENTS.md

## Comandos
En Windows usa `.\mvnw.cmd`; en Linux/macOS, `./mvnw`.
- Probar: `.\mvnw.cmd test`
- Verificar (pruebas, empaquetado y cobertura en `target/site/jacoco/`): `.\mvnw.cmd verify`
- Arrancar: `.\mvnw.cmd spring-boot:test-run` (con `spring-boot:run` faltan los esquemas y la API falla)

## Arquitectura
Módulos en `src/main/java/com/caj_app/`, cada uno con su propio esquema de base de datos:
- `cuentas`: clientes, cuentas, saldos y movimientos. Expone `cuentas.api` (`ConsultaCuentas`, `OperacionesCuenta`).
- `cajero`: efectivo y bitácora. Expone `cajero.api` (`EfectivoCajero`, `Bitacora`).
- `retiros`: retiro de efectivo. Su entrada es REST (`/api/retiros`) y usa el puerto `Dispensador`.

Comunicación: llamadas Java en el mismo proceso. `retiros` usa solo `cuentas.api` y `cajero.api`; `cuentas` y `cajero` no dependen de `retiros`.
Entre módulos no hay llaves foráneas, solo UUID. `config/ConfiguracionAplicacion` crea y conecta los servicios.

## Reglas
- TDD: antes de cambiar el comportamiento, escribe una prueba y comprueba que falla; después implementa.
- No cambies ni borres pruebas para que pasen.
- Ejecuta `.\mvnw.cmd verify` antes de terminar; debe dar `BUILD SUCCESS`.
- No agregues dependencias ni plugins al `pom.xml` sin preguntar.
- Todo tipo, constructor y método público nuevo o modificado lleva Javadoc.

## Ramas
- `main` es producción y `develop` es integración. Nunca trabajes directo en ninguna de las dos.
- Antes de cambiar código, crea desde `develop` una rama `feature/`, `bugfix/`, `chore/` o `refactor/`, según corresponda; `hotfix/` sale de `main`.
- Usa un nombre corto, en minúsculas y con guiones; por ejemplo, `feature/frontend-retiros`.
- Al terminar, corre `.\mvnw.cmd verify`, haz commit en la rama y propón el título del pull request.
