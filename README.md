# MalinAssur — Plateforme de gestion d'assurances

MalinAssur est une application web permettant de digitaliser la gestion
d'une compagnie d'assurance.

Initialement développée en Java EE (Servlets/JSP), cette version a été
migrée vers Spring Boot tout en conservant les fonctionnalités métier,
la base de données et les interfaces graphiques du projet initial.

## 1. Fonctionnalités

### Espace commun
- Inscription et authentification.
- Gestion des sessions et des autorisations selon le rôle.
- Déconnexion.
- Navigation adaptée au profil utilisateur.

### Espace client
- Tableau de bord personnalisé.
- Consultation des contrats et des garanties.
- Consultation et règlement des échéances.
- Déclaration et suivi des sinistres.
- Ajout et téléchargement de justificatifs.
- Gestion du profil personnel.
- Assistant conversationnel intelligent utilisant Gemini.

### Espace agent
- Tableau de bord et statistiques.
- Consultation et recherche des clients.
- Création et gestion des contrats.
- Gestion des garanties.
- Traitement et suivi des sinistres.
- Gestion des paiements.
- Accès à un espace client personnel depuis le même compte.
- Retour vers l'espace professionnel sans reconnexion.

### Espace administrateur
- Tableau de bord analytique et indicateurs de performance.
- Gestion des utilisateurs et des rôles.
- Activation et désactivation des comptes.
- Gestion des types d'assurance et des garanties.
- Consultation globale des contrats et des sinistres.
- Statistiques commerciales et financières.

## 2. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 21 | Langage principal |
| Spring Boot 3.4.12 | Framework applicatif |
| Spring MVC | Gestion des requêtes HTTP |
| Hibernate | Persistance des données |
| PostgreSQL | Base de données |
| JSP / JSTL | Vues dynamiques |
| HTML / CSS / JavaScript | Interfaces graphiques |
| Maven | Compilation et dépendances |
| Tomcat embarqué | Serveur web |
| BCrypt | Hachage des mots de passe |
| Gemini API | Assistant conversationnel |

## 3. Architecture

Le projet repose sur une architecture MVC organisée en couches.

```text
Navigateur
    |
    v
AuthFilter
    |
    v
Spring MVC Controllers
    |
    v
Services
    |
    v
DAO / Hibernate
    |
    v
PostgreSQL
```

Les contrôleurs transmettent les données aux vues JSP.

L'injection des dépendances est assurée par Spring à travers
les constructeurs et les annotations @Controller, @Service
et @Repository.

## 4. Migration vers Spring Boot

Les principales modifications réalisées sont :

- Configuration de Spring Boot et de Maven.
- Création de la classe principale MalinAssurApplication.
- Intégration du serveur Tomcat embarqué.
- Remplacement des servlets par des contrôleurs Spring MVC.
- Injection des dépendances dans les contrôleurs et services.
- Déclaration des services et DAO comme composants Spring.
- Configuration centralisée dans application.properties.
- Renforcement des contrôles d'accès selon les rôles.
- Suppression des anciennes servlets et des constructeurs obsolètes.
- Conservation des vues JSP et de la persistance Hibernate.

## 5. Base de données

La base PostgreSQL repose sur les principales tables suivantes :

- app_user
- insurance_type
- coverage
- insurance_type_coverage
- contract
- contract_coverage
- claim
- supporting_document
- payment

Les scripts SQL d'initialisation sont disponibles dans le dossier
sql/ ainsi que dans le fichier init_malinassur_db.sql.

## 6. Structure du projet

```text
MalinAssur-SpringBoot/
|-- pom.xml
|-- README.md
|-- init_malinassur_db.sql
|-- sql/
|-- src/main/
    |-- java/fr/cytech/malinassur/
    |   |-- MalinAssurApplication.java
    |   |-- controller/
    |   |-- dao/
    |   |-- dto/
    |   |-- exception/
    |   |-- filter/
    |   |-- model/
    |   |-- service/
    |   |-- util/
    |-- resources/
    |   |-- application.properties
    |   |-- hibernate.cfg.xml
    |-- webapp/
        |-- css/
        |-- img/
        |-- js/
        |-- WEB-INF/views/
            |-- admin/
            |-- agent/
            |-- client/
            |-- common/
            |-- includes/
```

## 7. Installation et démarrage

### Prérequis

- JDK 21
- Apache Maven
- PostgreSQL
- Git

Aucune installation externe de Tomcat n'est nécessaire.

### Cloner le dépôt

```bash
git clone https://github.com/malakab395/MalinAssur-SpringBoot.git
cd MalinAssur-SpringBoot
```

Le dépôt étant privé, un accès GitHub autorisé est nécessaire.

### Initialiser la base de données

Créer une base PostgreSQL nommée malinassur_db.

Exécuter le script init_malinassur_db.sql ou les scripts du
dossier sql/ dans leur ordre numérique.

Configurer les identifiants PostgreSQL dans :

```text
src/main/resources/hibernate.cfg.xml
```

Hibernate vérifie la conformité du schéma existant au démarrage.

### Compiler le projet

```bash
mvn clean package
```

### Démarrer l'application

```bash
mvn spring-boot:run
```

L'application est accessible à l'adresse :

http://localhost:8081/AssuranceApp/

### Configuration de l'assistant IA

Sous PowerShell, définir la variable d'environnement :

```powershell
$env:GEMINI_API_KEY = "VOTRE_CLE_API"
```

Puis démarrer l'application depuis le même terminal.

La clé API ne doit jamais être publiée sur GitHub.

## 8. Sécurité

- Authentification basée sur les sessions.
- Hachage des mots de passe avec BCrypt.
- Contrôle des accès selon les rôles CLIENT, AGENT et ADMIN.
- Vérification de l'appartenance des contrats et sinistres
  pour les opérations de l'espace client.
- Contrôle des autorisations de téléchargement des justificatifs.
- Validation des données côté serveur.

## 9. Vérification du projet

```bash
mvn clean test
```

Cette commande permet de vérifier la compilation du projet.
En l'absence de tests automatisés, les fonctionnalités doivent
également être vérifiées manuellement depuis le navigateur.

## 10. Projet académique

Projet réalisé dans le cadre de la formation d'ingénieur
en informatique à CY Tech, année universitaire 2026-2027.

Cette version Spring Boot repose sur le travail collectif
réalisé dans le projet Java EE initial.

Dépôt initial : https://github.com/snm-s/JavaEE