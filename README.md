# 📓 Auth Notes API – Spring Boot

API REST sécurisée permettant de gérer des notes avec catégories, développée avec **Spring Boot**.  
Inclut l’**authentification JWT**, les opérations CRUD complètes, et un filtrage par utilisateur.

---

## ✨ Fonctionnalités

- 🔐 **Authentification JWT** (inscription, connexion, vérification du numéro de téléphone et Email par OTP, gestion de token)
- 📝 **CRUD Notes** : création, lecture, modification, suppression
- 🗂 **Catégories** : organisation des notes par catégories
- 👤 **Gestion par utilisateur** : chaque utilisateur voit uniquement ses propres notes
- 🔍 **Filtrage & recherche** par titre, contenu, catégorie
- 📅 **Dates de création et mise à jour** automatiques
- 📄 Documentation API via **Swagger/OpenAPI**

---

## 🛠 Stack technique

- **Java 17+**
- **Spring Boot 3.x**
  - Spring Web
  - Spring Data JPA
  - Spring Security + JWT
- **Hibernate**
- **MySQL** (ou PostgreSQL)
- **Maven**
- **Lombok**
- **Swagger / Springdoc OpenAPI**

---

## 📂 Structure du projet

