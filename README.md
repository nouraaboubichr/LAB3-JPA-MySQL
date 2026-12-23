# LAB3 – Spring Data JPA / Hibernate / MySQL

Java 21, Spring Boot 3.2.0, Maven. L'application propose une API REST pour les
catégories, les produits et les commandes ainsi qu'une persistance MySQL.

## Démarrage (IntelliJ IDEA ou terminal)

1. Démarrer MySQL (XAMPP, MySQL Workbench ou serveur MySQL).
2. Exécuter `src/main/resources/db/01-create-database.sql`.
3. Vérifier `src/main/resources/application.properties`. Par défaut l'utilisateur
   est root et le mot de passe est vide (configurer DB_USER et DB_PASSWORD ou
   modifier les propriétés si votre installation est différente).
4. Ouvrir le projet Maven dans IntelliJ, sélectionner Java 21.
5. Exécuter :

```bash
mvn clean install
mvn spring-boot:run
```

L'API écoute sur http://localhost:8080. Hibernate crée/met à jour les quatre tables
dans lab3_db. Pour ajouter des exemples, exécuter ensuite le script 02-data.sql
dans MySQL Workbench. Le script 03-verification.sql affiche les données et jointures.
Les scripts sont manuels : leur exécution n'est pas répétée automatiquement.

## Architecture et relations

- Category 1 — N Product (category_id, LAZY côté produit).
- Order 1 — N OrderItem (order_id, cascade ALL et orphanRemoval).
- Product 1 — N OrderItem (product_id, EAGER du côté item).
- Packages : model, repository, dto, service, controller, exception.
- Le service retourne des DTO dans des transactions : pas de cycle JSON ni de
  parcours d'entités détachées.

Les accesseurs et constructeurs sont écrits explicitement plutôt que générés par
Lombok ; la dépendance Lombok demandée reste dans le pom.xml.

## Endpoints

| Méthode | Route | Succès |
| --- | --- | --- |
| POST | /api/categories | 201 |
| GET | /api/categories | 200 |
| GET | /api/categories/{id} | 200 |
| GET | /api/categories/{id}/products | 200 |
| POST | /api/products | 201 |
| GET | /api/products/{id} | 200 |
| GET | /api/products?page=0&size=10&sort=price&direction=asc | 200 |
| GET | /api/products/search?keyword=phone | 200 |
| PUT | /api/products/{id} | 200 |
| DELETE | /api/products/{id} | 204 |
| POST | /api/orders | 201 |
| GET | /api/orders/{id} | 200 |

Le nom d'un produit est unique. Un produit référencé par une commande ne peut pas
être supprimé (409 Conflict). Les DTO invalides donnent 400 et les ressources
inexistantes donnent 404.

### Exemple de création d'une catégorie

```json
{"name":"Électronique"}
```

### Exemple de création d'un produit

```json
{"name":"Smartphone","price":699.99,"categoryId":1}
```

Remplacer 1 par l'identifiant de la catégorie réellement créée.

### Exemple de création d'une commande

```json
{"items":[{"productId":1,"quantity":2}]}
```

La date et les identifiants sont générés automatiquement.

## Postman

Importer les deux fichiers JSON du répertoire postman. Sélectionner
**Lab3 Local**, puis exécuter la collection dans son ordre. Les identifiants
sont récupérés automatiquement et enregistrés dans les variables d'environnement.

## Tests

`mvn test` utilise H2 en mémoire (profil test, mode de compatibilité MySQL).
L'application lancée normalement utilise exclusivement MySQL. Les tests MockMvc
couvrent les relations, CRUD, pagination, la validation et les erreurs de persistance.
<img width="641" height="317" alt="image" src="https://github.com/user-attachments/assets/98c6f543-c2d1-4e92-b813-4fe61f053f6c" />
<img width="639" height="110" alt="image" src="https://github.com/user-attachments/assets/659755da-f807-4878-8733-f2d000e61c42" />


