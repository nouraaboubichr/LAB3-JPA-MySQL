# Validation effectuée

Le code de l'application a été compilé pour Java 21 avec ECJ, puis lancé avec les
bibliothèques Spring Boot 3.2.0 et Hibernate 6.3.1.Final. Les appels HTTP réels
ci-dessous ont été effectués sur le serveur local avec le profil de test H2
en mémoire, compatible avec la syntaxe MySQL.

| Opération | Statut HTTP obtenu |
| --- | --- |
| Création d'une catégorie | 201 |
| Création d'un produit | 201 |
| Consultation d'un produit | 200 |
| Pagination et tri | 200 |
| Produits d'une catégorie (JPQL) | 200 |
| Recherche du produit | 200 |
| Modification du produit | 200 |
| Création d'une commande et d'un item | 201 |
| Consultation de la commande | 200 |
| Suppression d'un produit référencé par une commande | 409 |
| Création d'un produit temporaire | 201 |
| Suppression du produit temporaire | 204 |
| Consultation après suppression | 404 |
| Validation de données produit invalides | 400 |
| Pagination invalide | 400 |
| Commande avec un produit inexistant | 404 |

La connexion MySQL et les tests Maven/MockMvc n'ont pas été exécutés dans cet
environnement. La configuration principale est MySQL, et H2 est réservé à la validation.
