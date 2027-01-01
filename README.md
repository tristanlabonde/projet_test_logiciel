# Projet de test logiciel

Application Java en ligne de commande pour rechercher des forfaits de voyage
à partir des données de trajets, d'hôtels et d'activités.

## Prérequis

- JDK 17
- Maven

## Lancer l'application

Depuis le dossier du module Maven :

```bash
cd testlogiciel
mvn compile exec:java -Dexec.mainClass=com.test_logiciel.App
```

L'application pose les questions dans le terminal. Les modes et classements
acceptent les valeurs indiquées dans les choix (sans distinction de casse).
Pour les montants, le séparateur décimal peut être un point ou une virgule.

| Saisie | Exemple | Valeur vide |
| --- | --- | --- |
| Ville de départ et destination | `Bordeaux`, `Paris` | Obligatoire |
| Date de départ | `2027-03-15` | Obligatoire, format `AAAA-MM-JJ` |
| Nombre de nuits | `3` | Obligatoire |
| Budget maximal | `500` | Obligatoire |
| Transport | `TRAIN` ou `AVION` | Recherche les deux modes |
| Classement transport | `PRICE` ou `DURATION` | Obligatoire |
| Note minimale de l'hôtel | `4` | Pas de note minimale |
| Classement hôtel | `PRICE` ou `NOTE` | Obligatoire |
| Catégories d'activités | `SPORT,MUSIQUE` | Toutes les catégories |
| Distance maximale en km | `25` | Pas de limite de distance |
| Priorité globale | `TRANSPORT` ou `HOTEL` | `TRANSPORT` |

Les catégories disponibles sont `EXPOSITION`, `SPORT` et `MUSIQUE`.
Les forfaits trouvés sont affichés par ordre de préférence, avec les trajets,
l'hôtel, les activités retenues et le prix total. En l'absence de résultat,
l'application affiche la raison correspondante.

Les données sont lues depuis `testlogiciel/data/trips.json`,
`testlogiciel/data/hotels.json` et `testlogiciel/data/activities.json`.
Lancez l'application depuis le dossier `testlogiciel` pour que ces chemins
relatifs soient résolus correctement.

Le géocodage est utilisé uniquement lorsqu'une distance maximale est saisie.
Dans ce cas, définissez la clé geocode.maps dans l'environnement avant de
lancer l'application :

```bash
export GEOCODE_MAPS_API_KEY="votre_cle"
mvn compile exec:java -Dexec.mainClass=com.test_logiciel.App
```

Sans distance maximale, aucune clé ni connexion au service de géocodage n'est
nécessaire.

## Tests

Exécutez ces commandes depuis le dossier `testlogiciel` :

Lancer toute la suite de tests :

```bash
mvn test
```

Lancer les tests d'intégration (`*IT`) :

```bash
mvn integration-test
```

Pour que Maven vérifie également le résultat des tests d'intégration et échoue
en cas d'échec, exécutez le cycle complet :

```bash
mvn verify
```

Générer le rapport de couverture JaCoCo :

```bash
mvn clean test
```

Le rapport HTML est créé dans `target/site/jacoco/index.html`.

Lancer PIT pour mesurer la couverture par mutation :

```bash
mvn clean test-compile org.pitest:pitest-maven:mutationCoverage
```

Le rapport HTML PIT est créé dans `target/pit-reports/index.html`.
