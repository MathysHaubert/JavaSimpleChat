# JavaSimpleChat

Une application de chat client-serveur en Java utilisant des sockets TCP bruts et la sérialisation d'objets Java.

## Description

JavaSimpleChat est un système de messagerie multi-utilisateurs basé sur une architecture client-serveur. Le serveur gère plusieurs clients simultanément grâce au multi-threading, et prend en charge à la fois la messagerie directe (entre deux clients) et la messagerie de groupe.

## Fonctionnalités

- **Messagerie directe** : envoi de messages entre deux clients identifiés par leur UUID
- **Messagerie de groupe** : les clients peuvent envoyer des messages à un groupe (ex : `general`)
- **Multi-threading** : chaque client est géré dans un thread dédié côté serveur
- **Identification automatique** : à la connexion, chaque client reçoit la liste des groupes disponibles
- **Reconnexion automatique** : le client tente jusqu'à 5 reconnexions en cas d'échec
- **Client multi-thread** : possibilité de simuler plusieurs clients simultanément via `MultiThreadClient`

## Architecture

```
src/
├── Main.java                   # Point d'entrée du serveur (port 8080)
├── ClientHandler.java          # Gestion d'un client côté serveur (Runnable)
├── ClientManagerSingleton.java # Singleton gérant tous les clients connectés
├── GroupManagerSingleton.java  # Singleton gérant les groupes de discussion
├── Group.java                  # Modèle d'un groupe
├── MessageDTO.java             # Objet de transfert pour les messages (sérialisable)
├── MessageTypeEnum.java        # Enumération des types de messages
├── SocketClient.java           # Client interactif en ligne de commande
└── MultiThreadClient.java      # Lanceur de plusieurs clients simultanés
```

### Composants principaux

| Classe | Rôle |
|--------|------|
| `Main` | Démarre le serveur sur le port **8080** et crée le groupe `general` par défaut |
| `ClientHandler` | Thread dédié à chaque client : identification, routage des messages |
| `ClientManagerSingleton` | Registre centralisé des clients connectés (sockets, flux I/O) |
| `GroupManagerSingleton` | Registre centralisé des groupes et de leurs membres |
| `SocketClient` | Client interactif permettant d'envoyer des messages via la console |
| `MultiThreadClient` | Lance plusieurs instances de `SocketClient` en parallèle |
| `MessageDTO` | DTO sérialisable contenant `from`, `to`, `content` et `type` |
| `MessageTypeEnum` | Types de messages : `IDENTIFICATION`, `MESSAGE`, `GROUP` |

## Prérequis

- **Java 8** ou supérieur
- Aucune dépendance externe

## Lancer l'application

### 1. Compiler les sources

```bash
javac src/*.java -d out/
```

### 2. Démarrer le serveur

```bash
java -cp out Main
```

Le serveur démarre sur le port `8080` et crée automatiquement un groupe `general`.

### 3. Démarrer un client

```bash
java -cp out SocketClient
```

Au démarrage, le client :
1. Se connecte au serveur et s'identifie avec un UUID aléatoire
2. Reçoit la liste des groupes disponibles
3. Demande la destination (UUID d'un autre client ou nom d'un groupe ; laisser vide pour envoyer au serveur)
4. Permet d'envoyer des messages en continu via la console

### 4. Simuler plusieurs clients

```bash
java -cp out MultiThreadClient
```

Le nombre de clients simultanés est contrôlé par la constante `CLIENT_NUMBER` dans `MultiThreadClient.java` (valeur par défaut : `1`).

## Protocole de communication

Les échanges utilisent la sérialisation Java (`ObjectInputStream` / `ObjectOutputStream`) via des objets `MessageDTO`.

### Flux d'identification

```
Client  ──[IDENTIFICATION from=<uuid>]──►  Serveur
Client  ◄──[IDENTIFICATION from=<server_uuid>, content=<groups>]──  Serveur
```

### Messagerie directe

```
Client A  ──[MESSAGE from=<uuidA>, to=<uuidB>, content="..."]──►  Serveur  ──►  Client B
```

### Messagerie de groupe

```
Client A  ──[MESSAGE from=<uuidA>, to="general", content="..."]──►  Serveur  ──►  Tous les membres du groupe
```

## Design Patterns utilisés

- **Singleton** : `ClientManagerSingleton` et `GroupManagerSingleton` assurent une instance unique partagée entre tous les threads
- **DTO (Data Transfer Object)** : `MessageDTO` encapsule les données échangées entre client et serveur
- **Strategy / Runnable** : `ClientHandler` implémente `Runnable` pour être exécuté dans un thread dédié
