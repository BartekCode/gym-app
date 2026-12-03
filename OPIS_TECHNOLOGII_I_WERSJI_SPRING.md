# Wykorzystane elementy Javy i kierunek rozwoju aplikacji

## 1. Obecna wersja aplikacji

Aktualny projekt jest konsolowym prototypem systemu obsługi siłowni. Logika biznesowa jest oddzielona od menu CLI i repozytorium, ale aplikacja nie korzysta jeszcze ze Springa ani z bazy danych. Dane są przechowywane w pamięci i znikają po zakończeniu programu.

## 2. Wykorzystane elementy języka Java

- **Pakiety i importy** – porządkują kod według warstw oraz obszarów domeny.
- **Klasy i obiekty** – m.in. `Client`, `Membership`, `Payment`, usługi aplikacyjne i kontrolery CLI.
- **Hermetyzacja** – pola obiektów są prywatne, a stan jest udostępniany przez metody i zmieniany przez operacje domenowe.
- **Dziedziczenie i klasy abstrakcyjne** – `Person` jest klasą bazową dla `Client` i `Employee`.
- **Interfejsy** – porty `ClientUseCase`, `MembershipUseCase`, `ClientRepository` i `PasswordHasher` oddzielają kontrakty od implementacji.
- **Rekordy (`record`)** – używane dla DTO, poleceń i widoków, np. `RegisterClient`, `ClientDetails` i `PurchaseMembership`.
- **Typy wyliczeniowe (`enum`)** – reprezentują statusy klientów, karnetów i płatności, rodzaje karnetów oraz metody płatności.
- **Kolekcje i generyki** – `List`, `Map`, `Optional`, strumienie oraz kolekcja `HashMap` w repozytorium pamięciowym.
- **Stream API** – filtrowanie, mapowanie i tworzenie niemodyfikowalnych wyników listowania.
- **Wyrażenia lambda i referencje do metod** – m.in. w wyszukiwaniu, przekształcaniu wyników oraz obsłudze elementów menu.
- **Switch expression** – wybór operacji w menu CLI.
- **Bloki tekstowe** – wieloliniowe menu i komunikaty konsolowe.
- **Obsługa wyjątków** – walidacja reguł i przekazywanie błędów przez `IllegalArgumentException` oraz `IllegalStateException`.
- **API daty i czasu (`java.time`)** – `LocalDate`, `LocalDateTime`, `Period` oraz `ChronoUnit` do określania okresów ważności i czasu płatności.
- **Precyzyjne kwoty (`BigDecimal`)** – ceny karnetów i płatności nie są przechowywane jako typ zmiennoprzecinkowy.
- **Podstawowe API kryptograficzne Javy** – `SecureRandom`, `PBEKeySpec`, `SecretKeyFactory` i Base64 w implementacji haszowania hasła PBKDF2-HMAC-SHA256.
- **Konfiguracja obiektów przez konstruktor** – `CliConfiguration` tworzy repozytorium, usługi i kontrolery oraz przekazuje im zależności.

Kod wykorzystuje rekordy, bloki tekstowe i nowoczesne wyrażenia `switch`; należy więc użyć współczesnej wersji JDK. Konkretny minimalny poziom Javy warto ustalić i zapisać w konfiguracji budowania.

## 3. Pakiety i ich odpowiedzialności

Pakiety znajdują się pod wspólnym korzeniem `pl.fitness`.

| Pakiet | Odpowiedzialność | Przykładowe klasy |
|---|---|---|
| `domain.model` | Wspólne pojęcia domenowe i klasa bazowa osoby | `Person` |
| `domain.model.client` | Klient i jego status | `Client`, `ClientStatus` |
| `domain.model.employee` | Model pracownika | `Employee` |
| `domain.model.membership` | Karnet, plan, typ i status członkostwa | `Membership`, `MembershipPlan`, `MembershipType`, `MembershipStatus` |
| `domain.model.payment` | Płatność, jej status i metoda | `Payment`, `PaymentMethod`, `PaymentStatus` |
| `application.dto` | Dane wejściowe i widoki zwracane przez przypadki użycia | `RegisterClient`, `ClientDetails`, `MembershipDetails` |
| `application.port.in` | Kontrakty operacji aplikacji | `ClientUseCase`, `MembershipUseCase` |
| `application.port.out` | Kontrakty zależności zewnętrznych | `ClientRepository`, `PasswordHasher` |
| `application.service` | Realizacja przypadków użycia | `ClientService`, `MembershipService` |
| `adapter.cli.in` | Menu i kontrolery wejściowe konsoli | `CliMenu`, `ClientCliController`, `MembershipCliController` |
| `adapter.cli.out` | Pamięciowa implementacja repozytorium | `InMemoryClientRepository` |
| `adapter.security` | Adapter haszowania haseł | `Pbkdf2PasswordHasher` |
| `bootstrap.cli` | Punkt startowy i ręczne składanie zależności CLI | `CliApplication`, `CliConfiguration` |
| `bootstrap.web` | Zarezerwowany pakiet dla uruchomienia webowego; obecnie bez implementacji | `WebApplication` (pusta klasa) |

## 4. Proponowana druga wersja: Spring MVC, Spring JDBC, H2 i Liquibase

Drugą wersję można zbudować jako aplikację webową w Spring Boot. Spring MVC obsłuży żądania HTTP i strony internetowe lub REST API, Spring JDBC zapewni dostęp do danych relacyjną bazą H2, a Liquibase będzie zarządzał zmianami schematu bazy.

To jest propozycja rozwoju, a nie opis obecnego stanu repozytorium. Obecnie nie ma zależności Spring, konfiguracji budowania, schematu SQL ani changelogów Liquibase.

### Proponowane komponenty

- **Spring Boot** – uruchamianie aplikacji i automatyczna konfiguracja.
- **Spring MVC** – kontrolery HTTP, np. `ClientController` i `MembershipController`; dla widoków HTML można dodać silnik szablonów, a dla REST zwracać JSON.
- **Spring JDBC** – `JdbcTemplate` oraz repozytoria/DAO implementujące porty aplikacyjne. `InMemoryClientRepository` zostałby zastąpiony repozytorium zapisującym i odczytującym dane w H2.
- **H2** – relacyjna baza danych. W trybie plikowym może zachowywać dane pomiędzy uruchomieniami lokalnej aplikacji; tryb pamięciowy służy głównie do pracy tymczasowej. Konfigurację trybu i lokalizacji pliku należy dobrać do sposobu uruchomienia.
- **Liquibase** – changelog w formacie YAML, XML lub SQL opisujący tabele, indeksy i kolejne migracje bazy.

### Przykładowy podział pakietów drugiej wersji

Istniejące `domain`, `application` i ich porty można w dużej mierze zachować. Nowe adaptery i konfigurację można dodać przykładowo tak:

```text
pl.fitness
├── adapter
│   ├── web
│   │   ├── ClientController
│   │   ├── MembershipController
│   │   └── dto
│   └── persistence
│       ├── JdbcClientRepository
│       ├── JdbcMembershipRepository
│       └── rowmapper
├── application
│   ├── port
│   └── service
├── domain
│   └── model
└── bootstrap
    ├── cli                     # opcjonalne, jeśli tryb konsolowy zostanie zachowany
    └── web
        └── GymApplication
```

Migracje Liquibase zwykle leżą poza pakietami Java, np. w `src/main/resources/db/changelog/`, a konfiguracja Spring Boot w `src/main/resources/application.yml`.

### Wstępny model relacyjny

Możliwe tabele to:

- `client` – dane klienta i jego status;
- `membership` – plan, status, daty ważności i identyfikator klienta;
- `payment` – kwota, metoda, status, data oraz identyfikator członkostwa;
- opcjonalnie `membership_plan` – katalog planów, jeśli ceny i okresy mają być konfigurowane w bazie zamiast w kodzie.

Klucze główne, klucze obce, unikalność e-maila, indeksy i reguły usuwania powinny być jawnie określone w migracjach. Przy modelu zakładającym wiele karnetów w historii klienta relacja `client`–`membership` powinna pozwalać na wiele rekordów członkostw dla jednego klienta. Obecna domena przechowuje tylko jedno członkostwo na obiekt klienta, więc obsługa historii wymagałaby również zmiany modelu domenowego i przypadków użycia.

### Przykładowa kolejność prac

1. Dodać Maven lub Gradle i określić wersję JDK oraz wersje Spring Boot, H2 i Liquibase.
2. Dodać zależności Spring MVC, Spring JDBC, H2 oraz integrację Liquibase.
3. Utworzyć `GymApplication` z `@SpringBootApplication` i skonfigurować połączenie z H2.
4. Przygotować pierwszy Liquibase changelog z tabelami, ograniczeniami i indeksami.
5. Zaimplementować repozytoria JDBC dla klientów, karnetów i płatności, mapując rekordy SQL na istniejący model domenowy.
6. Udostępnić przypadki użycia przez kontrolery Spring MVC; walidację żądań i format odpowiedzi umieścić w DTO warstwy webowej.
7. Dodać obsługę błędów HTTP, konfigurację profili i migrację przykładowych danych, jeśli będzie potrzebna.

Przy operacjach obejmujących kilka tabel, takich jak zakup karnetu i utworzenie płatności, należy użyć transakcji Spring (`@Transactional`). Logika biznesowa pozostaje w usługach aplikacyjnych; kontrolery HTTP nie powinny przejmować reguł domenowych.

## 5. Co można zachować, a co trzeba dodać

**Można zachować:** model domenowy, DTO i przypadki użycia. Interfejsy portów pozwalają podmienić repozytorium pamięciowe na JDBC bez uzależniania logiki biznesowej od H2.

**Trzeba dodać lub zmienić:** konfigurację budowania i zależności, webowy punkt startowy, kontrolery MVC, repozytoria JDBC, ustawienia H2, changelogi Liquibase oraz ewentualnie model obsługujący historię wielu karnetów. Dla wdrożenia innego niż lokalny prototyp potrzebna będzie również konfiguracja zabezpieczeń, zarządzania sekretami i kopii zapasowych.

