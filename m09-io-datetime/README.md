# Entrées/sorties et dates-heures

**Niveau :** intermédiaire

## Objectifs
Choisir une API d’E/S adaptée aux octets ou au texte, manipuler des chemins portables, traiter les dates avec fuseaux et éviter les pièges de sérialisation.

## Concepts et démonstrations

| Concept | Classe/fichier de démonstration |
|---|---|
| C94 Flux d’octets et flux de caractères | `com.roadmap.m09.Main.demonstrateFilesAndStreams` |
| C95 Flux tamponnés | idem |
| C96 `Path` et `Files` (NIO.2) | idem |
| C97 Canaux, tampons, sélecteurs | idem ; `FileChannel`/`ByteBuffer`, sélecteurs expliqués ci-dessous |
| C98 Sérialisation | `Main.demonstrateSerialization` |
| C99 `serialVersionUID`, `transient` et risque de sécurité | idem |
| C100 Encodages et UTF-8 | `Main.demonstrateFilesAndStreams` |
| C101 Expressions régulières | idem |
| C102 `LocalDate` et `LocalDateTime` | `Main.demonstrateDates` |
| C103 `Instant` et `ZonedDateTime` | idem |
| C104 `Duration`, `Period`, `DateTimeFormatter` | idem |

## Théorie concise
- **C94-C95 :** les flux d’octets (`InputStream`/`OutputStream`) conviennent au binaire ; lecteurs/écrivains convertissent les octets en caractères. Le buffering réduit les appels système et fournit des opérations pratiques par ligne.
- **C96-C97 :** NIO.2 sépare chemins (`Path`) et opérations (`Files`). Un `ByteBuffer` alterne écriture/lecture via `flip()`. `FileChannel` permet des E/S par blocs et du positionnement. Un `Selector` multiplexe des canaux réseau non bloquants ; les canaux de fichiers ordinaires ne sont pas sélectionnables.
- **C98-C99 :** la sérialisation Java reconstruit un graphe d’objets. Un `serialVersionUID` explicite contrôle la compatibilité ; `transient` exclut un champ du flux, sans garantir son effacement en mémoire.
- **C100-C101 :** préciser le charset, normalement UTF-8, pour éviter les différences de plateforme. Les expressions régulières valident une forme, pas la réalité métier ; la détection exhaustive d’adresses e-mail est rarement souhaitable.
- **C102-C104 :** `LocalDate`/`LocalDateTime` sont des valeurs civiles sans fuseau ; `Instant` représente un point UTC ; `ZonedDateTime` applique les règles régionales et l’heure d’été. `Duration` mesure du temps écoulé ; `Period` exprime des unités calendaires.

## Pièges courants
- Utiliser `Reader` sur des octets arbitraires ou accepter le charset par défaut.
- Traiter un `LocalDateTime` comme un instant absolu, ou remplacer un fuseau régional par un décalage fixe.
- Désérialiser des données non fiables : la désérialisation native peut instancier des types inattendus et exécuter des gadgets. Éviter les flux non fiables ; préférer un format de données explicite et des filtres stricts si l’interopérabilité impose la sérialisation.
- Oublier `flip()` avant la lecture d’un `ByteBuffer`, ou supposer que tous les canaux fonctionnent avec `Selector`.

## Questions d’entretien
1. **Quand choisir un flux d’octets ?** Pour le binaire ; le texte nécessite décodage avec charset explicite.
2. **Différence entre `Duration` et `Period` ?** Temps écoulé contre durée calendaire.
3. **Pourquoi `Instant` ?** Représentation UTC non ambiguë d’un événement global.
4. **`transient` chiffre-t-il une donnée ?** Non : il l’exclut simplement de la sérialisation Java.

## Exécution
À la racine du projet :
```powershell
mvn -q -pl m09-io-datetime -am package
java -cp m09-io-datetime\target\classes;m00-common\target\classes com.roadmap.m09.Main
```
