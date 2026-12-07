# ENSET Bank — Rapport du projet

## 1. Présentation

Ce projet est une preuve de concept d’une application bancaire permettant de gérer des bénéficiaires et des virements. Le périmètre présenté dans ce rapport couvre les travaux jusqu’à la question 5 : architecture, services métier et assistant conversationnel. Les questions 6 à 9 sont recensées comme évolutions futures et ne sont pas présentées comme réalisées.

L’application adopte CQRS et Event Sourcing avec Axon Framework. Les commandes métier produisent des événements, puis les projections de lecture sont mises à jour par des gestionnaires d’événements. Les captures d’écran des essais manuels sont conservées dans [`docs/tests/`](docs/tests/).

## 2. Périmètre et état d’avancement

| Question | Sujet | État dans ce dépôt |
|---|---|---|
| 1 | Préparation et consignes | Dépôt de code, organisation Maven et rapport documentés. Les démarches externes (Google Sheet, visibilité du dépôt et rendu Classroom) restent à effectuer ou à confirmer séparément. |
| 2 | Architecture technique et diagramme de classes | Architecture et diagramme global présents dans [`docs/diagrams/`](docs/diagrams/). |
| 3 | Gestion des bénéficiaires | Service développé avec commandes, événements, projections de lecture et contrôles métier. |
| 4 | Gestion des virements | Service développé avec CQRS/Event Sourcing, montant minimum, simulation du solde et transitions d’état. |
| 5 | Assistant conversationnel | Service chatbot développé avec Spring AI, outils de consultation et endpoint de conversation. |
| 6–9 | Discovery, Gateway, configuration, interface Web, DevOps et sécurité | Évolutions futures (voir la section [Travaux futurs](#9-travaux-futurs)). |

## 3. Architecture technique

Le schéma ci-dessous présente l’architecture cible et les principaux échanges entre les services. Dans l’implémentation actuelle, les trois services métier/conversationnels existent, Axon Server est lancé par Docker Compose et les bases sont des instances H2 en mémoire. La Gateway, Eureka, Config Server et les interfaces Web/mobile illustrés sont des éléments prévus, mais pas encore implémentés.

![Architecture technique cible](docs/diagrams/arch.png)

### Composants implémentés

- **`beneficiary-service`** : commandes et lectures de bénéficiaires, port `8081`.
- **`transfer-service`** : commandes et lectures de virements, port `8082`.
- **`chat-bot-service`** : assistant conversationnel, port `8083`.
- **Axon Server** : bus de commandes/événements et Event Store ; ports `8024` (console) et `8124` (communication).
- **H2** : base en mémoire distincte pour les projections des services bénéficiaires et virements.
- **Spring AI** : intégration du modèle conversationnel et déclaration des outils utilisés par l’assistant.

Les services bénéficiaires et virements communiquent avec Axon Server à `localhost:8124`. Le chatbot consulte les API de lecture des services métier par HTTP via `RestClient` (`localhost:8081` et `localhost:8082`). Les opérations de lecture exposées au chatbot couvrent la liste et la recherche d’un bénéficiaire, la liste des virements et les virements d’un bénéficiaire.

### Diagramme de classes global

![Diagramme de classes global](docs/diagrams/diagram_classes.png)

Le diagramme représente les agrégats `BeneficiaryAggregate` et `TransferAggregate`, leurs événements et les entités de projection `Beneficiary` et `Transfer`. Les types de personne sont `PHYSIQUE` et `MORALE`. Les types de virement sont `NORMAL` et `INSTANTANE`, et les états possibles sont `PENDING`, `EXECUTED`, `REJECTED` et `CANCELED`.

## 4. Gestion des bénéficiaires — question 3

Un bénéficiaire comprend un identifiant, un nom, un prénom, un RIB et un type de personne. Le service sépare les responsabilités :

- côté commande : création et mise à jour par les contrôleurs et commandes Axon ;
- côté lecture : consultation des projections alimentées par les événements ;
- côté Event Sourcing : événements `BeneficiaryCreatedEvent` et `BeneficiaryUpdatedEvent`.

À la création, le service exige un nom et un type de personne et contrôle le RIB. Pour ce POC, le RIB doit comporter 24 chiffres après suppression des espaces et ne doit pas commencer par `0000`. Cette vérification est locale et ne remplace pas l’appel à un service bancaire réel.

Endpoints principaux :

| Méthode | Endpoint | Fonction |
|---|---|---|
| `POST` | `/commands/beneficiaries` | Créer un bénéficiaire |
| `PUT` | `/commands/beneficiaries/{id}` | Mettre à jour un bénéficiaire |
| `GET` | `/query/beneficiaries` | Lister les bénéficiaires |
| `GET` | `/query/beneficiaries/{id}` | Rechercher un bénéficiaire par identifiant |

#### Captures de tests manuels

Création réussie :

![Création réussie d’un bénéficiaire](docs/tests/s1/test2.png)

Rejet d’un RIB invalide :

![Rejet d’un bénéficiaire avec RIB invalide](docs/tests/s1/test1.png)

Lecture des bénéficiaires :

![Liste des bénéficiaires](docs/tests/s1/test3.0.png)

Axon Server permet de constater la persistance des événements :

![Événement de création d’un bénéficiaire dans Axon Server](docs/axon_image.png)

## 5. Gestion des virements — question 4

Un virement contient un identifiant, l’identifiant du bénéficiaire, le RIB du compte débité, un montant, une description, une date, un type et un état.

À la création, le service vérifie que le montant est strictement supérieur à `100 DH` et simule le contrôle du solde. Pour la simulation, un compte dont le RIB commence par `9999` dispose de `500 DH` ; les autres comptes disposent de `50 000 DH`. Il s’agit d’une règle de démonstration, et non d’une consultation de compte réelle.

Les états et transitions autorisées sont :

```text
PENDING -> EXECUTED
PENDING -> REJECTED
PENDING -> CANCELED
```

Les états terminaux `EXECUTED`, `REJECTED` et `CANCELED` ne peuvent plus être modifiés. Les événements utilisés sont `TransferCreatedEvent` et `TransferStatusUpdatedEvent`.

Endpoints principaux :

| Méthode | Endpoint | Fonction |
|---|---|---|
| `POST` | `/commands/transfers` | Créer un virement |
| `PUT` | `/commands/transfers/{id}/status?status=...` | Mettre à jour son état |
| `GET` | `/query/transfers` | Lister les virements |
| `GET` | `/query/transfers/{id}` | Rechercher un virement |
| `GET` | `/query/transfers/beneficiary/{beneficiaryId}` | Lister les virements d’un bénéficiaire |

#### Captures de tests manuels

Le montant égal à `100 DH` est rejeté :

![Rejet du montant minimum](docs/tests/s2/test4.png)

La simulation détecte un solde insuffisant :

![Rejet pour solde insuffisant](docs/tests/s2/test5.png)

Un virement valide est créé :

![Création d’un virement valide](docs/tests/s2/test6.png)

Une transition autorisée vers `EXECUTED` réussit :

![Passage du virement à EXECUTED](docs/tests/s2/test7.png)

Une transition depuis un état terminal est rejetée :

![Rejet d’une transition d’état interdite](docs/tests/s2/test8.png)

Axon Server affiche les événements du virement :

![Événements de virement dans Axon Server](docs/tests/s2/test9.png)

## 6. Assistant conversationnel — question 5

Le `chat-bot-service` expose `POST /chat/ask` et reçoit une question dans le corps JSON. Il s’appuie sur Spring AI et le modèle `gpt-4o-mini`. Les outils disponibles permettent de consulter les bénéficiaires et les virements ; l’assistant formule sa réponse à partir de ces données.

La clé du fournisseur LLM est lue depuis la variable d’environnement `OPENAI_API_KEY` et ne doit pas être enregistrée dans le dépôt. Le service nécessite une clé valide ainsi que le démarrage des API de lecture des services métier.

Exemple de requête :

```json
{
  "question": "Liste tous mes bénéficiaires enregistrés."
}
```

Endpoint : `POST http://localhost:8083/chat/ask`

![Test du chatbot via Swagger](docs/tests/ask.png)

## 7. Organisation du dépôt et lancement local

```text
beneficiary-service/   Service de gestion des bénéficiaires
transfer-service/      Service de gestion des virements
chat-bot-service/      Assistant conversationnel
docs/                  Diagrammes et captures de tests
docker-compose.yml     Axon Server
pom.xml                POM Maven racine
```

Les services disposent chacun de leur propre `pom.xml` et wrapper Maven. Le POM racine ne référence actuellement que `beneficiary-service` ; les trois applications ne sont donc pas encore réunies dans un réacteur Maven multi-modules complet.

### Prérequis

- Java 21
- Docker et Docker Compose
- Une clé API compatible avec le client Spring AI du chatbot

### Démarrage

Depuis la racine du dépôt, démarrer Axon Server :

```powershell
docker compose up -d axon-server
```

Dans trois terminaux séparés, démarrer chaque application depuis son dossier :

```powershell
.\mvnw.cmd spring-boot:run
```

Avant de lancer le chatbot, définir `OPENAI_API_KEY` dans l’environnement du terminal. Les interfaces Swagger sont disponibles à `/swagger-ui/index.html` sur le port de chaque service, par exemple `http://localhost:8081/swagger-ui/index.html`.

> Les bases H2 étant configurées en mémoire, leurs données sont temporaires et disparaissent à l’arrêt des services.

## 8. Limites actuelles

- Les contrôles RIB et solde sont des simulations locales adaptées au POC.
- Les données de lecture sont stockées dans H2 en mémoire.
- Les appels du chatbot vers les services métier utilisent des URL locales fixes ; le routage via une Gateway ou la découverte de services n’est pas encore configuré.
- Aucune interface Web/mobile n’est livrée dans le dépôt.

## 9. Travaux futurs

Les questions suivantes constituent les prochaines étapes du projet :

1. **Question 6 — Services techniques** : ajouter Eureka/Consul, Spring Cloud Gateway et Config Server ; centraliser la configuration et remplacer les URL locales fixes.
2. **Question 7 — Interface Web** : réaliser le frontend React ou Angular et l’intégrer via la passerelle API.
3. **Question 8 — DevOps** : ajouter les Dockerfiles, compléter Docker Compose et définir un pipeline automatisé de compilation, tests et déploiement (GitHub Actions ou Jenkins, puis Kubernetes si pertinent).
4. **Question 9 — Sécurité** : définir l’authentification, les rôles et autorisations, la gestion des secrets, ainsi que la protection des communications inter-services (TLS et mécanisme d’identité adapté).
5. **Évolution de l’intégration MCP** : faire évoluer les connexions locales actuelles vers une intégration distribuée cohérente avec l’architecture cible.

## 10. Technologies

Java 21 · Spring Boot · Spring Web · Spring Data JPA · H2 · Axon Framework · Axon Server · Spring AI · MCP · Maven · Docker Compose · Swagger/OpenAPI
