# Gym App – system obsługi siłowni

Gym App to aplikacja konsolowa dla recepcji siłowni i jej klientów. Obsługuje konta, sprzedaż i przedłużanie karnetów, ręczne potwierdzanie płatności oraz kontrolę wejść. Klient i pracownik korzystają z osobnych paneli. Dane są przechowywane w pamięci, więc po ponownym uruchomieniu program zaczyna od danych demonstracyjnych.

## Uruchomienie

Potrzebujesz JDK z poleceniami `java` i `javac`. Projekt był kompilowany na JDK 24. W repozytorium nie ma konfiguracji Maven ani Gradle. Aplikacja korzysta ze standardowej biblioteki Javy.

W PowerShellu, z katalogu głównego projektu:

```powershell
New-Item -ItemType Directory -Force target/classes | Out-Null
$sources = @(Get-ChildItem src/main/java -Recurse -Filter *.java | Select-Object -ExpandProperty FullName)
javac -encoding UTF-8 -d target/classes $sources
if ($LASTEXITCODE -eq 0) {
    java -cp target/classes pl.fitness.bootstrap.cli.CliApplication
}
```

W IntelliJ IDEA można uruchomić metodę `main()` w [CliApplication.java](src/main/java/pl/fitness/bootstrap/cli/CliApplication.java). Jeśli IDE samo nie rozpozna źródeł, ustaw `src/main/java` jako katalog źródłowy.

### Konta demonstracyjne

| Rola | Użytkownik | Dane logowania | Stan początkowy |
|---|---|---|---|
| Klient | Adam Nowak | `adam@fitness.test` / `test123` | Aktywny, ID `1` |
| Klient | Anna Wiśniewska | `anna@fitness.test` / `test123` | Aktywna, ID `2` |
| Klient | Piotr Zieliński | `piotr@fitness.test` / `test123` | Nieaktywny, ID `3` |
| Klient | Katarzyna Wójcik | `katarzyna@fitness.test` / `test123` | Zablokowana, ID `4` |
| Pracownik | Dawid Tur | ID `1` / `employee123` | Panel pracownika |
| Pracownik | Jan Kowalski | ID `2` / `employee123` | Panel pracownika |

Klient loguje się adresem e-mail, a pracownik numerem ID. Pracownicy i klienci mają niezależne numeracje. Dane tworzy [DemoData](src/main/java/pl/fitness/bootstrap/cli/DemoData.java). Przy starcie `verifyEquality()` sprawdza `equals()` i `hashCode()` dla dwóch obiektów klienta z tym samym ID. Komunikat pojawia się tylko w przypadku błędu.

## Co można zrobić z menu

| Panel | Opcje |
|---|---|
| Start | `1` logowanie klienta, `2` logowanie pracownika, `3` rejestracja klienta, `0` zakończenie programu. |
| Klient | `1–2` podgląd i edycja własnych danych, `3–6` plany, zakup, szczegóły i przedłużenie karnetu, `7–8` zamrożenie i odmrożenie, `9–10` anulowanie karnetu lub oczekującej płatności za przedłużenie, `11–13` historie płatności, członkostwa i wizyt, `14` sprawdzenie dostępu. |
| Pracownik | `1–6` rejestracja, zmiana statusu i edycja klienta, `7–9` lista, podgląd po ID i wyszukiwanie, `10` potwierdzenie płatności, `11–12` sprawdzenie dostępu i rejestracja wejścia, `13–16` szczegóły karnetu oraz historie członkostwa, płatności i wizyt. |

W obu panelach `0` wylogowuje użytkownika i wraca do menu startowego. Klient wykonuje operacje na własnym koncie, a pracownik wskazuje klienta przez ID. Lista klientów w panelu pracownika ma dwa porządki sortowania: według ID albo nazwiska.

## Przykład od zakupu do wejścia

![Przepływ od zakupu przez potwierdzenie płatności do zarejestrowania wejścia lub odmowy](docs/diagrams/zakup-i-wejscie.svg)

1. **Zaloguj się jako Adam.** W menu startowym wybierz `1` i użyj danych demonstracyjnych. Adam jest już aktywny. Jeśli rejestrujesz nowe konto, zapamiętaj jego ID i aktywuj je wcześniej z panelu pracownika przez opcję `2`.
2. **Kup karnet.** W panelu klienta wybierz `4`, wpisz `MONTHLY`, a potem `CASH`. Powstaje karnet i oczekująca płatność. Opcja `14` pokaże odmowę dostępu przed zapłatą. Wybierz `0`, żeby się wylogować.
3. **Potwierdź płatność.** W menu startowym wybierz `2`, zaloguj pracownika z ID `1`, wybierz `10`, podaj ID klienta `1` i wpisz `T`. Program zapisze płatność jako opłaconą i aktywuje karnet na 30 dni od daty potwierdzenia. Odpowiedź inna niż `T` zostawia płatność oczekującą.
4. **Zarejestruj wejście.** W panelu pracownika wybierz `12` i podaj ID klienta `1`. Program przyzna dostęp i zapisze próbę. Opcja `11` sprawdza samo uprawnienie do wejścia. Opcja `16` pokazuje historię wizyt, a `15` historię płatności.
5. **Sprawdź wejście jednorazowe.** Powtórz zakup dla Anny z planem `SINGLE_ENTRY`. Po potwierdzeniu płatności pierwsza zarejestrowana wizyta zużywa karnet. Druga próba kończy się odmową. Obie próby pojawiają się w historii.

## Reguły kont, karnetów i płatności

### Konto i kontrola dostępu

- Nowy klient otrzymuje status `INACTIVE`. Pracownik może aktywować, blokować, odblokowywać i dezaktywować konto. Zablokowane konto nie pozwala się zalogować. Zakup i wejście wymagają aktywnego konta.
- Przy sprawdzaniu dostępu program bierze pod uwagę status klienta oraz ważność karnetu. Data początku jest wliczana, a `validUntil` to pierwszy dzień bez dostępu.
- Rejestracja wejścia zapisuje datę, godzinę i wynik próby dla istniejącego klienta. Sama weryfikacja uprawnień jest odczytem. Tylko rejestracja przyznanego wejścia zużywa karnet jednorazowy. Historia jest wyświetlana od najnowszej próby.

### Oferta i obsługa członkostwa

| Kod planu | Okres | Cena | Zastosowanie |
|---|---:|---:|---|
| `SINGLE_ENTRY` | 1 dzień | 30,00 PLN | Jedno wejście w dniu aktywacji. |
| `MONTHLY` | 30 dni | 150,00 PLN | Wielokrotne wejścia w okresie ważności. |
| `YEARLY` | 365 dni | 1500,00 PLN | Wielokrotne wejścia w okresie ważności. |

- **Zakup.** Klient wybiera kod planu i jedną z metod `CASH`, `CARD`, `BANK_TRANSFER`. Karnet i płatność zaczynają w stanie `PENDING`. Ważny lub zamrożony karnet oraz oczekująca płatność blokują kolejny zakup. Wygasły karnet bez oczekującej płatności pozwala kupić nowy plan i zostaje w historii.
- **Opłacenie i przedłużenie.** Pracownik potwierdza płatność w konsoli. Pierwsze potwierdzenie aktywuje karnet. Potwierdzenie przedłużenia dodaje dni od dotychczasowej daty końca, jeśli karnet nadal trwa, albo od daty potwierdzenia, jeśli już wygasł. Nieopłacone przedłużenie można anulować. Karnetu jednorazowego nie można przedłużyć.
- **Zamrożenie i odmrożenie.** Można zamrozić ważny karnet wielokrotnego wejścia, o ile nie ma oczekującej płatności. Zawieszenie blokuje wejście. Przy odmrożeniu aplikacja przesuwa datę końca o liczbę dni zawieszenia.
- **Anulowanie i zwrot.** Anulowanie karnetu zamyka jego oczekujące płatności. Jeżeli jest opłacona płatność, program rozpatruje zwrot z najnowszej z nich, proporcjonalnie do pozostałych dni przyjętego okresu. Kwota wynosi od zera do wartości tej płatności. Dodatni zwrot zmienia status płatności na `REFUNDED` i jest wypisywany w konsoli. Program nie anuluje zużytego karnetu jednorazowego.

`MembershipStatus.ACTIVE` oznacza, że karnet został aktywowany. O faktycznym prawie wejścia decydują również daty. Wygaśnięcie nie ma osobnego statusu w enumie. Potwierdzenia i zwroty są zapisami w aplikacji demonstracyjnej, bez połączenia z operatorem płatności.

![Statusy karnetu i przejścia przy zapłacie, zamrożeniu, odmrożeniu, zużyciu i anulowaniu](docs/diagrams/statusy-karnetu.svg)

## Architektura

Gym App ma **podział na warstwy inspirowany architekturą portów i adapterów**, nazywaną też heksagonalną. Chodzi o oddzielenie logiki aplikacji od sposobu, w jaki użytkownik z niej korzysta, oraz od miejsca przechowywania danych. **Port** to interfejs w kodzie aplikacji. **Adapter** łączy ją z konkretnym sposobem obsługi, np. z konsolą albo repozytorium w pamięci.

![Architektura Gym App na przykładzie zakupu: zależności między kontrolerem, portami, serwisem, modelem i repozytorium](docs/diagrams/architektura.svg)

Na diagramie strzałki pokazują, **której klasy lub interfejsu używa dany fragment kodu**. Linie przerywane oznaczają implementację interfejsu. Dla czytelności diagram pokazuje zależności najważniejsze przy zakupie karnetu.

### Po co ten podział w projekcie

- **Port wejściowy opisuje dostępne operacje.** `MembershipCliController` pobiera dane z konsoli i wywołuje `MembershipUseCase`. Konkretne działanie wykonuje `MembershipService`, który implementuje ten interfejs. Kontroler może zająć się komunikatami i wprowadzaniem danych, a serwis przebiegiem zakupu.
- **Model domenowy skupia reguły biznesowe.** `Membership` sprawdza, czy karnet jest ważny, czy blokuje nowy zakup i jak zmienia się jego stan po zapłacie. Te reguły można prześledzić bez czytania menu i kodu wyświetlającego komunikaty.
- **Port wyjściowy opisuje potrzebny dostęp do danych.** `MembershipService` używa interfejsu `MembershipRepository`. Przy uruchomieniu `CliConfiguration` przekazuje mu implementację `InMemoryMembershipRepository`. Gdyby kiedyś trzeba było dodać trwały zapis, można przygotować inne repozytorium pod tym samym kontraktem. Obecna wersja używa map w pamięci.

| Pakiet pod `pl.fitness` | Odpowiedzialność |
|---|---|
| `bootstrap.cli` | [CliApplication](src/main/java/pl/fitness/bootstrap/cli/CliApplication.java) uruchamia program. [CliConfiguration](src/main/java/pl/fitness/bootstrap/cli/CliConfiguration.java) składa zależności i definiuje ceny oraz długości planów. |
| `adapter.cli.in` | [Menu](src/main/java/pl/fitness/adapter/cli/in/Menu.java) ma wspólną pętlę odczytu i obsługę błędów. Menu startowe i oba panele definiują swoje opcje, a kontrolery czytają konkretne dane i wyświetlają wyniki. |
| `application.port.in` i `application.service` | Interfejsy opisują operacje aplikacji. Serwisy łączą reguły modelu z repozytoriami, np. [MembershipService](src/main/java/pl/fitness/application/service/MembershipService.java) przy zakupie i [AccessService](src/main/java/pl/fitness/application/service/AccessService.java) przy wejściu. |
| `application.port.out` i `adapter.cli.out` | Interfejsy definiują zapis i wyszukiwanie. Implementacje `InMemory…Repository` zapisują obiekty w mapach i nadają identyfikatory. |
| `domain.model` i `domain.exception` | Tu są osoby, karnety, płatności i reguły zmiany ich stanu. Własne wyjątki opisują m.in. brak klienta lub pracownika. |
| `application.dto` | Rekordy przekazują dane wejściowe lub wyniki do wyświetlenia. Np. `ClientDetails` zawiera dane klienta potrzebne w menu bez jego hasła. |

### Jak kod wykonuje pojedynczą operację

![Przepływ wywołania między kontrolerem CLI, serwisem, modelem, repozytorium i DTO](docs/diagrams/przeplyw-w-aplikacji.svg)

Przykład zakupu: `ClientMenu` przekazuje ID zalogowanego klienta do `MembershipCliController.purchase()`. Kontroler odczytuje plan i metodę zapłaty, a następnie tworzy rekord `PurchaseMembership`. `MembershipService.purchase()` sprawdza konto i poprzedni karnet, tworzy `Membership` z oczekującym `Payment` i zapisuje go przez `MembershipRepository`.

## Elementy Javy wymienione w mailu

| Element | Czym jest i dlaczego go używamy | Przykład w projekcie |
|---|---|---|
| `List` i `ArrayList` | `List` opisuje uporządkowaną kolekcję, a `ArrayList` pozwala dopisywać elementy w trakcie działania. Liczba płatności i wyników wyszukiwania nie jest znana z góry. | [Membership](src/main/java/pl/fitness/domain/model/membership/Membership.java) trzyma płatności w `ArrayList`. `getPayments()` zwraca niemodyfikowalną kopię struktury listy, której elementy nadal są obiektami `Payment`. [ClientCliController](src/main/java/pl/fitness/adapter/cli/in/ClientCliController.java) tworzy modyfikowalną kopię wyników, żeby posortować je w miejscu. |
| `Map` i `HashMap` | Mapa przechowuje pary klucz–wartość. Kluczem może być ID, więc konkretny obiekt pobieramy bez przeszukiwania całej listy. | [InMemoryClientRepository](src/main/java/pl/fitness/adapter/cli/out/InMemoryClientRepository.java) używa `HashMap<Integer, Client>`. Z kolei [CliConfiguration](src/main/java/pl/fitness/bootstrap/cli/CliConfiguration.java) przypisuje typom karnetów plany za pomocą `Map.of()`. |
| `Optional` | Wynik wyszukiwania, który może zawierać obiekt albo być pusty. Kod wywołujący jawnie określa, co zrobić przy braku wyniku. | `findCurrentByClientId()` zwraca `Optional<Membership>`. [AccessService](src/main/java/pl/fitness/application/service/AccessService.java) przy braku karnetu zwraca `false` dla dostępu. Serwis karnetów używa `orElseThrow()`, kiedy dana operacja wymaga istniejącego karnetu. |
| Stream API | Pozwala krok po kroku przetwarzać dane z kolekcji. `filter()` wybiera pasujące elementy, `map()` przekształca elementy, a `toList()` zbiera wynik. | Repozytorium klientów filtruje po imieniu, nazwisku lub e-mailu. [ClientService](src/main/java/pl/fitness/application/service/ClientService.java) zamienia klientów na `ClientDetails`, a [InMemoryAccessRepository](src/main/java/pl/fitness/adapter/cli/out/InMemoryAccessRepository.java) filtruje i sortuje historię wejść. |
| Wyrażenia lambda | Zapisują krótką operację przekazywaną do innej metody, np. warunek filtrowania albo sposób porównania dwóch osób. | `Membership` sprawdza oczekujące płatności przez `anyMatch(payment -> payment.isPending())`. W liście klientów lambda definiuje porównanie nazwisk przez `Comparator`. |
| Rekordy (`record`) | Nadają się do obiektów, których zadaniem jest przekazanie kilku wartości. Java udostępnia konstruktor kanoniczny, metody odczytu pól, `equals()`, `hashCode()` i `toString()`, a wybrane zachowanie można jawnie nadpisać. | [PurchaseMembership](src/main/java/pl/fitness/application/dto/PurchaseMembership.java) przekazuje ID klienta, plan i metodę płatności. [MembershipDetails](src/main/java/pl/fitness/application/dto/MembershipDetails.java) zawiera dane potrzebne do wyświetlenia karnetu i ma własne `toString()`. Rekordy są używane też w modelu, np. w `MembershipPlan`. |
| Bloki tekstowe (`"""`) | Pozwalają zapisać wielowierszowy komunikat w jednym fragmencie, z układem podobnym do tego, co widać w konsoli. | `MembershipDetails.toString()` oraz [MembershipCliController](src/main/java/pl/fitness/adapter/cli/in/MembershipCliController.java) używają ich do wyświetlania szczegółów karnetu i potwierdzania płatności. Opcje trzech menu są teraz w tablicach `String[]`. |
| API daty i czasu | `LocalDate` przechowuje datę bez godziny, a `LocalDateTime` datę z godziną. Karnety są rozliczane według dni, wizyty i utworzenie płatności mają też godzinę. | `Membership` używa `plusDays()` i `minusDays()`. `toEpochDay()` zamienia datę na numer dnia, więc różnica dwóch takich wartości daje liczbę dni zawieszenia lub dni potrzebnych do zwrotu. Długość planu to obecnie `int durationDays` zamiast `Period`. `ChronoUnit` też został usunięty. |
| `BigDecimal` | Typ do dokładnych obliczeń dziesiętnych. Kwoty nie przechodzą przez `float` ani `double`. | Ceny planów są tworzone z zapisu tekstowego, np. `"150.00"`. [Payment.refund()](src/main/java/pl/fitness/domain/model/payment/Payment.java) oblicza proporcję dni i zaokrągla wynik do dwóch miejsc dziesiętnych przez `RoundingMode.HALF_UP`. |

### Metody `Map` użyte w kodzie

| Wywołanie | Co robi w aplikacji |
|---|---|
| `clients.get(id)` | Pobiera klienta o podanym kluczu. Gdy klucza nie ma, zwraca `null`, który repozytorium zamienia na pusty `Optional`. |
| `clients.put(client.getId(), client)` | Zapisuje klienta pod jego ID lub zastępuje wartość, jeśli to ID już jest w mapie. Tak samo zapisywane są karnety, pracownicy i wpisy historii wejść. |
| `clients.values()` | Udostępnia kolekcję wartości bez kluczy. Repozytorium korzysta z niej, żeby wyświetlić klientów albo wyszukać ich po imieniu, nazwisku lub e-mailu. |
| `Map.of(...)` | Tworzy niemodyfikowalną mapę gotowych par. Przy starcie typ karnetu jest kluczem, a jego plan z ceną i liczbą dni jest wartością. |
| `Map.copyOf(membershipPlans)` | Daje serwisowi niemodyfikowalną mapę planów. Późniejsze zmiany w przekazanej modyfikowalnej mapie nie zmienią konfiguracji serwisu. |

### Metody `List` użyte w kodzie

| Wywołanie | Co robi w aplikacji |
|---|---|
| `payments.add(payment)` | Dopisuje nową płatność na końcu listy płatności karnetu. W serwisie `add()` służy też do zebrania historii płatności z kilku karnetów klienta. |
| `payments.contains(payment)` | Sprawdza, czy lista zawiera daną płatność. `Membership` używa tego przy przedłużaniu, żeby sprawdzić, czy płatność należy do tego karnetu. |
| `payments.isEmpty()` | Zwraca `true`, gdy lista nie ma elementów. Kontroler może wtedy wyświetlić „Brak płatności”. |
| `payments.forEach(...)` | Wywołuje podaną akcję dla każdego elementu listy. Kontroler w ten sposób wypisuje kolejne płatności. |
| `payments.stream()` | Tworzy strumień elementów listy. Kod używa go np. do znalezienia oczekującej płatności. `filter()`, `findFirst()` i `toList()` należą już do Stream API. |
| `List.copyOf(payments)` | Zwraca niemodyfikowalną listę z tymi samymi elementami. Kod korzystający z wyniku nie może dopisać płatności ani usunąć jej z wewnętrznej listy karnetu. Same obiekty `Payment` są współdzielone. |

`new ArrayList<>(clientUseCase.findAll())` tworzy modyfikowalną kopię listy klientów. Dzięki temu `Collections.sort(clients)` oraz `Collections.sort(clients, comparator)` mogą zmienić kolejność elementów w tej kopii. `Collections.sort()` jest metodą klasy `Collections`, której argumentem jest lista.

## Inne przykłady z kodu

- **Dziedziczenie i abstrakcja.** `Client` i `Employee` dziedziczą po `Person`. `CliMenu`, `ClientMenu` i `EmployeeMenu` dziedziczą po `Menu`, które wymaga implementacji `printMenu()` i `handleOption()`. W `CliMenu.openPanel()` obiekt `Client` lub `Employee` trafia jako `Person`, a `instanceof` poprzedza rzutowanie z powrotem na typ właściwego panelu.
- **Tablice, pętle i warunki.** Każde menu ma tablicę `String[] OPTIONS`, wyświetlaną w pętli `for`. Wspólna pętla `while` pozwala wybierać kolejne opcje. Numer opcji jest obsługiwany przez `if / else if`.
- **Wyjątki i enumy.** `ClientNotFoundException` oraz `EmployeeNotFoundException` są przykładami własnych wyjątków. Wspólne menu przechwytuje błędy i pokazuje komunikat. Enumy przechowują m.in. status konta, status karnetu i metodę płatności.
- **Dwa sortowania jednego typu.** `ClientDetails` implementuje `Comparable<ClientDetails>`, czyli domyślną kolejność po ID. `Comparator<ClientDetails>` definiuje alternatywną kolejność według nazwiska. Oba warianty używają `Collections.sort()`.
- **Nadpisywanie metod i pola statyczne.** Własne `toString()` przygotowują tekst w konsoli. `Client` porównuje istniejących klientów po ich ID w `equals()` i oblicza `hashCode()` z tego samego ID. `DemoData` korzysta ze stałych oraz metod statycznych do zbudowania danych startowych i pokazania porównania klientów.

## Ograniczenia wersji demonstracyjnej

- Dane są ulotne. Klienci, karnety, płatności i historia wejść nie są zapisywane do plików ani do bazy.
- Hasła są przechowywane wprost w pamięci. Przykładowe konta służą wyłącznie do lokalnej demonstracji. Do uruchomienia używaj fikcyjnych danych.
- Wybór metody płatności i zarejestrowanie wizyty odbywają się w konsoli. Aplikacja nie łączy się z terminalem płatniczym, systemem bankowym ani urządzeniem przy wejściu.
