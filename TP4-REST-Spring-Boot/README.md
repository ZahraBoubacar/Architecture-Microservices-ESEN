# TP4 — Service Web REST avec Spring Boot

**Projet :** gestion des employés (Employee)  
**Stack :** Java 17, Spring Boot 3.5.7, Spring Web, Spring Data JPA, Hibernate, H2, Jakarta Validation, Maven.

## 1. Fonctionnalités

- API REST CRUD complète pour les employés.
- Persistance avec Spring Data JPA et base H2 en mémoire.
- Validation des champs : prénom, nom et adresse e-mail.
- Adresse e-mail unique.
- Gestion centralisée des erreurs : 400, 404 et 409.
- Tests d'intégration avec MockMvc.

## 2. Prérequis

- JDK 17 ou supérieur.
- Maven 3.6.3 ou supérieur.
- Postman (pour tester l'API).

Vérifier l'installation :

```bash
java -version
mvn -version
```

## 3. Compiler et tester

Depuis le dossier qui contient `pom.xml` :

```bash
mvn clean test
```

Pour compiler sans lancer les tests :

```bash
mvn clean package -DskipTests
```

Résultat attendu : `BUILD SUCCESS`.

## 4. Démarrer l'application

```bash
mvn spring-boot:run
```

L'API écoute sur :

`http://localhost:8083/api/v1/employees`

Le port 8083 est choisi pour éviter le conflit avec d'autres applications locales.

## 5. Tester avec Postman

Pour toutes les requêtes POST et PUT :
- Méthode : `POST` ou `PUT`
- Header : `Content-Type: application/json`
- Body : `raw` → `JSON`

### Ajouter un employé

`POST http://localhost:8083/api/v1/employees`

```json
{
  "firstName": "Amine",
  "lastName": "Ali",
  "emailId": "amine@example.com"
}
```

Réponse attendue : `201 Created`, avec l'identifiant généré.

### Lister les employés

`GET http://localhost:8083/api/v1/employees`

Réponse attendue : `200 OK` et un tableau JSON.

### Consulter un employé

`GET http://localhost:8083/api/v1/employees/1`

Réponse attendue : `200 OK` si l'identifiant existe, sinon `404 Not Found`.

### Modifier un employé

`PUT http://localhost:8083/api/v1/employees/1`

```json
{
  "firstName": "Amine",
  "lastName": "Boubacar",
  "emailId": "amine.boubacar@example.com"
}
```

Réponse attendue : `200 OK`.

### Supprimer un employé

`DELETE http://localhost:8083/api/v1/employees/1`

Réponse attendue : `204 No Content`.

### Vérifier la validation

Envoyer un POST avec un e-mail invalide ou un prénom vide. Résultat attendu : `400 Bad Request` avec les détails des champs invalides.

## 6. Console H2

URL : `http://localhost:8083/h2-console`

Paramètres :
- JDBC URL : `jdbc:h2:mem:employeedb`
- User Name : `sa`
- Password : laisser vide

La base est en mémoire : ses données sont réinitialisées à l'arrêt de l'application.

## 7. Architecture du code

```text
src/main/java/com/example/rest/ws/
├── controller/
│   └── EmployeeController.java
├── exception/
│   ├── ApiError.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── model/
│   └── Employee.java
├── repository/
│   └── EmployeeRepository.java
├── service/
│   └── EmployeeService.java
└── SpringBootRestWsApplication.java
```

## 8. Tests automatisés

La classe `EmployeeControllerIntegrationTest` vérifie :
- la création d'un employé ;
- le rejet des données invalides ;
- le retour 404 pour un identifiant inexistant ;
- la récupération de la liste.

```bash
mvn clean test
```

---
Projet pédagogique — ESEN — Architecture microservices.
