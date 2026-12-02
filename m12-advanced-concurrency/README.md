# Concurrence avancée

**Niveau :** avancé — exemples ciblant Java 21

## Objectifs
Choisir des primitives de synchronisation adaptées, structurer les tâches asynchrones, tirer parti des collections concurrentes et distinguer threads virtuels et API en preview.

## Concepts et démonstrations

| Concept | Classe/fichier de démonstration |
|---|---|
| C129 Java Memory Model / happens-before | `com.roadmap.m12.Main.demonstrateLocksAndMemoryModel` |
| C130 `ReentrantLock`, `ReadWriteLock`, `StampedLock` | idem |
| C131 Atomiques et CAS | `Main.demonstrateAtomicsAndExecutors` |
| C132 `ExecutorService` et pools | idem |
| C133 `Future` et `CompletableFuture` | idem |
| C134 Fork/Join | `Main.SumTask` |
| C135 `ConcurrentHashMap` / `BlockingQueue` | `Main.demonstrateForkJoinAndConcurrentCollections` |
| C136 `CountDownLatch` / `CyclicBarrier` | `Main.demonstrateCoordination` |
| C137 `Semaphore` / `Phaser` | idem |
| C138 `ThreadLocal` et Scoped Values | `Main.demonstrateThreadLocalAndVirtualThreads` ; ScopedValue expliqué ci-dessous |
| C139 Threads virtuels | idem |
| C140 Concurrence structurée | équivalent `invokeAll` dans `Main.demonstrateThreadLocalAndVirtualThreads` |

## Théorie concise
- **C129-C130 :** le JMM définit les relations de visibilité et d’ordre. Un unlock précède le lock suivant sur le même verrou. `ReadWriteLock` favorise les lectures multiples ; `StampedLock` autorise une lecture optimiste qu’il faut valider et n’est pas réentrant.
- **C131-C133 :** atomiques utilisent CAS (compare-and-set) pour les mises à jour sans verrou ; `LongAdder` est adapté à de nombreuses mises à jour concurrentes mais pas à un instantané strict. Un pool borne/réutilise les workers. `Future` bloque au `get`; `CompletableFuture` compose des étapes, récupère les erreurs et sait borner les délais.
- **C134-C135 :** Fork/Join découpe le travail récursif en tâches ; il est conçu pour des tâches calculatoires divisibles. Les collections concurrentes combinent accès sûr et opérations atomiques utiles ; une `BlockingQueue` modélise naturellement une file de tâches.
- **C136-C137 :** latch = attente ponctuelle, barrier = rendez-vous réutilisable, semaphore = nombre de permis simultanés, phaser = phases et nombre de participants dynamiques.
- **C138-C140 :** `ThreadLocal` associe une valeur à un thread et demande un `remove()` dans les pools. Scoped Values, preview en Java 21 et finalisées en Java 25, proposent une donnée immuable à portée bornée ; elles ne sont pas utilisées ici. Les threads virtuels rendent les tâches bloquantes légères, mais le pinning (notamment moniteur `synchronized` bloquant dans les versions concernées) peut réduire leur scalabilité. Structured Concurrency est preview en Java 21/25 ; l’exemple montre un équivalent basique avec `invokeAll`, sans API preview.

## Pièges courants
- Lire de manière optimiste un `StampedLock` sans valider le stamp ; oublier le `unlock` dans `finally`.
- Utiliser `LongAdder` lorsque chaque lecture doit être exacte/linéarisable.
- Bloquer un thread appelant avec `Future.get()` sans délai, ou oublier d’annuler/terminer les tâches.
- Faire du CPU intensif avec une multitude de threads virtuels en espérant accélérer le calcul ; les threads virtuels améliorent surtout la concurrence d’E/S bloquantes.
- Fuite de `ThreadLocal` dans un pool, ou hypothèse que `invokeAll` offre à lui seul toutes les garanties d’une API de concurrence structurée.

## Questions d’entretien
1. **Qu’est-ce que happens-before ?** Une relation d’ordre qui garantit que les effets antérieurs deviennent visibles au lecteur postérieur.
2. **`LongAdder` ou `AtomicLong` ?** Débit sous contention pour l’Adder ; atomicité de lecture/mise à jour stricte pour l’Atomic.
3. **Latch et barrier ?** Le latch est généralement à usage unique ; la barrier peut être réutilisée par phases.
4. **Pourquoi des threads virtuels ?** Réduire le coût de nombreuses tâches bloquantes, sans rendre les calculs CPU plus rapides.

## Exécution
```powershell
mvn -q -pl m12-advanced-concurrency -am package
java -cp m12-advanced-concurrency\target\classes;m00-common\target\classes com.roadmap.m12.Main
```
