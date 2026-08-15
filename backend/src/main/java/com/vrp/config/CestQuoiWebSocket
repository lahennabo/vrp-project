**WebSocket** est un protocole de communication qui permet une **connexion bidirectionnelle en temps réel** entre un client (navigateur) et un serveur.

## Différence avec HTTP classique

**HTTP classique (requête/réponse) :**
- Client envoie une requête → Serveur répond → Connexion fermée
- Pour avoir des mises à jour, le client doit constamment faire des requêtes (polling)
- Exemple : Le frontend demande "Y a-t-il de nouvelles tournées ?" toutes les 5 secondes

**WebSocket :**
- Connexion persistante ouverte entre client et serveur
- Le serveur peut envoyer des messages au client à tout moment
- Le client peut envoyer des messages au serveur à tout moment
- Exemple : Le serveur envoie automatiquement "Nouvelle tournée créée" dès qu'elle est prête

## Avantages pour votre application VRP

**Sans WebSocket :**
- L'utilisateur doit cliquer sur "Rafraîchir" pour voir les nouvelles tournées
- Polling régulier pour vérifier si l'optimisation est terminée
- Latence entre la fin du calcul et l'affichage

**Avec WebSocket :**
- Les résultats d'optimisation apparaissent **instantanément** quand le calcul est fini
- Mises à jour en temps réel de la carte quand de nouvelles tournées sont créées
- Moins de charge serveur (pas de requêtes répétées)

## Analogie

**HTTP** = Appeler quelqu'un et raccrocher après chaque question
**WebSocket** = Garder la ligne téléphonique ouverte pour parler en continu

Dans votre cas, WebSocket est parfait pour envoyer les résultats d'optimisation VRP en temps réel sans que l'utilisateur ait à rafraîchir la page.