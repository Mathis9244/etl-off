# etl-off

> ETL & API REST autour des données **Open Food Facts**  
> Projet M2 — Sup de Vinci · Optimisation Backend

**Mathis Bianic**

---

## Présentation

Application Spring Boot qui importe un fichier CSV de **13 432 produits alimentaires** français (données Open Food Facts), nettoie les ingrédients / allergènes / additifs, les stocke en base via **Spring Batch** et **JPA**, puis les expose via une **API REST**.

**Stack :** Java 21 · Spring Boot 3.4 · Spring Batch · Spring Data JPA · H2

---

## Fonctionnalités

| Objectif | Réalisation |
|----------|-------------|
| ETL batch | Job partitionné en 8 workers parallèles |
| Nettoyage CSV | Parsing des cas 1/2/3 du sujet (caractères spéciaux, %, parenthèses) |
| Unicité des références | Catégories, marques, ingrédients, allergènes, additifs |
| Optimisation perf | Virtual Threads, Spring Cache, index byte sur le CSV, batch Hibernate |
| API REST | 6 endpoints d'analyse produits |

---

## Démarrage rapide

### Prérequis

- **Java 21**
- Maven 3.9+ (ou `mvnw` inclus)

### Import des données

```powershell
.\run-etl.ps1
```

### Lancer l'API

```powershell
.\run-api.ps1
```

L'API est disponible sur **http://localhost:8080**

Pour déclencher l'import depuis l'API :

```powershell
curl.exe -X POST http://localhost:8080/admin/etl/run
```

### Ligne de commande (sans script)

```bash
./mvnw spring-boot:run -DskipTests -Dspring-boot.run.arguments="--etl.run=true"
```

---

## Performances

| Métrique | Valeur |
|----------|--------|
| Lignes importées | 13 432 |
| Temps d'import (machine locale) | **~4 s** |
| Record à battre (sujet) | 3 min 45 |

**Optimisations mises en place :**

- **8 partitions** Spring Batch avec **Virtual Threads** (`Project Loom`)
- **Step de préchargement** des références avant l'import (évite les erreurs FK en multi-thread)
- **Index des offsets** byte (`CsvLineIndex`) pour un seek direct dans le fichier
- **Spring Cache** (`@Cacheable`) sur les entités de référence
- **Batch Hibernate** (`batch_size: 500`)

À la fin de chaque import, un log récapitule la durée, le nombre de lignes, la mémoire JVM et les threads actifs.

---

## API REST

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/products/top-by-brand?brand=X&limit=N` | Top N produits d'une marque |
| `GET` | `/products/top-by-category?category=X&limit=N` | Top N produits d'une catégorie |
| `GET` | `/products/top-by-brand-category?brand=X&category=Y&limit=N` | Top N produits marque + catégorie |
| `GET` | `/ingredients/top?limit=N` | N ingrédients les plus courants |
| `GET` | `/allergens/top?limit=N` | N allergènes les plus courants |
| `GET` | `/additives/top?limit=N` | N additifs les plus courants |

**Tri des produits :** Nutri-Score (A → F), puis énergie croissante.

**Exemple :**

```
GET http://localhost:8080/products/top-by-brand?brand=Danone&limit=5
```

---

## Architecture

```
src/main/java/fr/sdv/etloff/
├── api/          # Controllers REST
├── config/       # Batch, cache, propriétés
├── dao/          # Repositories JPA
├── domain/       # Entités métier
├── etl/          # Readers, processors, partitionnement
├── parser/       # Parsing et nettoyage CSV
└── service/      # Logique métier
```

Le dossier [`conception/`](conception/) contient le **diagramme de classes** et le **MLD**.

---

## Tests

```bash
./mvnw test
```

Tests unitaires sur le parsing CSV (cas 1/2/3) et test d'intégration sur l'API REST.

---

## Auteur

**Mathis Bianic** — M2 Sup de Vinci

Dépôt partagé avec le professeur : [`ssy-sdv`](https://github.com/ssy-sdv)

---

## Notes de développement

- Violations de clés étrangères en parallèle → ajout du step `preloadReferencesStep`
- Lectures CSV redondantes par partition → index byte + `RandomAccessFile.seek`
- Port 8080 déjà utilisé → `run-api.ps1` libère le port avant le démarrage
