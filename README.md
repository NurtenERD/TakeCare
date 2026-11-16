# TakeCare

TakeCare is een Java-applicatie om patiëntdossiers te bekijken en bij te werken vanuit verschillende zorgverlenersrollen. Het project bestaat uit een JavaFX-dashboard en een consoleversie.

De applicatie gebruikt voorbeeldgegevens die bij het starten in het geheugen worden aangemaakt. Er is geen database of inlogsysteem.

**Technologieën:** Java 21, JavaFX 21, Maven, JUnit 5.

## Functionaliteiten

- Patiënten zoeken op naam of ID en een dossier selecteren.
- Persoonsgegevens, leeftijd, BMI en aantallen medicaties, consulten en allergieën bekijken.
- Wisselen tussen huisarts, fysiotherapeut, tandarts en apotheker.
- Medicatie en consulten bekijken volgens de gekozen rol.
- Doseringen wijzigen en consultnotities toevoegen via de daarvoor beschikbare functies.
- Allergieën bekijken bij rollen waarvoor deze optie beschikbaar is.

## Opbouw

```text
src/
├── main/
│   ├── java/
│   │   ├── Zorgapp/app/       # JavaFX- en console-startpunt
│   │   ├── Zorgapp/menu/      # Consolemenu's en invoer
│   │   ├── Zorgapp/model/     # Patiënten, medicatie, consulten en rollen
│   │   └── Zorgapp/service/   # Dossierlogica
│   └── resources/             # JavaFX CSS
└── test/java/                 # JUnit-tests
```

`PatientManager` maakt de voorbeeldpatiënten aan. `PatientDossierService` verzorgt het filteren van medicatie en consulten en de bewerkingen op dossiers. Zowel de consoleversie als de JavaFX-interface gebruikt deze service.

De gebruikersrollen zijn uitgewerkt met een abstracte `User`-klasse en vier subclasses: `HuisartsUser`, `FysioUser`, `TandartsUser` en `ApothekerUser`. `UserFactory` maakt de bijbehorende objecten aan. De toegangsregels staan in `UserRole`.

De permissies zijn bedoeld om rolafhankelijk gedrag te demonstreren. Dit is geen volledig beveiligings- of autorisatiesysteem.

## Starten

Vereist: JDK 21. De Maven Wrapper staat in de repository.

```bash
git clone https://github.com/NurtenERD/TakeCare.git
cd TakeCare
```

JavaFX op Windows:

```powershell
.\mvnw.cmd clean javafx:run
```

JavaFX op macOS of Linux:

```bash
./mvnw clean javafx:run
```

## Tests

De repository bevat JUnit 5-tests voor gebruikersrollen, `UserFactory`, `PatientDossierService` en de consolemenu-opties.

Windows:

```powershell
.\mvnw.cmd test
```

macOS of Linux:

```bash
./mvnw test
```

TakeCare is een oefenproject met voorbeeldgegevens, niet bedoeld voor gebruik met echte medische dossiers.
