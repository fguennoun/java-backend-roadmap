# Réseaux et APIs

**Niveau :** Medior

## Objectifs
Illustrer les sockets TCP/UDP, NIO, HTTP, les APIs REST et quelques préoccupations de sécurité et d'exploitation.

## Concepts et démos
| Concept | Classe/fichier de démo |
|---|---|
| C177 DNS, TCP/UDP | `NetworkingDemos.TcpUdpDemo` |
| C178 Socket/ServerSocket | `NetworkingDemos.SocketDemo` |
| C179 I/O bloquant et Selector NIO | `NetworkingDemos.SelectorDemo` |
| C180 Méthodes et codes HTTP | `NetworkingDemos.HttpStatusDemo` |
| C181 Cookies et sessions | `NetworkingDemos.HttpApiDemo` |
| C182 HTTPS/TLS | `NetworkingDemos.TlsDemo` |
| C183 Client HTTP synchrone/asynchrone | `NetworkingDemos.HttpApiDemo` |
| C184 REST CRUD | `NetworkingDemos.HttpApiDemo` |
| C185 Idempotence et versionnement | `NetworkingDemos.HttpApiDemo` |
| C186 Pagination et limitation de débit | `NetworkingDemos.HttpApiDemo` |
| C187 Sérialisation JSON | `NetworkingDemos.JsonDemo` |
| C188 WebSocket/gRPC | `NetworkingDemos.WebSocketGrpcNote` |

Le serveur HTTP du laboratoire écoute uniquement sur l'interface loopback et un port éphémère, puis s'arrête. Les API HTTP exposent des verbes et statuts sémantiquement cohérents; `Location`, cookies et clés d'idempotence sont explicites. Le token bucket limite les appels; la pagination renvoie un lien de page suivante. TLS protège transport et identité via certificats et validation de chaîne; une instance `SSLContext` seule ne réalise pas une négociation. `java.net.http.WebSocket` est disponible dans le JDK; gRPC utilise généralement HTTP/2 et Protobuf via une bibliothèque externe. Jackson est un choix courant de sérialisation JSON en production; l'écrivain de cette démo n'est pas un parseur général.

### Pièges courants
- Fermer sockets, flux et serveurs, configurer des délais et gérer les exceptions réseau.
- Ne pas faire confiance aux en-têtes/cookies clients; utiliser TLS et attributs de cookie adaptés.
- Une opération POST n'est pas idempotente par défaut; définir le périmètre et la durée de conservation des clés.
- Ne pas inventer une pagination stable sans tri déterministe.

## Questions d'entretien
1. **TCP vs UDP?** TCP fournit un flux fiable et ordonné; UDP des datagrammes sans garantie de livraison.
2. **Pourquoi un Selector?** Multiplexer plusieurs canaux non bloquants avec peu de threads.
3. **Que signifie idempotent?** Répéter la même requête produit le même effet final.
4. **Pourquoi utiliser TLS?** Confidentialité, intégrité et authentification du serveur (et éventuellement du client).

## Exécution
```powershell
mvn -q -pl m16-networking-apis -am package
java -cp m16-networking-apis\target\classes;m00-common\target\classes com.roadmap.m16.Main
```
