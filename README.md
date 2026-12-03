# Biblio JDBC L3

Application console Java 17 pour gérer une bibliothèque avec JDBC et PostgreSQL.
Le projet utilise quatre couches simples : présentation, services, DAO et base de données.

## Comment le programme fonctionne

- Le menu console (`ui`) demande les informations avec `Scanner`.
- Les services vérifient les règles (champs obligatoires, stock, limite de trois emprunts).
- Les DAO exécutent les requêtes SQL avec `PreparedStatement`; les modèles Java représentent les catégories, auteurs, livres, étudiants et emprunts.
- Pour un emprunt ou un retour, le service ouvre une transaction. Il enregistre l’emprunt ou le retour et met à jour le stock avant de valider avec `commit`. Si une étape échoue, il annule avec `rollback`.
- Les paramètres PostgreSQL viennent de `db.properties`, jamais du code source.

## Prérequis

- Java 17 ou plus récent
- Maven
- PostgreSQL 15 ou plus récent

## Installation

1. Créer une base PostgreSQL nommée `biblio_l3` et un utilisateur `biblio`.
2. Exécuter `sql/schema-postgres.sql`, puis `sql/data.sql` dans cette base.
3. Copier `src/main/resources/db.properties.example` en `src/main/resources/db.properties`, puis renseigner l’URL, l’utilisateur et le mot de passe.
4. Lancer l’application avec `mvn compile exec:java`.
5. Lancer les tests avec `mvn test`.

Le fichier `db.properties` réel n’est pas versionné. Les mots de passe doivent rester locaux.
