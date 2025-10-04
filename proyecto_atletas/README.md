# Sistema de Monitoreo y Gestion de Atletas (Consola)

## Como compilar
- Requiere Maven y Java 17+
```
mvn -q -DskipTests package
```

## Como ejecutar
```
mvn -q -DskipTests exec:java -Dexec.mainClass=org.comite.atletas.Main
```

## Notas
- Comentarios simples en español.
- Menu reducido a lo esencial.
- Planilla mensual: ver config en `src/main/resources/config.properties`.
