package com.vrp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${cors.allowed-origins}")
    private String[] originesAutorisees;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-optimisation")
                .setAllowedOriginPatterns(originesAutorisees)
                .withSockJS();
    }
}

/*
Cette classe configure **WebSocket** pour permettre la communication en temps réel entre le backend et
le frontend. Voici l'explication détaillée :

## Annotations principales

**`@Configuration`** : Indique que c'est une classe de configuration Spring

**`@EnableWebSocketMessageBroker`** : Active le support de WebSocket avec un broker de messages pour
la communication bidirectionnelle

## Méthode `configureMessageBroker()`

Configure le broker de messages STOMP :

```java
config.enableSimpleBroker("/topic");
```
- Active un broker de messages simple en mémoire
- Les messages envoyés vers `/topic/*` seront broadcastés à tous les abonnés
- Exemple : `/topic/optimisation` pour envoyer des résultats d'optimisation à tous les clients connectés

```java
config.setApplicationDestinationPrefixes("/app");
```
- Définit le préfixe pour les messages envoyés depuis les clients vers le backend
- Exemple : `/app/optimiser` pour déclencher une optimisation depuis le frontend

## Méthode `registerStompEndpoints()`

Configure les points de connexion WebSocket :

```java
registry.addEndpoint("/ws-optimisation")
```
- Crée un endpoint WebSocket accessible à l'URL `/ws-optimisation`
- Les clients se connectent à cet endpoint pour établir la connexion WebSocket

```java
.setAllowedOriginPatterns("*")
```
- Autorise les connexions depuis n'importe quelle origine (CORS)
- En production, il faudrait restreindre à votre domaine frontend

```java
.withSockJS();
```
- Active SockJS comme fallback si WebSocket n'est pas supporté par le navigateur
- Permet la communication via d'autres protocoles (XHR, etc.) si WebSocket échoue

## Utilisation typique

Cette configuration permet :
- **Frontend → Backend** : Envoyer des commandes via `/app/*`
- **Backend → Frontend** : Diffuser des résultats via `/topic/*`
- **Communication temps réel** : Idéal pour les mises à jour d'optimisation en direct

C'est très utile pour votre application VRP pour envoyer les résultats d'optimisation en temps réel sans que le frontend ait à faire des requêtes répétées.
 */