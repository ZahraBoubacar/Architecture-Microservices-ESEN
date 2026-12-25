# Partie II — Consumer SOAP + API REST (LoanEligibility)

Ce projet est le **consumer** du service SOAP créé dans la Partie I. Il expose une API REST qui reçoit du JSON, construit un `CustomerRequest`, appelle le fournisseur SOAP et renvoie son `Acknowledgement`.

## Architecture et ports

- Partie I — Provider SOAP : `http://localhost:8081/ws`
- WSDL local utilisé pour générer les classes JAXB : `src/main/resources/wsdl/loanEligibility.wsdl`
- Partie II — Consumer REST : `http://localhost:8082`
- Endpoint REST : `POST http://localhost:8082/getLoanStatus`

Le port 8081 correspond au réglage réel du Provider dans votre environnement (8080 était occupé par `TNSLSNR.EXE`).

## Prérequis

- JDK 17
- Maven 3.9+
- Le projet de la Partie I démarré sur le port 8081

## 1. Générer les classes Java depuis le WSDL et compiler

À la racine de ce projet :

```bash
mvn clean compile
```

Le plugin JAXB génère les classes dans `target/generated-sources/jaxb`, package `com.example.soap.ws.stub`.

## 2. Démarrer le Consumer

```bash
mvn spring-boot:run
```

L'application REST démarre sur le port 8082.

## 3. Tester avec Postman

- Méthode : `POST`
- URL : `http://localhost:8082/getLoanStatus`
- Header : `Content-Type: application/json`
- Body : `raw` → `JSON`

Cas éligible :

```json
{
  "customerName": "Amine",
  "age": 38,
  "yearlyIncome": 350000,
  "cibilScore": 810,
  "employmentMode": "GOV",
  "requestedAmount": 400000,
  "tenureMonths": 48
}
```

Cas non éligible :

```json
{
  "customerName": "Sami",
  "age": 20,
  "yearlyIncome": 100000,
  "cibilScore": 500,
  "employmentMode": "UNEMPLOYED"
}
```

La réponse JSON reprend les données de l'`Acknowledgement` renvoyé par le Provider SOAP. Les règles métier restent centralisées dans le projet de la Partie I.

## Remarque sur le WSDL

Le fichier WSDL est une copie locale du contrat `LoanEligibility` avec les mêmes noms XML, namespace et types que le Provider. Son adresse SOAP est configurée sur `http://localhost:8081/ws`. Si le port ou le namespace du Provider change, adapter `soap.provider.url` dans `src/main/resources/application.yml` et garder le contrat synchronisé.
