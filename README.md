# 🇸🇳 SunuXam - Backend (Projet Indépendant Spring Boot 3)

Backend RESTful sécurisé pour l'application nationale de gestion des concours **SunuXam**.

---

## 🛠️ Stack & Prérequis

- **Java** : JDK 17 ou supérieur
- **Framework** : Spring Boot 3.4.3
- **Sécurité** : Spring Security 6 + Authentification stateless JWT (JJWT 0.12.6)
- **Base de données** : PostgreSQL (par défaut) ou H2 en mémoire
- **Documentation API** : Springdoc OpenAPI 3 / Swagger UI
- **Outil de build** : Maven (`mvnw` wrapper inclus)

---

## 🚀 Lancement Rapide du Backend

### Avec le script rapide (Windows) :
Double-cliquez sur `start.bat` ou exécutez dans ce dossier :
```cmd
start.bat
```

### Avec Maven Wrapper :
```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / MacOS
./mvnw spring-boot:run
```

- **API Base URL** : `http://localhost:8080/api`
- **Interface Swagger UI** : `http://localhost:8080/swagger-ui.html`
- **Spécification OpenAPI JSON** : `http://localhost:8080/api-docs`

---

## 🔑 Comptes Pré-configurés (Initialisation Automatique)

| Rôle | Nom | Email | Mot de passe |
|---|---|---|---|
| **Administrateur** | Moustapha Diop | `admin@sunuxam.sn` | `admin123` |
| **Candidat 1** | Moussa Fall | `moussa.fall@sunuxam.sn` | `candidat123` |
| **Candidat 2** | Fatou Diagne | `fatou.diagne@sunuxam.sn` | `candidat123` |
| **Candidat 3** | Amadou Ba | `amadou.ba@sunuxam.sn` | `candidat123` |

---

## 📦 Structure du Projet Backend

```text
src/main/java/sn/sunuxam/concours/
├── config/             # Configuration OpenAPI (Swagger), DataInitializer (données de test)
├── controller/         # AuthController, ConcoursController, CandidatureController, NoteController, AdminController, FileController
├── dto/                # Objets de transfert de données (Auth, Concours, Candidatures, Notes, Stats)
├── model/              # Entités JPA (User, Role, Concours, Epreuve, Candidature, PieceJointe, Note)
├── repository/         # Interfaces Spring Data JPA
├── security/           # JwtUtils, JwtAuthFilter, UserDetailsServiceImpl, SecurityConfig
└── service/            # Logique métier, calcul des moyennes pondérées, délibération automatique
```

---

## 🧪 Compilation & Tests

```bash
.\mvnw.cmd clean compile
.\mvnw.cmd test
```
