# Tests unitaires

## Récapitulatif

| Classe | Méthodes de test | Cas de test (paramétrages inclus) |
|---|---:|---:|
| ActivityTest | 7 | 19 |
| HotelTest | 7 | 27 |
| TripTest | 13 | 25 |
| JourneyTest | 17 | 24 |
| TravelPackageTest | 14 | 17 |
| TripRequestTest | 9 | 26 |
| UserPreferencesTest | 17 | 32 |
| SearchCriteriaTest | 3 | 3 |
| SearchResultTest | 14 | 17 |
| ActivitySelectionTest | 12 | 15 |
| CoordinatesTest | 5 | 21 |
| DefaultConnectionTimePolicyTest | 4 | 11 |
| HotelFinderTest | 7 | 7 |
| DefaultPackageRankerTest | 18 | 26 |
| GeocodeMapsServiceTest | 11 | 36 |
| JsonHotelRepositoryTest | 14 | 32 |
| JsonActivityRepositoryTest | 17 | 46 |
| JsonTripRepositoryTest | 17 | 36 |
| ActivitySelectorTest | 12 | 12 |
| TripPlannerTest | 18 | 18 |
| JourneyFinderTest | 3 | 3 |

## ActivityTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withValidValues_shouldCreateActivity` | Toutes les données de l'activité sont valides | Création de l'activité et restitution correcte des attributs |
| `constructor_withInvalidAddress_shouldThrowException` | Adresse `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withInvalidCity_shouldThrowException` | Ville `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withNullDate_shouldThrowException` | Date `null` | IllegalArgumentException |
| `constructor_withNullCategory_shouldThrowException` | Catégorie `null` | IllegalArgumentException |
| `constructor_withValidPrice_shouldCreateActivity` | Prix : 0.0, 0.01, 50.0 | Création de l'activité et prix conservé |
| `constructor_withInvalidPrice_shouldThrowException` | Prix : -0.01, -50.0, NaN, +Infinity, -Infinity | IllegalArgumentException |

## HotelTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withValidValues_shouldCreateHotel` | Toutes les données de l'hôtel sont valides | Création de l'hôtel et restitution correcte des attributs |
| `constructor_withInvalidAddress_shouldThrowException` | Adresse `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withInvalidCity_shouldThrowException` | Ville `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withValidNote_shouldCreateHotel` | Note : 1.0, 1.01, 3.0, 4.99, 5.0 | Création de l'hôtel et note conservée |
| `constructor_withInvalidNote_shouldThrowException` | Note : 0.99, 5.01, NaN, +Infinity, -Infinity | IllegalArgumentException |
| `constructor_withValidPrice_shouldCreateHotel` | Prix par nuit : 0.0, 0.01, 80.0 | Création de l'hôtel et prix conservé |
| `constructor_withInvalidPrice_shouldThrowException` | Prix par nuit : -0.01, -50.0, NaN, +Infinity, -Infinity | IllegalArgumentException |

## TripTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withValidValues_shouldCreateTrip` | Toutes les données du trajet sont valides | Création du trajet et restitution correcte des attributs |
| `constructor_withInvalidStartCity_shouldThrowException` | Ville de départ `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withInvalidEndCity_shouldThrowException` | Ville d'arrivée `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withNullTransport_shouldThrowException` | Mode de transport `null` | IllegalArgumentException |
| `constructor_withValidPrice_shouldCreateTrip` | Prix : 0.0, 0.01, 50.0 | Création du trajet et prix conservé |
| `constructor_withInvalidPrice_shouldThrowException` | Prix : -0.01, -50.0, NaN, +Infinity, -Infinity | IllegalArgumentException |
| `constructor_withNullDeparture_shouldThrowException` | Date et heure de départ `null` | IllegalArgumentException |
| `constructor_withNullArrival_shouldThrowException` | Date et heure d'arrivée `null` | IllegalArgumentException |
| `constructor_withArrivalBeforeDeparture_shouldThrowException` | Arrivée 1 nanoseconde avant le départ | IllegalArgumentException |
| `constructor_withArrivalEqualToDeparture_shouldThrowException` | Arrivée à la même date et heure que le départ | IllegalArgumentException |
| `constructor_withArrivalJustAfterDeparture_shouldCreateTrip` | Arrivée 1 nanoseconde après le départ | Création du trajet et date d'arrivée conservée |
| `getDuration_withTwoHourTrip_shouldReturnTwoHours` | Trajet de 8 h à 10 h | Durée de 2 heures |
| `getDuration_withOvernightTrip_shouldReturnCorrectDuration` | Trajet de 23 h à 2 h le lendemain | Durée de 3 heures |

## JourneyTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withSingleTrip_shouldCreateJourney` | Voyage direct avec un trajet valide | Création du voyage contenant ce trajet |
| `constructor_withMultipleValidTrips_shouldCreateJourney` | Trois trajets cohérents, même transport et correspondances valides | Création du voyage contenant les trois trajets dans l'ordre |
| `constructor_withNullTrips_shouldThrowException` | Liste de trajets `null` | IllegalArgumentException |
| `constructor_withEmptyTrips_shouldThrowException` | Liste de trajets vide | IllegalArgumentException |
| `constructor_withNullTrip_shouldThrowException` | Liste contenant un trajet `null` | IllegalArgumentException |
| `constructor_withInconsistentCities_shouldThrowException` | Ville d'arrivée d'un trajet différente de la ville de départ du suivant | IllegalArgumentException |
| `constructor_withDifferentTransports_shouldThrowException` | Trajets utilisant des modes de transport différents | IllegalArgumentException |
| `constructor_withValidConnection_shouldCreateJourney` | Rouen : 30 et 31 min ; Paris : 60 et 61 min | Création du voyage |
| `constructor_withInsufficientConnection_shouldThrowException` | Rouen : -1, 0 et 29 min ; Paris : 45 et 59 min | IllegalArgumentException |
| `constructor_withInvalidSecondConnection_shouldThrowException` | Première correspondance valide, seconde insuffisante | IllegalArgumentException |
| `constructor_withNullPolicy_shouldThrowException` | Politique de correspondance `null` | IllegalArgumentException |
| `constructor_withNullMinimumTime_shouldThrowException` | Politique retournant un temps minimal `null` | IllegalArgumentException |
| `constructor_withNegativeMinimumTime_shouldThrowException` | Politique retournant un temps minimal de -1 min | IllegalArgumentException |
| `constructor_withMutableList_shouldMakeDefensiveCopy` | Modification de la liste d'origine après construction | Liste interne inchangée |
| `getTrips_shouldReturnUnmodifiableList` | Tentative d'ajout dans la liste retournée | UnsupportedOperationException |
| `price_withMultipleTrips_shouldReturnTotalPrice` | Trois trajets coûtant 30, 40 et 70 € | Prix total de 140 € |
| `duration_withMultipleTrips_shouldIncludeConnections` | Voyage de 8 h à 16 h avec deux correspondances | Durée totale de 8 heures |

## TravelPackageTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withValidValues_shouldCreateTravelPackage` | Aller en train, retour en avion, hôtel, 3 nuits et activités à des dates distinctes | Création du forfait et restitution correcte des attributs |
| `constructor_withNullOutboundJourney_shouldThrowException` | Voyage aller `null` | IllegalArgumentException |
| `constructor_withNullReturnJourney_shouldThrowException` | Voyage retour `null` | IllegalArgumentException |
| `constructor_withNullHotel_shouldThrowException` | Hôtel `null` | IllegalArgumentException |
| `constructor_withValidNights_shouldCreateTravelPackage` | Nombre de nuits : 0, 1, 3 | Création du forfait et nombre de nuits conservé |
| `constructor_withInvalidNights_shouldThrowException` | Nombre de nuits : -1, -10 | IllegalArgumentException |
| `constructor_withNullActivities_shouldThrowException` | Liste d'activités `null` | IllegalArgumentException |
| `constructor_withEmptyActivities_shouldCreateTravelPackage` | Liste d'activités vide | Création du forfait sans activité |
| `constructor_withNullActivity_shouldThrowException` | Liste contenant une activité `null` | IllegalArgumentException |
| `constructor_withActivitiesOnSameDate_shouldThrowException` | Deux activités différentes programmées à la même date | IllegalArgumentException |
| `constructor_withMutableActivities_shouldMakeDefensiveCopy` | Modification de la liste d'activités d'origine | Liste interne inchangée |
| `activities_shouldReturnUnmodifiableList` | Tentative de vider la liste retournée | UnsupportedOperationException |
| `totalPrice_withActivities_shouldReturnCorrectPrice` | Aller 50 €, retour 60 €, hôtel 3 × 80 €, activités 20 € et 30 € | Prix total de 400 € |
| `totalPrice_withoutActivities_shouldReturnCorrectPrice` | Aller 50 €, retour 60 €, hôtel 3 × 80 €, aucune activité | Prix total de 350 € |

## TripRequestTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withValidValues_shouldCreateTripRequest` | Toutes les données de la demande sont valides | Création de la demande et restitution correcte des attributs |
| `constructor_withInvalidOrigin_shouldThrowException` | Ville d'origine `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withInvalidDestination_shouldThrowException` | Ville de destination `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withSameOriginAndDestination_shouldThrowException` | Villes identiques, avec différences de casse ou espaces | IllegalArgumentException |
| `constructor_withNullStartDate_shouldThrowException` | Date de départ `null` | IllegalArgumentException |
| `constructor_withValidNights_shouldCreateTripRequest` | Nombre de nuits : 0, 1, 3 | Création de la demande et nombre de nuits conservé |
| `constructor_withInvalidNights_shouldThrowException` | Nombre de nuits : -1, -10 | IllegalArgumentException |
| `constructor_withValidBudget_shouldCreateTripRequest` | Budget : 0.0, 0.01, 500.0 | Création de la demande et budget conservé |
| `constructor_withInvalidBudget_shouldThrowException` | Budget : -0.01, -50.0, NaN, +Infinity, -Infinity | IllegalArgumentException |

## UserPreferencesTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withValidValues_shouldCreateUserPreferences` | Toutes les préférences sont valides, y compris la priorité de classement | Création des préférences et restitution correcte des attributs |
| `constructor_withNullTransport_shouldCreateUserPreferences` | Transport `null` | Absence de préférence de transport |
| `constructor_withNullTransportSort_shouldThrowException` | Critère de classement des transports `null` | IllegalArgumentException |
| `constructor_withNullMinNote_shouldCreateUserPreferences` | Note minimale `null` | Absence de préférence de note |
| `constructor_withValidMinNote_shouldCreateUserPreferences` | Note minimale : 1.0, 1.01, 3.0, 4.99, 5.0 | Création des préférences et note conservée |
| `constructor_withInvalidMinNote_shouldThrowException` | Note minimale : 0.99, 5.01, NaN, +Infinity, -Infinity | IllegalArgumentException |
| `constructor_withNullHotelSort_shouldThrowException` | Critère de classement des hôtels `null` | IllegalArgumentException |
| `constructor_withEmptyCategories_shouldCreateUserPreferences` | Ensemble de catégories vide | Aucune restriction de catégorie représentée par un ensemble vide |
| `constructor_withNullCategories_shouldThrowException` | Ensemble de catégories `null` | IllegalArgumentException |
| `constructor_withNullCategory_shouldThrowException` | Ensemble contenant une catégorie `null` | IllegalArgumentException |
| `constructor_withMutableCategories_shouldMakeDefensiveCopy` | Modification de l'ensemble de catégories d'origine | Ensemble interne inchangé |
| `categories_shouldReturnUnmodifiableSet` | Tentative d'ajout dans l'ensemble retourné | UnsupportedOperationException |
| `constructor_withNullMaxDistance_shouldCreateUserPreferences` | Distance maximale `null` | Absence de restriction de distance |
| `constructor_withValidMaxDistance_shouldCreateUserPreferences` | Distance maximale : 0.0, 0.01, 20.0 | Création des préférences et distance conservée |
| `constructor_withInvalidMaxDistance_shouldThrowException` | Distance maximale : -0.01, -20.0, NaN, +Infinity, -Infinity | IllegalArgumentException |
| `constructor_withValidRankingPriority_shouldCreateUserPreferences` | Priorité de classement : TRANSPORT, HOTEL | Création des préférences et priorité conservée |
| `constructor_withNullRankingPriority_shouldThrowException` | Priorité de classement `null` | IllegalArgumentException |

## SearchCriteriaTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withValidValues_shouldCreateSearchCriteria` | Demande de séjour et préférences valides | Création des critères de recherche et restitution correcte des attributs |
| `constructor_withNullRequest_shouldThrowException` | Demande de séjour `null` | IllegalArgumentException |
| `constructor_withNullPreferences_shouldThrowException` | Préférences utilisateur `null` | IllegalArgumentException |

## SearchResultTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withPackagesWithoutErrors_shouldCreateSearchResult` | Forfaits présents, aucune raison d'échec, aucune erreur | Création du résultat |
| `constructor_withPackagesAndErrors_shouldCreateSearchResult` | Forfaits présents et erreurs signalées | Création du résultat avec forfaits et erreurs |
| `constructor_withEmptyPackagesAndReason_shouldCreateSearchResult` | Aucun forfait, raison OVER_BUDGET, aucune erreur | Création du résultat vide avec sa raison |
| `constructor_withEmptyPackagesAndErrors_shouldCreateSearchResult` | Aucun forfait, raison DATA_UNAVAILABLE et erreurs | Création du résultat vide avec sa raison et ses erreurs |
| `constructor_withNullPackages_shouldThrowException` | Liste de forfaits `null` | IllegalArgumentException |
| `constructor_withNullPackage_shouldThrowException` | Liste contenant un forfait `null` | IllegalArgumentException |
| `constructor_withPackagesAndEmptyReason_shouldThrowException` | Forfaits présents et raison d'absence de forfait renseignée | IllegalArgumentException |
| `constructor_withEmptyPackagesAndNullReason_shouldThrowException` | Aucun forfait et aucune raison renseignée | IllegalArgumentException |
| `constructor_withNullErrors_shouldThrowException` | Liste d'erreurs `null` | IllegalArgumentException |
| `constructor_withInvalidError_shouldThrowException` | Message d'erreur `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withMutablePackages_shouldMakeDefensiveCopy` | Modification de la liste de forfaits d'origine | Liste interne inchangée |
| `constructor_withMutableErrors_shouldMakeDefensiveCopy` | Modification de la liste d'erreurs d'origine | Liste interne inchangée |
| `packages_shouldReturnUnmodifiableList` | Tentative de vider la liste de forfaits retournée | UnsupportedOperationException |
| `errors_shouldReturnUnmodifiableList` | Tentative de vider la liste d'erreurs retournée | UnsupportedOperationException |

## ActivitySelectionTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withActivitiesWithoutErrors_shouldCreateActivitySelection` | Activités présentes, aucune erreur | Création de la sélection |
| `constructor_withActivitiesAndErrors_shouldCreateActivitySelection` | Activités présentes et erreurs signalées | Création de la sélection avec activités et erreurs |
| `constructor_withEmptyActivitiesWithoutErrors_shouldCreateActivitySelection` | Aucune activité et aucune erreur | Création d'une sélection vide |
| `constructor_withEmptyActivitiesAndErrors_shouldCreateActivitySelection` | Aucune activité et erreurs signalées | Création d'une sélection vide avec erreurs |
| `constructor_withNullActivities_shouldThrowException` | Liste d'activités `null` | IllegalArgumentException |
| `constructor_withNullActivity_shouldThrowException` | Liste contenant une activité `null` | IllegalArgumentException |
| `constructor_withNullErrors_shouldThrowException` | Liste d'erreurs `null` | IllegalArgumentException |
| `constructor_withInvalidError_shouldThrowException` | Message d'erreur `null`, vide, espace ou tabulation | IllegalArgumentException |
| `constructor_withMutableActivities_shouldMakeDefensiveCopy` | Modification de la liste d'activités d'origine | Liste interne inchangée |
| `constructor_withMutableErrors_shouldMakeDefensiveCopy` | Modification de la liste d'erreurs d'origine | Liste interne inchangée |
| `activities_shouldReturnUnmodifiableList` | Tentative de vider la liste d'activités retournée | UnsupportedOperationException |
| `errors_shouldReturnUnmodifiableList` | Tentative de vider la liste d'erreurs retournée | UnsupportedOperationException |

## CoordinatesTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withValidValues_shouldCreateCoordinates` | Latitude et longitude valides | Création des coordonnées et restitution correcte des attributs |
| `constructor_withValidLatitude_shouldCreateCoordinates` | Latitude : -90.0, -89.99, 0.0, 89.99, 90.0 | Création des coordonnées et latitude conservée |
| `constructor_withInvalidLatitude_shouldThrowException` | Latitude : -90.01, 90.01, NaN, +Infinity, -Infinity | IllegalArgumentException |
| `constructor_withValidLongitude_shouldCreateCoordinates` | Longitude : -180.0, -179.99, 0.0, 179.99, 180.0 | Création des coordonnées et longitude conservée |
| `constructor_withInvalidLongitude_shouldThrowException` | Longitude : -180.01, 180.01, NaN, +Infinity, -Infinity | IllegalArgumentException |

## DefaultConnectionTimePolicyTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `getMinimumConnectionTime_withParis_shouldReturnOneHour` | Paris, paris, PARIS et Paris entouré d'espaces | Durée minimale de 60 minutes |
| `getMinimumConnectionTime_withRouen_shouldReturnThirtyMinutes` | Ville de Rouen | Durée minimale de 30 minutes |
| `getMinimumConnectionTime_withUnknownCity_shouldReturnDefaultDuration` | Villes absentes de la configuration : Bordeaux, Angers | Durée par défaut de 30 minutes |
| `getMinimumConnectionTime_withInvalidCity_shouldThrowException` | Ville `null`, vide, espace ou tabulation | IllegalArgumentException |

## HotelFinderTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withNullRepository_shouldThrowException` | Repository injecté `null` | NullPointerException |
| `find_withNullCriteria_shouldThrowException` | Critères de recherche `null` | NullPointerException et aucune interaction avec le repository |
| `find_withMinimumNote_shouldReturnCompatibleHotels` | Note minimale de 3.0 et hôtels notés 2.99, 3.0 et 3.01 | Seuls les hôtels notés 3.0 et 3.01 sont conservés ; recherche dans la ville de destination |
| `find_withoutMinimumNote_shouldReturnAllHotels` | Note minimale `null` | Tous les hôtels de destination sont retournés |
| `find_withNoCompatibleHotels_shouldReturnEmptyList` | Aucun hôtel ne respecte la note minimale | Liste vide |
| `find_withoutAvailableHotels_shouldReturnEmptyList` | Le repository retourne une liste vide | Liste vide |
| `find_withRepositoryError_shouldPropagateException` | Le repository lève une exception | L'exception est propagée |

## DefaultPackageRankerTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `sort_withTransportPrice_shouldSortByTotalTransportPrice` | Forfaits avec différents prix d'aller et de retour, pour les deux priorités | Classement par prix cumulé des transports croissant |
| `sort_withEqualTransportPrices_shouldSortByDuration` | Prix cumulés identiques, durées différentes, pour les deux priorités | Départage par durée croissante |
| `sort_withTransportDuration_shouldSortByTotalTransportDuration` | Forfaits avec différentes durées d'aller et de retour, pour les deux priorités | Classement par durée cumulée des transports croissante |
| `sort_withEqualTransportDurations_shouldSortByPrice` | Durées cumulées identiques, prix différents, pour les deux priorités | Départage par prix croissant |
| `sort_withHotelPrice_shouldSortByHotelPrice` | Hôtels de prix différents, pour les deux priorités | Classement par prix croissant |
| `sort_withEqualHotelPrices_shouldSortByNote` | Hôtels de même prix mais de notes différentes, pour les deux priorités | Départage par note décroissante |
| `sort_withHotelNote_shouldSortByDescendingNote` | Hôtels de notes différentes, pour les deux priorités | Classement par note décroissante |
| `sort_withEqualHotelNotes_shouldSortByPrice` | Hôtels de même note mais de prix différents, pour les deux priorités | Départage par prix croissant |
| `sort_withTransportPriority_shouldPrioritizeTransport` | Préférences de transport et d'hôtel contradictoires, priorité TRANSPORT | Le forfait favorisé par le critère du transport apparaît en premier |
| `sort_withHotelPriority_shouldPrioritizeHotel` | Préférences de transport et d'hôtel contradictoires, priorité HOTEL | Le forfait favorisé par le critère de l'hôtel apparaît en premier |
| `sort_withTransportPriority_shouldUseTransportTieBreakerBeforeHotel` | Égalité sur le critère principal du transport, critère secondaire contradictoire avec celui de l'hôtel | Le critère secondaire du transport reste prioritaire |
| `sort_withHotelPriority_shouldUseHotelTieBreakerBeforeTransport` | Égalité sur le critère principal de l'hôtel, critère secondaire contradictoire avec celui du transport | Le critère secondaire de l'hôtel reste prioritaire |
| `sort_withEmptyList_shouldReturnEmptyList` | Liste de forfaits vide | Liste vide |
| `sort_withSinglePackage_shouldReturnSamePackage` | Liste contenant un seul forfait | Liste contenant le même forfait |
| `sort_withEqualCriteria_shouldPreserveInitialOrder` | Forfaits équivalents sur tous les critères de classement | Ordre initial conservé |
| `sort_shouldNotModifyOriginalList` | Classement d'une liste mutable | Liste initiale inchangée et résultat correctement trié |
| `sort_withNullPackages_shouldThrowException` | Liste de forfaits null | NullPointerException |
| `sort_withNullCriteria_shouldThrowException` | Critères de recherche null | NullPointerException |

## HaversineServiceTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `calculateDistance_withIdenticalCoordinates_shouldReturnZero` | Coordonnées identiques à différentes latitudes et longitudes | Distance nulle |
| `calculateDistance_withKnownCoordinates_shouldReturnExpectedDistance` | Couples de coordonnées dont la distance théorique est connue | Distance correcte à une tolérance de 0.001 km |
| `calculateDistance_acrossAntimeridian_shouldReturnCorrectDistance` | Franchissement du méridien ±180°, entre les longitudes 179 et -179 | Distance d'environ 222.39 km |
| `calculateDistance_withEquivalentCoordinates_shouldReturnZero` | Coordonnées géographiquement équivalentes aux pôles ou sur le méridien ±180° | Distance nulle à une tolérance près |
| `calculateDistance_withAntipodalPoints_shouldReturnMaximumDistance` | Points diamétralement opposés sur la Terre, dont un cas sensible aux erreurs d'arrondi | Distance maximale d'environ 20 015.09 km |
| `calculateDistance_withReversedCoordinates_shouldReturnSameDistance` | Inversion des coordonnées de départ et d'arrivée | Distance positive et identique dans les deux sens |
| `calculateDistance_withNullFirstCoordinate_shouldThrowException` | Première coordonnée null | NullPointerException |
| `calculateDistance_withNullSecondCoordinate_shouldThrowException` | Seconde coordonnée null | NullPointerException |

## GeocodeMapsServiceTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `geocode_withValidCoordinates_shouldReturnCoordinates` | Réponse HTTP 200 contenant des coordonnées numériques ou textuelles | Coordonnées correctement converties et retournées |
| `geocode_withMultipleResults_shouldReturnFirstResult` | Réponse JSON contenant plusieurs résultats | Sélection du premier résultat |
| `geocode_shouldBuildCorrectHttpRequest` | Adresse contenant des espaces, accents et caractères spéciaux | Requête GET correctement construite, URL encodée, headers et timeout corrects |
| `geocode_withInvalidHttpStatus_shouldThrowException` | Codes HTTP : 400, 401, 429, 500, 503 | IllegalStateException contenant le code HTTP |
| `geocode_withInvalidResults_shouldThrowException` | Tableau vide, objet JSON, valeur null ou chaîne de caractères | IllegalStateException |
| `geocode_withInvalidFirstResult_shouldThrowException` | Premier résultat null, numérique, textuel ou tableau | IllegalStateException |
| `geocode_withInvalidCoordinates_shouldThrowException` | Coordonnées absentes, nulles, booléennes, objets, tableaux, chaînes invalides, NaN ou infinies | IllegalStateException |
| `geocode_withOutOfRangeCoordinates_shouldThrowException` | Latitude hors de [-90, 90] ou longitude hors de [-180, 180] | IllegalArgumentException |
| `geocode_withMalformedJson_shouldThrowException` | Réponse JSON syntaxiquement invalide | IllegalStateException conservant la cause |
| `geocode_withIOException_shouldThrowException` | Erreur réseau simulée | IllegalStateException conservant la cause |
| `geocode_withInterruptedException_shouldRestoreInterruptStatus` | Interruption simulée de la requête HTTP | IllegalStateException et restauration du statut d'interruption du thread |

## JsonHotelRepositoryTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withNullPath_shouldThrowException` | Chemin du fichier null | NullPointerException |
| `constructor_withNullFileReader_shouldThrowException` | Dépendance JsonFileReader null | NullPointerException |
| `findByCity_withMatchingHotels_shouldReturnOnlyMatchingHotels` | Hôtels de plusieurs villes, dont un hôtel gratuit | Seuls les hôtels de la ville demandée sont retournés avec leurs attributs corrects |
| `findByCity_withDifferentCityFormatting_shouldReturnMatchingHotels` | Différences de casse et espaces autour des noms de villes | Hôtels correspondants retournés |
| `findByCity_withUnknownCity_shouldReturnEmptyList` | Ville absente des données | Liste vide |
| `findByCity_withEmptyJsonArray_shouldReturnEmptyList` | Tableau JSON vide | Liste vide |
| `findByCity_withInvalidCity_shouldThrowException` | Ville null, vide ou composée d'espaces | IllegalArgumentException sans interaction avec JsonFileReader |
| `findByCity_withMissingFile_shouldThrowException` | Simulation d'un fichier inexistant | IllegalStateException conservant la cause |
| `findByCity_withEmptyOrMalformedFile_shouldThrowException` | Contenu vide, blanc ou JSON syntaxiquement invalide | IllegalStateException |
| `findByCity_withInvalidJsonRoot_shouldThrowException` | Racine JSON null, objet, nombre ou chaîne | IllegalStateException |
| `findByCity_withNullHotel_shouldThrowException` | Tableau contenant un hôtel null, seul ou accompagné d'un hôtel valide | IllegalStateException |
| `findByCity_withMissingProperty_shouldThrowException` | Adresse, ville, note ou prix par nuit manquant | IllegalStateException |
| `findByCity_withNullProperty_shouldThrowException` | Adresse, ville, note ou prix par nuit explicitement null | IllegalStateException |
| `findByCity_withUpdatedJson_shouldReturnUpdatedHotels` | Modification des données retournées entre deux recherches | Nouvelles données retournées et deux lectures effectuées |

## JsonActivityRepositoryTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withNullPath_shouldThrowException` | Chemin du fichier null | NullPointerException |
| `constructor_withNullFileReader_shouldThrowException` | Dépendance JsonFileReader null | NullPointerException |
| `findByCity_withMatchingActivities_shouldReturnOnlyMatchingActivities` | Activités de plusieurs villes, des trois catégories, dont une gratuite et plusieurs à la même date | Seules les activités de la ville demandée sont retournées avec leurs attributs corrects |
| `findByCity_withDifferentCityFormatting_shouldReturnMatchingActivities` | Différences de casse et espaces autour des noms de villes | Activités correspondantes retournées |
| `findByCity_withUnknownCity_shouldReturnEmptyList` | Ville absente des données | Liste vide |
| `findByCity_withEmptyJsonArray_shouldReturnEmptyList` | Tableau JSON vide | Liste vide |
| `findByCity_withInvalidCity_shouldThrowException` | Ville null, vide ou composée d'espaces | IllegalArgumentException sans interaction avec JsonFileReader |
| `findByCity_withMissingFile_shouldThrowException` | Simulation d'un fichier inexistant | IllegalStateException conservant la cause |
| `findByCity_withEmptyOrMalformedFile_shouldThrowException` | Contenu vide, blanc ou JSON syntaxiquement invalide | IllegalStateException |
| `findByCity_withInvalidJsonRoot_shouldThrowException` | Racine JSON null, objet, nombre ou chaîne | IllegalStateException |
| `findByCity_withNullActivity_shouldThrowException` | Tableau contenant une activité null, seule ou accompagnée d'une activité valide | IllegalStateException |
| `findByCity_withMissingProperty_shouldThrowException` | Adresse, ville, date, catégorie ou prix manquant | IllegalStateException |
| `findByCity_withNullProperty_shouldThrowException` | Adresse, ville, date, catégorie ou prix explicitement null | IllegalStateException |
| `findByCity_withInvalidActivity_shouldThrowException` | Adresse vide, ville blanche ou prix négatif | IllegalStateException |
| `findByCity_withInvalidDate_shouldThrowException` | Date invalide, format incorrect, jour ou mois inexistant | IllegalStateException |
| `findByCity_withInvalidCategory_shouldThrowException` | Catégorie inconnue, casse incorrecte ou catégorie numérique | IllegalStateException |
| `findByCity_withUpdatedJson_shouldReturnUpdatedActivities` | Modification des données retournées entre deux recherches | Nouvelles données retournées et deux lectures effectuées |

## JsonTripRepositoryTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_withNullPath_shouldThrowException` | Chemin du fichier null | NullPointerException |
| `constructor_withNullFileReader_shouldThrowException` | Dépendance JsonFileReader null | NullPointerException |
| `findAll_withValidTrips_shouldReturnAllTrips` | Trajets valides en TRAIN et AVION, dont un trajet gratuit | Tous les trajets sont retournés avec leurs attributs corrects |
| `findAll_withEmptyJsonArray_shouldReturnEmptyList` | Tableau JSON vide | Liste vide |
| `findAll_withEmptyOrMalformedFile_shouldThrowException` | Contenu vide, blanc ou JSON syntaxiquement invalide | IllegalStateException |
| `findAll_withInvalidJsonRoot_shouldThrowException` | Racine JSON null, objet, nombre ou chaîne | IllegalStateException |
| `findAll_withNullTrip_shouldThrowException` | Tableau contenant un trajet null, seul ou accompagné d'un trajet valide | IllegalStateException |
| `findAll_withMissingProperty_shouldThrowException` | Ville de départ manquante ou absence simultanée de la ville d'arrivée et du prix | IllegalStateException |
| `findAll_withNullProperty_shouldThrowException` | Ville de départ ou ville d'arrivée explicitement null | IllegalStateException |
| `findAll_withInvalidCities_shouldThrowException` | Ville vide, composée d'espaces ou villes identiques malgré la casse ou les espaces | IllegalStateException |
| `findAll_withInvalidPrice_shouldThrowException` | Prix : -0.01, -50.0, NaN, +Infinity, -Infinity | IllegalStateException |
| `findAll_withInvalidArrivalDateTime_shouldThrowException` | Arrivée antérieure ou égale au départ | IllegalStateException |
| `findAll_withInvalidTransport_shouldThrowException` | Transport inconnu ou casse incorrecte : BUS, train | IllegalStateException |
| `findAll_withNumericTransport_shouldThrowException` | Transport représenté par une valeur numérique : 0, 1 | IllegalStateException |
| `findAll_shouldReturnUnmodifiableList` | Tentative de modification de la liste retournée | UnsupportedOperationException |
| `findAll_withTrailingTokens_shouldThrowException` | Données JSON supplémentaires après le tableau | IllegalStateException |
| `findAll_withUpdatedJson_shouldReturnUpdatedTrips` | Modification des données retournées entre deux lectures | Nouvelles données retournées et deux lectures effectuées |

## ActivitySelectorTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_rejectsNullDependencies` | Repository, GeocodingService ou DistanceService null | NullPointerException |
| `select_rejectsNullCriteriaOrHotelBeforeReadingRepository` | Critères de recherche ou hôtel null | NullPointerException sans interaction avec les dépendances |
| `select_filtersCategoryStayDatesAndRemainingBudget` | Activités de catégories différentes, hors période de séjour ou dépassant le budget restant | Seules les activités compatibles sont sélectionnées, sans appel aux services de géolocalisation |
| `select_includesActivityAtMaximumDistanceAndReportsGeocodingFailure` | Activité à exactement 5 km, activité à 5.01 km et échec de géocodage | Activité à la distance maximale acceptée, autres activités exclues et erreur signalée |
| `select_returnsNoActivitiesWhenHotelGeocodingFails` | Échec du géocodage de l'hôtel | Liste d'activités vide et erreur signalée |
| `select_reportsMissingHotelCoordinatesWithoutTryingActivities` | Coordonnées de l'hôtel null | Liste vide et erreur signalée, sans géocoder les activités |
| `select_usesFallbackWhenHotelGeocodingExceptionHasNoMessage` | Exception de géocodage sans message | Message d'erreur par défaut : Unknown service error |
| `select_reportsMissingActivityCoordinatesAndContinues` | Coordonnées null pour une activité | Activité concernée exclue, erreur signalée et poursuite de la sélection |
| `select_reportsDistanceServiceFailureAndContinues` | Exception lors du calcul de distance d'une activité | Activité concernée exclue, erreur signalée et poursuite de la sélection |
| `select_reportsNonFiniteOrNegativeDistances` | Distances invalides : NaN, +Infinity, -1.0 | Activités exclues et trois erreurs signalées |
| `select_rejectsNegativeOrNonFiniteBudget` | Budget restant : -1, NaN, +Infinity | IllegalArgumentException |
| `select_propagatesActivityRepositoryFailure` | Exception lors de la récupération des activités | Propagation de l'exception d'origine sans appel aux services de géolocalisation |
| `select_acceptsFreeActivityWithZeroRemainingBudget` | Budget restant de 0 € et activité gratuite | Activité sélectionnée sans erreur |
| `select_excludesActivitiesFromOtherCities` | Activité située dans une autre ville et activité compatible malgré les différences de casse et d'espaces | Seule l'activité de la ville de l'hôtel est sélectionnée |
| `select_doesNotExceedCumulativeBudget` | Deux activités à 30 € chacune pour un budget de 50 € | Une seule activité sélectionnée et budget respecté |
| `select_acceptsZeroDistance` | Distance entre l'hôtel et l'activité égale à 0 km | Activité sélectionnée sans erreur |
| `select_excludesActivitiesBeforeStay` | Activité antérieure au début du séjour | Seule l'activité située pendant le séjour est sélectionnée |
| `select_keepsOnlyCheapestActivityPerDay` | Deux activités de prix différents le même jour et une activité le lendemain | Sélection de l'activité la moins chère du premier jour et de celle du lendemain |
| `select_returnsActivitiesInChronologicalOrder` | Deux activités dont l'ordre croissant des prix est inverse à l'ordre chronologique | Les activités sélectionnées sont retournées dans l'ordre chronologique |

## TripPlannerTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `constructor_rejectsNullDependencies` | JourneyFinder, HotelFinder, ActivitySelector ou PackageRanker null | NullPointerException |
| `search_rejectsNullCriteria` | Critères de recherche null | NullPointerException sans interaction avec les dépendances |
| `search_buildsAndRanksPackagesWithinTotalBudget` | Trajets, hôtel et activité compatibles avec un budget de 300 € | Création d'un forfait à 300 € et appel au service de classement |
| `search_returnsNoOutboundWhenNoOutboundJourneyExists` | Aucun itinéraire aller disponible | Liste vide et raison NO_OUTBOUND |
| `search_returnsNoReturnWhenNoReturnJourneyExists` | Aucun itinéraire retour disponible | Raison NO_RETURN |
| `search_reportsUnavailableJourneyData` | Exception lors de la recherche des trajets aller | Raison DATA_UNAVAILABLE et erreur signalée |
| `search_usesFallbackMessageWhenJourneyFailureHasNoMessage` | Exception de recherche des trajets sans message | Raison DATA_UNAVAILABLE et message d'erreur par défaut |
| `search_reportsUnavailableReturnData` | Exception lors de la recherche des trajets retour | Raison DATA_UNAVAILABLE et erreur signalée |
| `search_reportsUnavailableHotelData` | Exception lors de la recherche des hôtels | Raison DATA_UNAVAILABLE et erreur signalée |
| `search_returnsNoHotelWhenNoMatchingHotelsExist` | Aucun hôtel compatible | Raison NO_HOTEL |
| `search_keepsPackageAndReportsActivitySelectorFailure` | Exception lors de la sélection des activités | Forfait conservé sans activité et erreur signalée |
| `search_usesFallbackMessageWhenActivityFailureHasNoMessage` | Exception de sélection des activités sans message | Forfait conservé et message d'erreur par défaut |
| `search_usesFallbackMessageWhenActivityFailureMessageIsBlank` | Exception de sélection des activités avec un message blanc | Forfait conservé et message d'erreur par défaut |
| `search_reportsErrorsReturnedWithActivitySelection` | Erreurs retournées dans ActivitySelection | Forfait conservé et erreurs transmises dans SearchResult |
| `search_rejectsAnActivitySelectionThatExceedsRemainingBudget` | Activité à 21 € pour un budget restant de 20 € | IllegalStateException sans appel au service de classement |
| `search_propagatesRankingFailure` | Exception lors du classement des forfaits | Propagation de l'IllegalArgumentException |
| `search_returnsOverBudgetWhenNoCombinationFits` | Coût minimal du transport et de l'hôtel supérieur au budget | Liste vide et raison OVER_BUDGET |
| `search_usesBothTransportModesWhenNoPreferenceIsSet` | Absence de préférence de transport | Recherche des trajets aller en TRAIN et AVION |
| `search_withoutTransportPreference_shouldAllowMixedTransports` | Aller en train et retour en avion sans préférence de transport | Création d'un forfait utilisant deux modes de transport différents |
| `search_withTrainPreference_shouldRejectFlightReturn` | Préférence TRAIN, aucun retour en train mais un retour en avion disponible | Aucun forfait, raison NO_RETURN et aucune recherche de trajet en avion |
| `search_withMultipleCompatibleOptions_shouldReturnAllCombinations` | Deux allers, deux retours et deux hôtels compatibles avec le budget | Création de huit forfaits distincts et calcul correct du budget restant pour chaque sélection d'activités |
| `search_withMixedBudgetOptions_shouldReturnOnlyAffordablePackages` | Trois combinaisons coûtant 280 €, 300 € et 302 € pour un budget de 300 € | Seuls les deux forfaits respectant le budget sont retournés |

## JourneyFinderTest

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `find_returnsDirectAndValidIndirectJourneysForRequestedDateAndMode` | Trajets directs et indirects, correspondance de 30 minutes, correspondance insuffisante de 20 minutes, transport incorrect et date incorrecte | Seuls les deux itinéraires compatibles sont retournés, avec leurs trajets dans le bon ordre |
| `find_doesNotAllowCityCycles` | Trajet direct valide et itinéraire cyclique Bordeaux → Tours → Bordeaux → Paris respectant les horaires et les correspondances | Seul le trajet direct est retourné |
| `find_rejectsInvalidArguments` | Villes de départ et d'arrivée identiques malgré la casse et les espaces, ou date null | IllegalArgumentException ou NullPointerException, sans interaction avec TripRepository |

# Tests d'intégration

Contrairement aux tests unitaires ci-dessus, les tests d'intégration vérifient
la collaboration de plusieurs composants réels, sans mocks pour remplacer les
services métier. La classe `TripPlannerIT` assemble les dépôts JSON, les
chercheurs de trajets et d'hôtels, le sélecteur d'activités et le planificateur
de forfaits. Ses fichiers de données dédiés se trouvent dans
`testlogiciel/src/test/resources/integration/`.

Ces scénarios couvrent la création et le classement de forfaits, les cas où
aucun forfait ne peut être créé (trajet aller ou retour absent, budget
insuffisant, note d'hôtel trop exigeante ou données JSON invalides), le filtrage
des activités par catégorie et budget, la recherche sans préférence de
transport, ainsi que les correspondances valides et trop courtes.
`TripPlannerIT` contient 13 scénarios, dont la vérification des quatre
combinaisons aller-retour TRAIN/AVION et du critère secondaire de classement
des hôtels. Un scénario vérifie aussi qu'une erreur de lecture des activités
est signalée sans supprimer un forfait déjà possible.

`ActivitySelectorIT` vérifie que le sélecteur choisit le maximum d'activités
possible lorsque plusieurs activités sont candidates aux mêmes dates.
`GeocodingDistanceIT` vérifie le filtrage par distance avec les vrais
`GeocodeMapsService` et `HaversineService`. Pour rendre ce test reproductible
et indépendant d'une clé ou d'une connexion externe, le service de géocodage
appelle un petit serveur HTTP local qui fournit des coordonnées de test.
La suite comprend ainsi 15 tests d'intégration répartis dans trois classes.

Les tests d'intégration vérifient la collaboration entre les composants réels de l'application à partir de fichiers JSON dédiés. Le service externe de géocodage est simulé par un serveur HTTP local afin de garantir la reproductibilité des tests.

## TripPlannerIT

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `search_buildsPackageFromJsonData` | Recherche complète à partir de fichiers JSON valides | Création d'un forfait de trois nuits avec les transports, l'hôtel et deux activités pour un prix total de 380 € |
| `search_reportsNoReturnWhenFixtureHasNoJourneyOnReturnDate` | Aucun trajet retour disponible à la date demandée | Liste vide, raison NO_RETURN |
| `search_reportsOverBudgetWhenNoPackageFits` | Budget maximal de 329 € alors que le forfait sans activité coûte 330 € | Liste vide, raison OVER_BUDGET |
| `search_reportsNoHotelWhenMinimumRatingExcludesFixtureHotel` | Note minimale de 5 excluant les hôtels disponibles | Liste vide, raison NO_HOTEL |
| `search_reportsNoOutboundWhenNoRouteStartsInRequestedCity` | Aucun trajet disponible depuis la ville de départ demandée | Liste vide, raison NO_OUTBOUND |
| `search_reportsUnavailableWhenTripJsonIsMalformed` | Fichier JSON des transports malformé | Liste vide, raison DATA_UNAVAILABLE et signalement de l'erreur |
| `search_selectsOnlyActivitiesMatchingRequestedCategory` | Préférence utilisateur limitée à la catégorie MUSIQUE | Sélection d'une seule activité de catégorie MUSIQUE et forfait à 360 € |
| `searchKeepsCheapestActivityWithinRemainingPackageBudget` | Budget restant insuffisant pour sélectionner toutes les activités | Sélection de l'activité la moins chère et forfait à 350 € |
| `searchKeepsPackageWhenActivityJsonCannotBeRead` | Fichier JSON des activités malformé, transports et hôtel disponibles | Conservation du forfait sans activité pour un prix de 330 € et signalement de l'erreur |
| `searchRanksPackagesByHotelPriceWhenTransportIsEqual` | Deux forfaits avec les mêmes transports mais des hôtels de prix différents | Classement du forfait avec l'hôtel le moins cher en premier |
| `searchUsesHotelRatingAsSecondarySortWhenPricesTie` | Deux hôtels de même prix mais de notes différentes | Classement de l'hôtel noté 4,8 avant celui noté 4,2 |
| `searchUsesBothTransportModesWhenNoPreferenceIsProvided` | Absence de préférence de transport avec des trajets en train et en avion disponibles | Création des quatre combinaisons TRAIN/TRAIN, TRAIN/AVION, AVION/TRAIN et AVION/AVION |
| `search_acceptsMinimumConnectionAndRejectsShorterConnection` | Plusieurs correspondances à Rouen dont certaines ne respectent pas le temps minimal | Seul le voyage avec une correspondance valide de 30 minutes est retenu |

## ActivitySelectorIT

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `selectsMaximumActivitiesForDistinctDatesFromSeveralOptions` | Lecture d'activités depuis un fichier JSON proposant plusieurs alternatives, avec un budget restant de 50 € | Sélection maximale de deux activités à des dates distinctes pour un coût total de 45 €, sans erreur |

## GeocodingDistanceIT

| Méthode de test | Cas testé | Résultat attendu |
|---|---|---|
| `filtersActivitiesUsingGeocodingAndCalculatedDistance` | Géocodage des adresses via un serveur HTTP local, calcul réel des distances avec Haversine et distance maximale de 5 km | Seule l'activité située dans le rayon autorisé est retenue, sans erreur |

## Récapitulatif des tests d'intégration

| Classe de test | Nombre de méthodes | Nombre de cas de test |
|---|---:|---:|
| TripPlannerIT | 13 | 13 |
| ActivitySelectorIT | 1 | 1 |
| GeocodingDistanceIT | 1 | 1 |
| **Total** | **15** | **15** |
