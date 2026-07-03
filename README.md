# etl-off

**Mathis Bianic**  
M2 Sup de Vinci — module Optimisation Backend

Import du fichier Open Food Facts (Spring Batch + JPA) et API REST pour consulter les produits.

## Prérequis

- Java 21 (Virtual Threads)
- Maven 3.9+ ou `mvnw` fourni

## Lancer le projet

```powershell
.\run-etl.ps1    # import CSV
.\run-api.ps1    # API REST sur http://localhost:8080
```

Si tu démarres seulement l'API, lance l'import ensuite :

```powershell
curl.exe -X POST http://localhost:8080/admin/etl/run
```

Import en ligne de commande :

```bash
./mvnw spring-boot:run -DskipTests -Dspring-boot.run.arguments="--etl.run=true"
```

## Performances

Sur ma machine : **~4 s** pour importer les 13 432 lignes (record du sujet : 3 min 45).

Optimisations :

- 8 partitions Spring Batch + Virtual Threads
- Préchargement des références avant l'import (évite les FK en parallèle)
- Index byte sur le CSV pour seek direct
- **Spring Cache** (`@Cacheable`) sur les références dans `ReferenceDataService`
- Hibernate `batch_size: 500`

À la fin de l'import, le listener loggue : durée, nb lignes, mémoire JVM et threads actifs.

## API REST

| Méthode | Endpoint |
|---------|----------|
| GET | `/products/top-by-brand?brand=X&limit=N` |
| GET | `/products/top-by-category?category=X&limit=N` |
| GET | `/products/top-by-brand-category?brand=X&category=Y&limit=N` |
| GET | `/ingredients/top?limit=N` |
| GET | `/allergens/top?limit=N` |
| GET | `/additives/top?limit=N` |

Tri des produits : Nutri-Score (A → F), puis énergie croissante.

## Conception

Diagramme de classes + MLD dans [`conception/`](conception/).

## Tests

```bash
./mvnw test
```

## GitHub

Dépôt partagé avec le prof (`ssy-sdv`).

## Galères

- FK en parallèle → step `preloadReferencesStep`
- Chaque partition relisait tout le CSV → `CsvLineIndex` + `seek`
- Port 8080 occupé → `run-api.ps1` libère le port avant démarrage
