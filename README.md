# Architecture Microservices – ESEN

**Auteur :** Zahra Boubacar  
**Formation :** M2DSSD  
**Établissement :** École Supérieure d'Économie Numérique (ESEN)  
**Année universitaire :** 2026–2027

## Présentation

Ce dépôt regroupe trois travaux pratiques réalisés dans le cadre du module **Architecture Microservices** à l'ESEN. Ils mettent en pratique les services SOAP, leur consommation depuis une API REST et le développement d'une API REST avec Spring Boot.

## Contenu

| TP | Intitulé | Dossier |
| --- | --- | --- |
| TP2 | SOAP Provider | `spring-boot-soap-ws-excellent-complet/spring-boot-soap-ws-excellent/` |
| TP3 | SOAP Consumer | `spring-boot-soap-ws-client1/` |
| TP4 | REST Employee Management | `TP4-REST-Spring-Boot/` |

Le projet SoapUI fourni pour tester l'éligibilité au prêt est `LoanEligibilityProject-soapui-project.xml`.

## Technologies

- Java 17, Spring Boot et Maven
- Spring Web Services (SOAP), JAXB et Spring Web (REST)
- Spring Data JPA, H2
- JUnit, Spring Boot Test et Postman

## Projets

### TP2 – SOAP Provider

Service Web SOAP d'évaluation de l'éligibilité à un prêt à partir des informations d'un demandeur. Le contrat XSD est dans `src/main/resources/loaneligibility.xsd`. Le WSDL est exposé à `http://localhost:8080/ws/loanEligibility.wsdl` lorsque le service est lancé.

Depuis le dossier du projet :

```bash
mvn clean test
mvn spring-boot:run
```

### TP3 – SOAP Consumer

Application Spring Boot exposant une API REST qui reçoit une demande JSON, appelle le fournisseur SOAP et renvoie son résultat. Le provider doit être démarré sur le port 8081, et le consumer écoute sur le port 8082. Voir le README du projet pour les détails et exemples Postman.

```bash
mvn clean test
mvn spring-boot:run
```

### TP4 – REST Employee Management

API CRUD de gestion des employés avec Spring Data JPA et H2, validation des données et gestion centralisée des erreurs. Voir le README du projet pour les routes et les exemples de requêtes.

```bash
mvn clean test
mvn spring-boot:run
```

Pour chaque commande Maven, se placer dans le dossier correspondant, celui qui contient `pom.xml`.

## Objectifs pédagogiques

- Comprendre les architectures orientées services.
- Concevoir et consommer des services Web SOAP.
- Développer des API REST avec Spring Boot.
- Manipuler les données avec Spring Data JPA et implémenter des opérations CRUD.
- Valider les données, gérer les erreurs et tester les applications.

## Auteur

**Zahra Boubacar** — M2DSSD, ESEN  
Année universitaire 2026–2027
