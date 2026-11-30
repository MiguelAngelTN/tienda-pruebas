# Tienda – Pruebas automatizadas

Esto es un proyecto pequeño para practicar cómo se automatizan las pruebas de una aplicación y cómo se lleva a producción de forma segura.

## Qué hay aquí

- Una app Java 17 que calcula el precio de un producto aplicando descuento e IVA (19%).
- Pruebas automáticas de tres tipos: unitarias, de integración y de aceptación (con navegador).
- Pipelines en GitHub Actions que compilan, prueban y despliegan la app.

## Por qué así

La idea es seguir la "pirámide de pruebas": muchas pruebas rápidas abajo (lógica de negocio), unas pocas más lentas arriba (interfaz con navegador). Así el equipo obtiene feedback rápido sin sacrificar calidad.

## Cómo ejecutarlo

Necesitas Java 17 y Maven instalados.

```bash
# Pruebas unitarias (rápidas)
mvn test

# Pruebas de integración (arranca un servidor real)
mvn verify

# Generar el archivo ejecutable
mvn -DskipTests package

# Levantar la app localmente en el puerto 8081
PORT=8081 java -jar target/tienda-pruebas-1.0.0.jar

# Pruebas de aceptación (abre Chrome en modo headless)
mvn verify -Pacceptance -Dapp.url=http://localhost:8081
```

## Cómo está organizado el código de ramas

- `main`: la versión estable, la que se considera "producción".
- `develop`: donde se integra el trabajo en curso.
- `feature/*`: una rama por cada funcionalidad nueva.
- `release/*`: cuando se prepara una versión para entregar.

## Los pipelines

Hay dos pipelines configurados en GitHub Actions:

1. **CI** (`.github/workflows/ci.yml`): compila el proyecto y corre las pruebas de integración y unitarias. Se dispara en cada push o pull request.
2. **Despliegue** (`.github/workflows/deploy.yml`): cuando el CI pasa, despliega la app en un ambiente de prueba usando Blue/Green. Si algo sale mal, hace rollback automático.

## Para probar el rollback

En GitHub, ve a *Actions → Deployment Pipeline → Run workflow* y marca la casilla `simulate_failure`. El pipeline simulará un fallo y mostrará cómo se revierte el cambio sin interrumpir el servicio.

## Evidencias

- Pipeline de CI exitoso: [acciones/runs/46519846038](https://github.com/MiguelAngelTN/tienda-pruebas/actions/runs/46519846038)
- Despliegue Blue/Green exitoso: [acciones/runs/46520154687](https://github.com/MiguelAngelTN/tienda-pruebas/actions/runs/46520154687)
- Rollback demostrado: [acciones/runs/46520558495](https://github.com/MiguelAngelTN/tienda-pruebas/actions/runs/46520558495)

---

Hecho por Miguel Toledo como parte del examen final de Automatización de Pruebas.
