# AGENTS.md — Convenciones del proyecto

## Control de calidad (Husky pre-commit)

Este repo usa **Husky v9** para verificar la calidad antes de cada commit.

- El hook vive en `.husky/pre-commit` y ejecuta:
  ```sh
  ./gradlew test lintDebug
  ```
- Husky redirige los hooks de git vía `git config core.hooksPath .husky/_`.
- El hook está versionado, así que todo el equipo lo hereda al clonar.
- `package.json` tiene `"prepare": "husky"` para (re)instalar el enganche en `npm install`.

### Regla para el agente

- **Antes de cada commit**: ejecutar la verificación del pre-commit
  (`./gradlew test lintDebug`) y **avisar al usuario** siempre que se lance, con su resultado.
- Si está en verde → proceder con el commit.
- Si algo falla → reportarlo al usuario antes de tocar nada.
- No usar `git commit --no-verify` salvo petición explícita.

## Build y tests

- Comando de build + tests: `./gradlew test lintDebug assembleDebug`
- Test suite: 130 tests unitarios (JUnit 4 + Mockito 5, `mockStatic` disponible).

## Convenios de código

- Mantener siempre el Javadoc existente al refactorizar.
- Solo se hace commit cuando el usuario lo pide explícitamente.
- Algunos archivos (p. ej. `activity_main.xml`, `splash_screen.xml`, clases antiguas) usan
  CRLF: editar con perl/patrones `\r?\n`; otros son LF (editores normales).