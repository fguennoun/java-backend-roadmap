# Multithreading

**Niveau :** intermédiaire

## Objectifs
Créer et arrêter des threads correctement, comprendre la visibilité et l’exclusion mutuelle, et coordonner les producteurs et consommateurs sans blocage permanent.

## Concepts et démonstrations

| Concept | Classe/fichier de démonstration |
|---|---|
| C117 Processus et thread | `com.roadmap.m11.Main.demonstrateThreadBasics` |
| C118 `Thread`, `Runnable`, `Callable` | idem |
| C119 Cycle de vie des threads | idem |
| C120 `start()` versus `run()` | idem |
| C121 `sleep`, `join`, interruption | `Main.demonstrateCoordinationAndInterrupt` |
| C122 Threads daemon | `Main.demonstrateThreadBasics` |
| C123 Méthodes/blocs `synchronized` | `Main.Counter` |
| C124 `wait`/`notifyAll` | `Main.OneSlot` |
| C125 `volatile` et visibilité | `Main.StopFlag` |
| C126 Conditions de course et compteur sûr | `Main.demonstrateSynchronizationAndVisibility` |
| C127 Deadlock, livelock, famine | `Main.demonstrateTryLockAndDeadlockDetection` |
| C128 Producteur-consommateur | `Main.demonstrateProducerConsumer` |

## Théorie concise
- **C117-C120 :** un processus possède ses ressources ; ses threads partagent mémoire et ressources. `Runnable` décrit une tâche sans résultat, `Callable` en retourne un. `start()` lance un thread ; `run()` est un appel normal. Un thread passe par des états observables, mais la transition exacte dépend de l’ordonnanceur.
- **C121-C122 :** `sleep` suspend momentanément le thread courant, `join` attend la fin d’un autre thread. L’interruption est un signal coopératif. Les daemon threads ne maintiennent pas seuls la JVM en vie ; configurer leur daemon status avant `start()`.
- **C123-C126 :** `synchronized` fournit exclusion mutuelle et visibilité par relation happens-before. `volatile` rend les lectures/écritures visibles, mais ne rend pas `count++` atomique. Une course survient lorsque des accès concurrents non protégés touchent l’état partagé.
- **C124/C128 :** `wait` libère le moniteur et réacquiert le verrou au réveil ; toujours vérifier une condition dans une boucle. `notifyAll` évite de réveiller un consommateur de mauvaise catégorie dans des cas plus généraux.
- **C127 :** un deadlock est un cycle d’attentes ; le démo utilise `tryLock` temporisé et vérifie `ThreadMXBean` afin de rester borné. Livelock = activité sans progrès ; famine = accès indéfiniment retardé.

## Pièges courants
- Appeler `run()` en pensant créer un thread, ou lire `Thread.State` comme une synchronisation fiable.
- Ignorer `InterruptedException` ou effacer le statut d’interruption en le propageant.
- Attendre sans boucle de condition, appeler `wait()` sans posséder le moniteur, ou utiliser `notify()` sans analyser les attentes.
- Croire que `volatile` résout toutes les courses, ou démarrer une tâche non-daemon sans mécanisme d’arrêt.

## Questions d’entretien
1. **`start()` et `run()` ?** `start()` crée une exécution concurrente ; `run()` seul est synchrone.
2. **`volatile` rend-il un compteur sûr ?** Non, un incrément est une opération composée non atomique.
3. **Pourquoi `wait()` dans une boucle ?** Réveil spontané, notifications concurrentes et revalidation de la condition.
4. **Comment prévenir un deadlock ?** Imposer un ordre global d’acquisition, limiter les attentes et utiliser des timeouts si approprié.

## Exécution
```powershell
mvn -q -pl m11-multithreading -am package
java -cp m11-multithreading\target\classes;m00-common\target\classes com.roadmap.m11.Main
```
