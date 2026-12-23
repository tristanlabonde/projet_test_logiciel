classDiagram
    class App {
        +main(args: String[]) void
    }
    class TripPlanner {
        +search(criteria: SearchCriteria) SearchResult
    }
    class TripRequest {
        <<record>>
        String origin
        String destination
        LocalDate startDate
        int nights
        double maxBudget
    }
    class UserPreferences {
        <<record>>
        Transports transport
        TransportSort transportSort
        Double minNote
        HotelSort hotelSort
        Set~ActivityCategories~ categories
        Double maxDistanceKm
    }
    class SearchCriteria {
        <<record>>
        TripRequest request
        UserPreferences preferences
    }
    class SearchResult {
        <<record>>
        List~TravelPackage~ packages
        EmptyReason emptyReason
        List~String~ errors
    }
    class ActivitySelection {
        <<record>>
        List~Activity~ activities
        List~String~ errors
    }

    class JourneyFinder {
        +find(origin: String, destination: String, date: LocalDate, transport: Transports) List~Journey~
    }
    class HotelFinder {
        +find(criteria: SearchCriteria) List~Hotel~
    }
    class ActivitySelector {
        +select(criteria: SearchCriteria, hotel: Hotel, remainingBudget: double) ActivitySelection
    }
    class PackageRanker {
        +sort(packages: List~TravelPackage~, criteria: SearchCriteria) List~TravelPackage~
    }

    class TripRepository {
        <<interface>>
        +findAll() List~Trip~
    }
    class HotelRepository {
        <<interface>>
        +findByCity(city: String) List~Hotel~
    }
    class ActivityRepository {
        <<interface>>
        +findByCity(city: String) List~Activity~
    }
    class PreferencesRepository {
        <<interface>>
        +findByUser(userId: String) UserPreferences
    }
    class GeocodingService {
        <<interface>>
        +geocode(postalAddress: String) Coordinates
    }
    class DistanceService {
        <<interface>>
        +calculateDistance(coord1: Coordinates, coord2: Coordinates) double
    }
    class ConnectionTimePolicy {
        <<interface>>
        +getMinimumConnectionTime(city: String) Duration
    }

    class JsonTripRepository
    class JsonHotelRepository
    class JsonActivityRepository
    class JsonPreferencesRepository
    class GeocodeMapsService
    class HaversineService
    class DefaultConnectionTimePolicy

    class TravelPackage {
        Journey outboundJourney
        Journey returnJourney
        Hotel hotel
        int nights
        List~Activity~ activities
        +totalPrice() double
    }
    class Journey {
        List~Trip~ trips
        +price() double
        +duration() Duration
    }
    class Trip {
        String startCity
        String endCity
        Transports transport
        LocalDateTime departureDateTime
        LocalDateTime arrivalDateTime
        double price
    }
    class Hotel {
        String address
        String city
        double note
        double pricePerNight
    }
    class Activity {
        String address
        String city
        LocalDate date
        ActivityCategories activityCategorie
        double price
    }
    class Coordinates {
        <<record>>
        double latitude
        double longitude
    }

    class Transports {
        <<enumeration>>
        AVION
        TRAIN
    }
    class ActivityCategories {
        <<enumeration>>
        EXPOSITION
        SPORT
        MUSIQUE
    }
    class TransportSort {
        <<enumeration>>
        PRICE
        DURATION
    }
    class HotelSort {
        <<enumeration>>
        PRICE
        NOTE
    }
    class EmptyReason {
        <<enumeration>>
        NO_OUTBOUND
        NO_RETURN
        NO_HOTEL
        OVER_BUDGET
        DATA_UNAVAILABLE
    }

    App --> TripPlanner
    App --> PreferencesRepository
    App ..> TripRequest
    App ..> SearchCriteria
    App ..> JsonTripRepository
    App ..> JsonHotelRepository
    App ..> JsonActivityRepository
    App ..> JsonPreferencesRepository
    App ..> GeocodeMapsService
    App ..> HaversineService
    App ..> DefaultConnectionTimePolicy

    TripPlanner --> JourneyFinder
    TripPlanner --> HotelFinder
    TripPlanner --> ActivitySelector
    TripPlanner --> PackageRanker
    TripPlanner ..> SearchCriteria
    TripPlanner ..> SearchResult

    JourneyFinder --> TripRepository
    JourneyFinder --> ConnectionTimePolicy
    HotelFinder --> HotelRepository
    ActivitySelector --> ActivityRepository
    ActivitySelector --> GeocodingService
    ActivitySelector --> DistanceService
    ActivitySelector ..> ActivitySelection

    JsonTripRepository ..|> TripRepository
    JsonHotelRepository ..|> HotelRepository
    JsonActivityRepository ..|> ActivityRepository
    JsonPreferencesRepository ..|> PreferencesRepository
    GeocodeMapsService ..|> GeocodingService
    HaversineService ..|> DistanceService
    DefaultConnectionTimePolicy ..|> ConnectionTimePolicy
    PreferencesRepository ..> UserPreferences

    SearchCriteria o-- TripRequest
    SearchCriteria o-- UserPreferences
    SearchResult o-- "0..*" TravelPackage
    SearchResult --> EmptyReason
    TravelPackage o-- "1" Journey : aller
    TravelPackage o-- "1" Journey : retour
    TravelPackage o-- "1" Hotel
    TravelPackage o-- "0..*" Activity
    Journey o-- "1..*" Trip

    Trip --> Transports
    Activity --> ActivityCategories
    UserPreferences --> Transports
    UserPreferences --> TransportSort
    UserPreferences --> HotelSort
    GeocodingService ..> Coordinates
    DistanceService ..> Coordinates

    note for App "Lit userId et TripRequest, charge les préférences, construit SearchCriteria"
    note for UserPreferences "transport, minNote et maxDistanceKm à null : sans préférence. categories vide : toutes"
    note for TripPlanner "Retour à startDate + nights. Sans préférence de transport, recherche TRAIN et AVION. Seuls les forfaits dans le budget sont renvoyés"
    note for PackageRanker "Égalité : l'autre critère départage (prix/durée, prix/note)"
    note for Hotel "note comprise entre 1 et 5"
    note for Journey "Villes cohérentes, un seul mode de transport, temps de correspondance respecté"
    note for SearchResult "emptyReason est renseigné uniquement si packages est vide. errors peut accompagner des forfaits partiels."