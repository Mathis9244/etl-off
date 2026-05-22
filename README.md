# etl-off

Projet M2 Sup de Vinci — module Optimisation Backend.

Import du CSV Open Food Facts (Spring Batch + JPA) et petite API REST pour interroger les produits.

**Auteur :** Mathis Bianic

## Prérequis

- Java 21
- Maven 3.9+

## Lancer l'application

```bash
cd etl-off
mvn spring-boot:run
```

## Import CSV

```bash
mvn spring-boot:run -DskipTests -Dspring-boot.run.arguments="--etl.run=true"
```

Ou une fois l'app démarrée :

```bash
curl -X POST http://localhost:8080/admin/etl/run
```

Sur ma machine l'import des 13 432 lignes prend environ **3 minutes**.  
Le sujet demande de rester sous 3 min 45.

J'ai découpé le fichier en **8 partitions** Spring Batch pour paralléliser la lecture.  
Les marques / catégories / ingrédients sont chargés en base avant l'import pour éviter les erreurs de clés étrangères en multi-thread.

### Notes / galères

- Au début chaque partition relisait tout le CSV depuis le début → j'ai indexé les offsets byte pour seek direct
- Violations FK en parallèle → step de préchargement des références avant le worker
- Hibernate batch pour grouper les INSERT (`batch_size` dans `application.yml`)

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
mvn test
```

## GitHub

Dépôt `etl-off` — collaborateur : `ssy-sdv`
