Refactorverslag — TakeCare
Doel
De consolecode in Administration.java overzichtelijker maken en dubbele dossierlogica tussen de console-app en de JavaFX-app verminderen. De aanpassingen zijn stapsgewijs uitgevoerd, zonder de bestaande gebruikersinterfaces volledig te herbouwen.
Uitgevoerde wijzigingen
Console-invoer gescheiden
De verwerking van gebruikersinvoer is ondergebracht in ConsoleInput.java. Deze klasse bevat readChoice(), readDouble() en askYesNo(). Administration handelt de menukeuzes af, terwijl ConsoleInput de invoer verwerkt en controleert.
Dossierlogica gedeeld
De klasse PatientDossierService.java is toegevoegd voor het ophalen en filteren van medicatie en consulten, het zoeken van zichtbare medicatie op ID, het wijzigen van doseringen en het toevoegen van consulten. Zowel Administration als ZorgappFX gebruikt deze service, zodat deze logica niet in beide interfaces afzonderlijk hoeft te staan.
Menuverwerking gestructureerd
Administration regelt de hoofdmenu- en patiëntmenu-flow. MenuPrinter verzorgt de weergave van de menu's en de patiëntenlijst. De menuopties zijn ondergebracht in drie enums:
- MainMenuOption
- PatientMenuOption
- RoleMenuOption
Hierdoor worden menukeuzes niet overal als losse getallen verwerkt.
Gebruikersrollen gecentraliseerd
User is een abstracte klasse met gedeelde rechtenmethoden. De concrete gebruikersklassen (HuisartsUser, FysioUser, TandartsUser en ApothekerUser) leveren elk hun rol via getRole(). De toegangsregels staan in UserRole.

UserFactory maakt de verschillende gebruikersobjecten aan. De console-app en JavaFX-app gebruiken hiervoor dezelfde factory.
JavaFX gekoppeld aan de service
ZorgappFX gebruikt PatientDossierService voor het raadplegen van medicatie en consulten en voor dossierbewerkingen. De bestaande JavaFX-layout en CSS zijn bij deze refactoring niet gewijzigd.
Tests
Er zijn zes JUnit 5-testklassen aanwezig:
- UserRoleTest
- UserFactoryTest
- PatientDossierServiceTest
- MainMenuOptionTest
- PatientMenuOptionTest
- RoleMenuOptionTest
In de laatst vastgelegde testuitvoering (.\mvnw.cmd test) zijn 15 tests geslaagd, zonder failures. Dit is het gerapporteerde resultaat van die uitvoering; de tests zijn voor dit verslag niet opnieuw uitgevoerd.
Afbakening
De refactoring richtte zich op de console-invoer, menuverwerking, gebruikersrollen en gedeelde dossierlogica. ZorgappFX is niet opgesplitst in kleinere UI-componenten. PatientManager blijft de patiëntenlijst en de geselecteerde patiënt beheren.

De rolregels bepalen welke handelingen via de interfaces beschikbaar zijn. De service controleert niet bij iedere schrijfbewerking opnieuw de rechten; TakeCare is een leerproject en geen systeem voor echte patiëntgegevens.
Resultaat
Administration heeft minder verantwoordelijkheden en de console- en JavaFX-interface delen dossierfunctionaliteit. De code is verdeeld over duidelijkere onderdelen voor invoer, menu's, modellen en services. De bestaande unit-tests bieden een basis om latere wijzigingen te controleren.