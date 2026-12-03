# System obsługi siłowni

Projekt aplikacji do obsługi podstawowych procesów siłowni: klientów, karnetów, płatności oraz weryfikacji dostępu. Obecna implementacja udostępnia interfejs tekstowy (CLI) i przechowuje dane wyłącznie w pamięci procesu.

## Stan projektu

Repozytorium zawiera prototyp logiki domenowej i aplikacyjnej. Poniższe informacje opisują funkcje widoczne w kodzie; szersze cele z dokumentu wymagań biznesowych są zebrane w sekcji [Zakres z dokumentu biznesowego](#zakres-z-dokumentu-biznesowego).

### Zaimplementowane funkcje

- rejestracja klienta z kontrolą unikalności adresu e-mail;
- aktualizacja danych klienta, wyszukiwanie po imieniu, nazwisku lub e-mailu oraz pobieranie listy i szczegółów klientów;
- zmiana statusu klienta: aktywacja, blokada, odblokowanie i dezaktywacja;
- sprawdzanie prawa wejścia na podstawie aktywnego konta i ważnego karnetu;
- oferta karnetów: jednorazowy, miesięczny i roczny;
- zakup karnetu, rejestrowanie oczekującej płatności i ręczne potwierdzanie płatności;
- przedłużanie karnetu, zawieszanie i wznawianie jego ważności;
- podgląd członkostwa klienta i historii płatności;
- haszowanie haseł algorytmem PBKDF2-HMAC-SHA256 z losową solą.

Przykładowa oferta skonfigurowana w aplikacji: wejście jednorazowe – 30,00 PLN / 1 dzień, karnet miesięczny – 150,00 PLN / 1 miesiąc, karnet roczny – 1500,00 PLN / 1 rok. Dostępne metody płatności to gotówka, karta i przelew bankowy. Potwierdzenie płatności jest obecnie ręczną operacją w menu.

## Uruchamianie

Punkt wejścia aplikacji konsolowej to `pl.fitness.bootstrap.cli.CliApplication`. Aplikacja używa standardowego wejścia i wyjścia, a dane klientów i płatności są przechowywane w repozytorium `InMemoryClientRepository`; po zakończeniu procesu dane znikają.

W repozytorium nie ma obecnie pliku `pom.xml`, konfiguracji Gradle ani skryptu uruchomieniowego, dlatego nie można podać działającej komendy budowania projektu. Do uruchomienia potrzebne jest środowisko Java obsługujące użyte elementy języka (w tym rekordy i bloki tekstowe). Po dodaniu konfiguracji budowania jako klasę startową należy wskazać `pl.fitness.bootstrap.cli.CliApplication`.

## Korzystanie z menu

Po uruchomieniu wybierz numer operacji i podaj wymagane dane. Menu obejmuje:

1. Rejestrację, aktywację, blokowanie, odblokowanie i dezaktywację klientów.
2. Sprawdzanie dostępu do siłowni.
3. Zakup karnetu i potwierdzanie płatności.
4. Aktualizację, listowanie, wyszukiwanie i pobieranie klienta po ID.
5. Przedłużanie, zamrażanie i odmrażanie karnetu.
6. Wyświetlanie planów, szczegółów karnetu i historii płatności.

Nowo zarejestrowany klient ma status nieaktywny. Przed zakupem karnetu należy go aktywować. Karnet staje się ważny po potwierdzeniu płatności. Dostęp jest przyznawany tylko aktywnemu klientowi z ważnym karnetem.

## Architektura

Kod jest podzielony na warstwy inspirowane architekturą heksagonalną:

- `domain/model` – encje, wartości i reguły biznesowe klientów, członkostw i płatności;
- `application/port/in` – przypadki użycia udostępniane przez aplikację;
- `application/service` – realizacja przypadków użycia;
- `application/port/out` – porty do repozytorium i haszowania haseł;
- `adapter/cli` – konsolowe menu, kontrolery i repozytorium w pamięci;
- `adapter/security` – implementacja haszowania haseł;
- `bootstrap/cli` – składanie zależności i start aplikacji;
- `bootstrap/web` – obecnie pusty punkt rozszerzenia, bez działającej aplikacji webowej.

## Zakres z dokumentu biznesowego

Załączony dokument „Wymagania biznesowe – System obsługi siłowni” przedstawia docelowy, szerszy zakres produktu, a nie opis ukończonego systemu. Kod pokrywa częściowo obszary klientów, karnetów, płatności i podstawowej kontroli dostępu. Wymienione w dokumencie rezerwacje zajęć, harmonogramy, trenerzy i instruktorzy, raportowanie, komunikacja z klientami, role i uprawnienia, wiele lokalizacji, integracje płatnicze oraz rejestrowanie wejść nie są obecnie zaimplementowane.

Dokument wskazuje również cele niefunkcjonalne, takie jak kopie zapasowe, audyt, dostępność, skalowalność i zgodność z przepisami o ochronie danych. Nie należy traktować ich jako potwierdzonych właściwości tej wersji aplikacji.

## Ograniczenia obecnej wersji

- Brak trwałej bazy danych i konfiguracji budowania projektu.
- Brak logowania użytkowników, ról i kontroli uprawnień.
- Brak interfejsu webowego, API i integracji z urządzeniami wejściowymi lub operatorami płatności.
- Płatność jest potwierdzana ręcznie; aplikacja nie komunikuje się z operatorem płatności.
- Model przechowuje jedno członkostwo na klienta; brak pełnej historii kolejnych karnetów.
- Dostęp można sprawdzić, ale próby wejścia nie są rejestrowane.
- Moduły zajęć, treningów i raportów nie są dostępne.
- Implementacja hashuje hasła podczas rejestracji, ale nie zawiera jeszcze procesu logowania ani weryfikacji hasła.

## Technologie

- Java (wykorzystuje m.in. rekordy i bloki tekstowe)
- Biblioteki zewnętrzne: w kodzie projektu nie stwierdzono

