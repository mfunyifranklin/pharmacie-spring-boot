# Gestion d'une pharmacie – Projet Spring Boot (Thème 6)

INPTIC – Licence 2 Génie Informatique – Module « Framework Java ».

Application web (Spring Boot 3, Thymeleaf, Spring Security, Spring Data JPA, MySQL) pour gérer le catalogue de
médicaments, le stock par lot avec date de péremption, les ventes au comptoir, les ordonnances et les
approvisionnements.

## Prérequis
- Java 17+, Maven 3.8+, MySQL 8 démarré en local (port 3306)

## Installation
1. Créer la base et charger les données de démonstration :
   `mysql -u root -p < database/pharmacie.sql`
   (la base est aussi créée automatiquement au démarrage ; les tables sont gérées par Hibernate)
2. Définir les identifiants MySQL (aucun mot de passe n'est stocké dans le dépôt) :
   - Linux/macOS : `export DB_USER=root DB_PASSWORD=votre_mot_de_passe`
   - Windows (PowerShell) : `$env:DB_USER="root"; $env:DB_PASSWORD="votre_mot_de_passe"`
3. Lancer : `mvn spring-boot:run` puis ouvrir http://localhost:8080
4. Lancer les tests : `mvn test`

## Comptes de test (créés au premier démarrage, mots de passe chiffrés en BCrypt)
| Rôle | Identifiant | Mot de passe par défaut |
|---|---|---|
| Administrateur | admin | Admin@2025 |
| Pharmacien | pharmacien | Pharma@2025 |
| Vendeur | vendeur | Vendeur@2025 |

Les mots de passe peuvent être changés avec les variables `DEMO_MDP_ADMIN`, `DEMO_MDP_PHARMACIEN`, `DEMO_MDP_VENDEUR`.

## Droits par rôle
- **Vendeur** : consulte le catalogue, enregistre les ventes, imprime les tickets.
- **Pharmacien** : tout ce que fait le vendeur + médicaments (CRUD), fournisseurs, approvisionnements, ordonnances, alertes, rapport journalier.
- **Administrateur** : tous les droits + comptes utilisateurs et journal des actions.

## Fonctionnalités du thème
| Code | Fonctionnalité | Où |
|---|---|---|
| F1 | Catalogue (DCI, forme, prix) | `/medicaments` |
| F2 | Stock par lot avec péremption | `/medicaments/{id}/lots` |
| F3 | Vente au comptoir + ticket | `/ventes/nouvelle`, `/ventes/{id}/ticket` |
| F4 | Alertes stock minimum / péremption proche | `/alertes`, tableau de bord |
| F5 | Approvisionnement fournisseurs | `/approvisionnements` |
| F6 | Ordonnances | `/ordonnances` |
| F7 | Rapport des ventes journalier | `/rapports/journalier` |

## Règles de gestion
- **R1** : un lot périmé n'est jamais vendu (exclu de la requête de sortie de stock).
- **R2** : sortie de stock FEFO (lot le plus proche de la péremption d'abord) – `VenteService`, `LotRepository.findDisponiblesFefo`.
- **R3** : un médicament sous ordonnance exige un numéro d'ordonnance existant.

## Socle commun (S1 à S8)
S1 rôles et Spring Security · S2 CRUD + confirmation de suppression · S3 recherche/tri/pagination (médicaments, fournisseurs, ordonnances, ventes…) ·
S4 Bean Validation en français · S5 `@ControllerAdvice` + pages d'erreur · S6 `@Transactional` (vente, approvisionnement) ·
S7 tableau de bord (6 indicateurs) · S8 journal des actions (`/journal`, réservé à l'administrateur).

## Architecture
`config` (sécurité, comptes de test) · `entity` · `repository` · `service` (règles métier) · `controller` · `dto` · `exception`
· `resources/templates` (vues Thymeleaf).

## Version en ligne (démonstration)
Le projet contient un `Dockerfile` et un profil Spring `demo` (base H2 en mémoire, données de démonstration créées au démarrage).
Il est déployé gratuitement sur Render (service web Docker). Le service se met en veille après 15 minutes sans visite :
le premier chargement peut prendre environ une minute. Les données de la version en ligne sont réinitialisées à chaque redémarrage.

Lancer la version démo en local : `mvn spring-boot:run -Dspring-boot.run.profiles=demo` (sans MySQL).
