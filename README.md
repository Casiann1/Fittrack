# FitTrack Core

Backend Java (OOP) pentru o aplicație de urmărire a nutriției și antrenamentelor, gândit pentru date nutriționale granulare compatibile cu **USDA FoodData Central API**.

## Ce include momentan
- **Model nutrițional detaliat:**
  - `MacroTargets` pentru totalurile zilnice (calorii, proteine, carbohidrați, grăsimi, fibre).
  - Interfața `Nutrient` implementată de enum-urile `Micronutrient`, `FatType`, `CarbType` și `AminoAcid` (polimorfism și stocare unificată).
  - `NutrientProfile` imutabil cu metode de scalare (`scale`) și combinare (`merge`) pentru porții, mese și totaluri zilnice.
- **Modele de domeniu:** enum-uri pentru nivel de activitate, tipuri de cardio, obiective fitness, mese, categorii de exerciții și grupe musculare.
- **Cod scris curat:** validări cu excepții custom (`InvalidMeasurementException`) și implementări manuale pentru `equals()`, `hashCode()` și `toString()`.

## Structura proiectului
```text
src/main/java/com/fittrack/
├── exception/         # Excepții custom
└── model/
    ├── enums/         # ActivityLevel, Nutrient, Micronutrient, FatType, CarbType, AminoAcid etc.
    └── nutrition/     # MacroTargets, NutrientProfile (și în lucru: FoodItem, FoodEntry, Meal)
