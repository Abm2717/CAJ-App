---
name: nuevo-modulo
description: Se usa para crear un módulo nuevo de CAJ-App (un paquete nuevo en com.caj_app con su interfaz pública y sus capas).
---

# Crear un módulo nuevo

Sigue también las reglas de `AGENTS.md` (TDD, Javadoc, dependencias).

1. Crea el paquete `src/main/java/com/caj_app/<modulo>/` con su `package-info.java`,
   con un Javadoc que diga de qué se encarga el módulo.
2. Crea la interfaz pública en `<modulo>/api/`. Es lo único que usarán los otros módulos:
   no deben importar nada de `dominio`, `aplicacion` ni `infraestructura`.
3. Crea las carpetas `dominio`, `aplicacion` e `infraestructura` dentro del módulo.
4. Escribe una primera prueba en `src/test/java/com/caj_app/<modulo>/`.
   Córrela con `.\mvnw.cmd test` y comprueba que falla antes de implementar.
5. Implementa lo necesario para que la prueba pase.
6. Termina con `.\mvnw.cmd verify` (en Linux/macOS, `./mvnw verify`).
   Debe dar `BUILD SUCCESS`.
