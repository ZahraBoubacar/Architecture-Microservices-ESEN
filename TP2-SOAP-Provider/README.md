# Spring Boot SOAP WS — Éligibilité au prêt

Projet Maven / Spring Boot 3.5.7 / Java 17. Le contrat SOAP est généré à partir de `src/main/resources/loaneligibility.xsd`.

## 1. Prérequis

- JDK 17 ou supérieur (JDK 21 convient également)
- Apache Maven 3.9+
- SoapUI (pour les tests manuels)

Vérifier les installations :

```bash
java -version
mvn -version
```

## 2. Ouvrir et tester le projet

Décompresser l'archive, ouvrir un terminal dans le dossier `spring-boot-soap-ws-excellent` (celui qui contient `pom.xml`), puis exécuter :

```bash
mvn clean test
```

Maven télécharge les dépendances à la première exécution, génère les classes JAXB depuis le XSD, compile le code et lance les tests d'intégration.

Résultat attendu : `Tests run: 3, Failures: 0, Errors: 0` puis `BUILD SUCCESS`.

## 3. Démarrer le serveur

Dans le même dossier :

```bash
mvn spring-boot:run
```

Laisser ce terminal ouvert. Le service écoute sur le port 8080.

WSDL : http://localhost:8080/ws/loanEligibility.wsdl

Si le WSDL s'affiche en XML, le service SOAP est exposé. Pour arrêter le serveur : `Ctrl+C`.

## 4. Tests manuels avec SoapUI

1. Ouvrir SoapUI → **File → New SOAP Project**.
2. Project Name : `LoanEligibilityTest`.
3. Initial WSDL : `http://localhost:8080/ws/loanEligibility.wsdl`.
4. Valider, développer l'opération générée et ouvrir `Request 1`.
5. Remplacer le contenu de la requête par l'un des trois scénarios ci-dessous, puis cliquer sur la flèche verte **Submit**.

### Cas 1 — Client éligible

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:loan="http://www.example.com/soap/ws/loanEligibility">
  <soapenv:Header/>
  <soapenv:Body>
    <loan:CustomerRequest>
      <loan:customerName>Amine</loan:customerName>
      <loan:age>38</loan:age>
      <loan:yearlyIncome>350000</loan:yearlyIncome>
      <loan:cibilScore>810</loan:cibilScore>
      <loan:employmentMode>GOV</loan:employmentMode>
      <loan:requestedAmount>400000</loan:requestedAmount>
      <loan:tenureMonths>48</loan:tenureMonths>
    </loan:CustomerRequest>
  </soapenv:Body>
</soapenv:Envelope>
```

Attendu : `isEligible=true`, `riskTier=LOW_RISK`, `approvedAmount=400000`, taux annuel `7.5` et mensualité estimée non nulle.

### Cas 2 — Client refusé par les règles métier

Même enveloppe, avec les valeurs suivantes dans `CustomerRequest` :

```xml
<loan:customerName>Sami</loan:customerName>
<loan:age>20</loan:age>
<loan:yearlyIncome>100000</loan:yearlyIncome>
<loan:cibilScore>500</loan:cibilScore>
<loan:employmentMode>UNEMPLOYED</loan:employmentMode>
```

Retirer les éléments `requestedAmount` et `tenureMonths` pour ce scénario.

Attendu : `isEligible=false`, `riskTier=REJECTED`, `approvedAmount=0`, et quatre éléments `CriteriaMismatch` expliquant le refus (âge, revenu, score CIBIL, chômage).

### Cas 3 — Valeur interdite par le XSD

Reprendre une requête valide et remplacer uniquement :

```xml
<loan:employmentMode>GOV</loan:employmentMode>
```

par :

```xml
<loan:employmentMode>FREELANCE</loan:employmentMode>
```

Attendu : un SOAP Fault de validation XSD. `FREELANCE` ne figure pas dans l'énumération `EmploymentMode` du fichier XSD ; le service métier ne doit pas traiter cette requête.

## 5. Logs d'audit

Observer le terminal du serveur pendant les appels SoapUI. Les messages d'audit commencent par `[SOAP-IN]` et `[SOAP-OUT]`, avec un identifiant `correlationId`, un statut et une durée `durationMs`. La validation XSD est exécutée après l'intercepteur d'audit afin que les requêtes invalides puissent également être tracées.

## 6. Captures conseillées pour le rapport

1. Terminal après `mvn clean test` montrant les trois tests réussis et `BUILD SUCCESS`.
2. WSDL ouvert dans le navigateur.
3. Requête et réponse SoapUI du client éligible.
4. Réponse SoapUI du client refusé avec les `CriteriaMismatch`.
5. SOAP Fault du scénario `FREELANCE`.
6. Terminal montrant les logs d'audit `[SOAP-IN]` / `[SOAP-OUT]`.

## Remarques

- Le port par défaut est `8080` (`src/main/resources/application.yml`).
- Si le port est déjà occupé, arrêter l'autre application qui l'utilise ou modifier `server.port`.
- Les règles et taux de calcul sont des règles de démonstration pédagogique, pas une décision bancaire réelle.
