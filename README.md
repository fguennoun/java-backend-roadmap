# Java Backend Roadmap — Projet de référence multi-modules

Projet Maven multi-modules servant de **référence pratique et théorique** pour les développeurs **Junior**, **Medior** et **Senior**. Il illustre les **224 concepts** de la « Java Backend Roadmap » (20 images, dossier `screenshots/`) : un module par thème (19 au total), chacun avec son code source commenté (en anglais) et son `README.md` (en français).

> Convention : code, identifiants, Javadoc et commentaires en **anglais** ; tous les `README.md` en **français**. Aucun framework (« No frameworks ») : JDK 21 uniquement, JUnit 5 pour les tests et H2 (base en mémoire) pour le module JDBC.

## Sommaire

1. [Prérequis et utilisation](#1-prérequis-et-utilisation)
2. [Carte des modules](#2-carte-des-modules)
3. [Parcours d'apprentissage](#3-parcours-dapprentissage)
4. [Théorie par thème](#4-théorie-par-thème)
5. [Conventions et bonnes pratiques du dépôt](#5-conventions-du-dépôt)

---

## 1. Prérequis et utilisation

- JDK **21** (Temurin recommandé) et Maven **3.9+**.
- Compiler et tester tout le projet : `mvn clean verify`
- Compiler un seul module (avec ses dépendances) : `mvn -q -pl m07-collections -am package`
- Lancer la démo d'un module : `java -cp m07-collections\target\classes;m00-common\target\classes com.roadmap.m07.Main` (le paquet est `com.roadmap.mNN`).
- Les démos n'utilisent plus `System.out.println` : elles journalisent via `java.util.logging` grâce au petit module `m00-common` (`DemoLog`).
- Le module `m15-jdbc-sql` nécessite le jar H2 dans le classpath (voir son README).
- Les fonctionnalités de Java 25 (valeurs délimitées finales, etc.) et les API en préversion sont **expliquées** mais non exécutées (JDK 21).

## 2. Carte des modules

| Module | Thème | Concepts | Niveau |
|---|---|---|---|
| [m00-common](m00-common) | Utilitaire de logging partagé (`DemoLog`) | — | Tous |
| [m01-java-basics](m01-java-basics) | Bases de Java | C1–C11 | Junior |
| [m02-flow-arrays-strings](m02-flow-arrays-strings) | Flux, tableaux, chaînes | C12–C23 | Junior |
| [m03-oop-core](m03-oop-core) | POO fondamentale | C24–C35 | Junior |
| [m04-object-features](m04-object-features) | Fonctionnalités des objets | C36–C46 | Medior |
| [m05-exception-handling](m05-exception-handling) | Gestion des exceptions | C47–C58 | Medior |
| [m06-generics](m06-generics) | Génériques | C59–C69 | Medior |
| [m07-collections](m07-collections) | Collections | C70–C81 | Medior |
| [m08-lambdas-streams](m08-lambdas-streams) | Lambdas et Streams | C82–C93 | Medior |
| [m09-io-datetime](m09-io-datetime) | E/S et dates | C94–C104 | Medior |
| [m10-reflection-modules](m10-reflection-modules) | Réflexion et modules | C105–C116 | Senior |
| [m11-multithreading](m11-multithreading) | Multithreading | C117–C128 | Medior |
| [m12-advanced-concurrency](m12-advanced-concurrency) | Concurrence avancée | C129–C140 | Senior |
| [m13-jvm-internals](m13-jvm-internals) | Internes de la JVM | C141–C152 | Senior |
| [m14-modern-java](m14-modern-java) | Java moderne (8 → 25) | C153–C164 | Senior |
| [m15-jdbc-sql](m15-jdbc-sql) | JDBC et SQL | C165–C176 | Medior |
| [m16-networking-apis](m16-networking-apis) | Réseau et API | C177–C188 | Medior |
| [m17-design-patterns](m17-design-patterns) | Design patterns et architecture | C189–C200 | Senior |
| [m18-security-delivery](m18-security-delivery) | Sécurité, tests, livraison | C201–C212 | Senior |
| [m19-dsa-system-design](m19-dsa-system-design) | Algorithmes et conception de systèmes | C213–C224 | Senior |

## 3. Parcours d'apprentissage

- **Junior** : m01 → m02 → m03 → m04 → m05 → m07 → m08 → m09 (puis les bases de m11 et m15).
- **Medior** : m04 → m06 → m07 (internes) → m08 → m11 → m15 → m16 → m17 (SOLID, patterns courants) → m18 (tests).
- **Senior** : m10 → m12 → m13 → m14 → m15 (isolation, verrouillage) → m17 (architecture) → m18 (sécurité, CI/CD) → m19 (conception de systèmes, résilience).

---

## 4. Théorie par thème

### 4.1 Bases de Java (C1–C11) — module m01
- **C1 JDK / JRE / JVM** : le JDK contient les outils (javac, jar, jlink…) et le JRE ; la JVM exécute le bytecode et est indépendante de la plateforme (« write once, run anywhere »).
- **C2 Compilation et bytecode** : `javac` produit des `.class` (bytecode) ; la JVM interprète puis compile à chaud (JIT). `javap -c` permet de l'inspecter.
- **C3 Méthode `main`** : point d'entrée `public static void main(String[] args)`.
- **C4 Types primitifs** : `byte, short, int, long, float, double, char, boolean` — valeurs stockées directement, valeur par défaut `0`/`false`.
- **C5 Types références** : objets, tableaux, interfaces ; la variable contient une référence ; `null` possible.
- **C6 Variables, portée, `final`** : locale, d'instance, statique ; `final` interdit la réaffectation (pas l'immutabilité de l'objet pointé).
- **C7 Conversions et promotion** : élargissement implicite, rétrécissement explicite (cast) avec perte possible ; les opérandes `byte/short/char` sont promus en `int`.
- **C8 `var`** : inférence de type locale (Java 10), le typage reste statique.
- **C9 Wrappers et autoboxing** : `Integer`, `Long`… ; piège du cache `Integer` (-128..127) et du `NullPointerException` à l'unboxing.
- **C10 Opérateurs et priorité** : arithmétiques, logiques court-circuit (`&&`, `||`), bit à bit, ternaire ; division entière et débordement silencieux.
- **C11 Paquets et imports** : organisation des noms, évite les collisions ; `import static`.

### 4.2 Flux de contrôle, tableaux et chaînes (C12–C23) — module m02
- **C12 if/else/switch** : le `switch` moderne (expressions, `->`) évite le « fall-through ».
- **C13 Boucles** : `for`, for-each (via `Iterable`), `while`, `do-while`.
- **C14 break/continue/étiquettes** : sortie de boucles imbriquées avec labels.
- **C15 Méthodes et surcharge** : même nom, signatures différentes ; résolution à la compilation.
- **C16 Varargs** : `T... args` = tableau, dernier paramètre.
- **C17 Passage par valeur** : Java copie toujours la valeur ; pour un objet, la valeur est la référence.
- **C18 Tableaux 1D/2D/irréguliers** : taille fixe, indexés à partir de 0 ; `int[][]` peut avoir des lignes de tailles différentes.
- **C19 `Arrays`** : `sort`, `binarySearch`, `fill`, `copyOf`, `equals`, `deepToString`, `asList`.
- **C20 Immutabilité et pool de chaînes** : `String` immuable ; littéraux internés ; `intern()`.
- **C21 `equals()` vs `==`** : `==` compare les références, `equals` le contenu.
- **C22 `StringBuilder` / `StringBuffer`** : concaténation mutable ; `StringBuffer` synchronisé (rarement utile).
- **C23 Blocs de texte et formatage** : `"""`, `formatted()`, `String.format`.

### 4.3 POO fondamentale (C24–C35) — module m03
- **C24 Classes et objets** : modèle et instances.
- **C25 Constructeurs et chaînage** : `this(...)` et `super(...)` ; constructeur par défaut.
- **C26 `this` / `super`** : référence à l'instance courante / au parent.
- **C27 Membres et blocs statiques** : appartiennent à la classe ; ordre d'initialisation (statique → instance → constructeur).
- **C28 Modificateurs d'accès** : `private`, package-private, `protected`, `public`.
- **C29 Encapsulation** : cacher l'état, exposer un comportement ; invariants protégés.
- **C30 Héritage** : relation « est-un », réutilisation, couplage fort.
- **C31 Surcharge vs redéfinition** : compile-time vs runtime ; `@Override`.
- **C32 Liaison dynamique** : la méthode appelée dépend du type réel de l'objet.
- **C33 Classes abstraites** : état partagé + comportement partiel.
- **C34 Interfaces et méthodes `default`** : contrat ; évolution d'API sans casser les implémentations.
- **C35 Composition vs héritage** : préférer la composition (« a-un ») pour la flexibilité.

### 4.4 Fonctionnalités des objets (C36–C46) — module m04
- **C36 Contrat equals/hashCode** : réflexif, symétrique, transitif, cohérent ; objets égaux ⇒ même `hashCode`.
- **C37 `toString` / `getClass`** : représentation lisible ; `getClass()` vs `instanceof` dans `equals`.
- **C38 Copie superficielle vs profonde** : `clone()` copie les références ; copie profonde = copie récursive.
- **C39 Classe immuable** : `final`, champs `final` privés, pas de setters, copies défensives.
- **C40 Classes imbriquées statiques et internes** : l'interne capture l'instance englobante (risque de fuite).
- **C41 Classes locales et anonymes** : définies dans une méthode ; remplacées souvent par des lambdas.
- **C42 Enums** : constantes avec champs, méthodes, comportement par constante ; `EnumMap`/`EnumSet`.
- **C43 Records** : porteurs de données immuables ; constructeur compact, `equals/hashCode/toString` générés.
- **C44 Classes/interfaces scellées** : `sealed … permits` ; hiérarchies fermées, exhaustivité.
- **C45 Pattern matching `instanceof`** : `if (o instanceof String s)`.
- **C46 Pattern matching `switch`** : motifs, gardes `when`, exhaustivité vérifiée.

### 4.5 Gestion des exceptions (C47–C58) — module m05
- **C47 Throwable/Error/Exception** : `Error` (JVM, irrécupérable) vs `Exception`.
- **C48 Vérifiées vs non vérifiées** : obligation de traitement ; `RuntimeException` pour les erreurs de programmation.
- **C49 try/catch/finally** : `finally` s'exécute presque toujours ; ne pas y faire de `return`.
- **C50 throw / throws** : lever vs déclarer.
- **C51 Multi-catch** : `catch (A | B e)`.
- **C52 try-with-resources** : fermeture automatique (`AutoCloseable`) dans l'ordre inverse.
- **C53 Exceptions personnalisées** : sémantique métier, hiérarchie claire.
- **C54 Chaînage** : conserver la cause (`new X(msg, cause)`).
- **C55 Exceptions supprimées** : `addSuppressed` / `getSuppressed` (try-with-resources).
- **C56 Exceptions et redéfinition** : une redéfinition ne peut pas élargir les exceptions vérifiées.
- **C57 Traces de pile** : lire de haut en bas, la cause racine à la fin (`Caused by`).
- **C58 Bonnes pratiques / anti-patterns** : ne pas avaler, ne pas logger-et-relancer, ne pas utiliser les exceptions pour le flux de contrôle.

### 4.6 Génériques (C59–C69) — module m06
- **C59–C61 Classes, méthodes, interfaces génériques** : sécurité de type à la compilation.
- **C62 Bornes** : `<T extends Comparable<T>>`.
- **C63 Joker non borné** : `List<?>` lecture seule.
- **C64 `? extends T`** : producteur (lecture).
- **C65 `? super T`** : consommateur (écriture).
- **C66 PECS** : *Producer Extends, Consumer Super*.
- **C67 Effacement de type** : les types génériques n'existent pas à l'exécution.
- **C68 Types bruts** : à éviter ; avertissements `unchecked`.
- **C69 Restrictions** : pas de primitifs, pas de `new T()`, pas de tableau générique, pas de `static T`.

### 4.7 Collections (C70–C81) — module m07
- **C70 ArrayList vs LinkedList** : accès O(1) vs O(n) ; en pratique `ArrayList` presque toujours.
- **C71 Sets** : `HashSet` (non ordonné), `LinkedHashSet` (insertion), `TreeSet` (trié).
- **C72 Queue/Deque/PriorityQueue** : FIFO, double extrémité, tas binaire.
- **C73 Maps** : `HashMap`, `LinkedHashMap`, `TreeMap`.
- **C74 Internes de HashMap** : tableau de buckets, hash étalé, listes → arbres rouge-noir (≥ 8 éléments).
- **C75 Facteur de charge et redimensionnement** : 0,75 par défaut ; double la capacité et re-répartit.
- **C76 Comparable vs Comparator** : ordre naturel vs ordres externes composables.
- **C77 Iterator/ListIterator** : parcours, suppression sûre.
- **C78 Fail-fast vs faiblement cohérent** : `ConcurrentModificationException` vs collections concurrentes.
- **C79 Collections immuables** : `List.of`, `copyOf`, vues non modifiables ≠ copies.
- **C80 Collections séquencées (Java 21)** : `getFirst`, `getLast`, `reversed()`.
- **C81 Complexité** : voir tableau dans le README du module.

### 4.8 Lambdas et Streams (C82–C93) — module m08
- **C82 Lambdas** : implémentation concise d'une interface fonctionnelle.
- **C83 Interfaces fonctionnelles** : une seule méthode abstraite, `@FunctionalInterface`.
- **C84 Function/Predicate/Consumer** : composition (`andThen`, `and`, `negate`).
- **C85 Supplier et opérateurs** : `UnaryOperator`, `BinaryOperator`.
- **C86 Références de méthode** : statique, liée, non liée, constructeur.
- **C87 Effectivement final** : une lambda ne peut capturer que des variables non modifiées.
- **C88 Intermédiaires vs terminales** : évaluation paresseuse ; pas d'exécution sans opération terminale.
- **C89 map/filter/flatMap/reduce** : transformations déclaratives.
- **C90 Collectors/groupingBy** : agrégation, collecteurs en aval.
- **C91 Flux primitifs** : `IntStream`… évitent le boxing.
- **C92 Flux parallèles** : utile pour tâches CPU volumineuses et sans état partagé.
- **C93 Optional** : type de retour, pas pour champs/paramètres ; éviter `get()` brut.

### 4.9 E/S et date-heure (C94–C104) — module m09
- **C94 Flux d'octets vs de caractères** : `InputStream`/`Reader`.
- **C95 Lecture/écriture avec tampon** : `BufferedReader/Writer`.
- **C96 `Path` et `Files` (NIO.2)** : API moderne.
- **C97 Canaux, tampons, sélecteurs** : E/S non bloquantes.
- **C98 Sérialisation** : `Serializable`.
- **C99 `serialVersionUID`, `transient`** : compatibilité ; risques de sécurité de la désérialisation.
- **C100 Charsets/UTF-8** : toujours préciser l'encodage.
- **C101 Expressions régulières** : `Pattern`, `Matcher`, groupes nommés.
- **C102 `LocalDate`/`LocalDateTime`** : sans fuseau.
- **C103 `Instant`/`ZonedDateTime`** : instant UTC et fuseau (DST).
- **C104 `Duration`, `Period`, formateurs** : `DateTimeFormatter` thread-safe.

### 4.10 Réflexion et modules (C105–C116) — module m10
- **C105 Annotations intégrées** : `@Override`, `@Deprecated`, `@SuppressWarnings`, `@FunctionalInterface`.
- **C106 Annotations personnalisées** : métadonnées déclaratives.
- **C107 Rétention et cible** : `SOURCE`/`CLASS`/`RUNTIME` ; `@Target`.
- **C108 Traitement d'annotations** : à la compilation (`javax.annotation.processing`) ou à l'exécution.
- **C109 API de réflexion** : `Class`, `Method`, `Field`, `Constructor`.
- **C110 Invocation dynamique** : `Method.invoke`.
- **C111 Proxies dynamiques** : `Proxy.newProxyInstance` (base d'AOP).
- **C112 Method handles** : plus rapides et typés que la réflexion.
- **C113 `module-info.java`** : encapsulation forte.
- **C114 requires/exports/opens** : dépendances, API publiques, accès réflexif.
- **C115 `ServiceLoader`** : découverte de services (SPI).
- **C116 `jlink`** : runtimes personnalisés minimaux (`jdeps` pour les modules requis).

### 4.11 Multithreading (C117–C128) — module m11
- **C117 Processus vs thread** : mémoire isolée vs partagée.
- **C118 Thread/Runnable/Callable** : `Callable` retourne un résultat et peut lever.
- **C119 Cycle de vie** : NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING, TERMINATED.
- **C120 `start()` vs `run()`** : `run()` s'exécute dans le thread courant.
- **C121 sleep/join/interrupt** : l'interruption est coopérative.
- **C122 Threads démon** : n'empêchent pas l'arrêt de la JVM.
- **C123 `synchronized`** : exclusion mutuelle + visibilité.
- **C124 wait/notify** : toujours dans une boucle `while`.
- **C125 `volatile`** : visibilité et ordre, pas d'atomicité.
- **C126 Conditions de course** : `count++` n'est pas atomique.
- **C127 Deadlock/livelock/famine** : ordre global des verrous, `tryLock`.
- **C128 Producteur-consommateur** : tampon borné.

### 4.12 Concurrence avancée (C129–C140) — module m12
- **C129 Modèle mémoire (JMM) et happens-before** : garanties de visibilité entre threads.
- **C130 Verrous** : `ReentrantLock`, `ReadWriteLock`, `StampedLock`.
- **C131 Atomiques et CAS** : compare-and-set, sans verrou ; `LongAdder`.
- **C132 `ExecutorService`** : pools de threads ; toujours `shutdown()`.
- **C133 `Future`/`CompletableFuture`** : composition asynchrone.
- **C134 Fork/Join** : diviser pour régner, vol de tâches.
- **C135 `ConcurrentHashMap`/`BlockingQueue`** : structures concurrentes.
- **C136 `CountDownLatch`/`CyclicBarrier`** : synchronisation d'étapes.
- **C137 `Semaphore`/`Phaser`** : limitation de ressources, phases dynamiques.
- **C138 `ThreadLocal` et valeurs délimitées** : `ScopedValue` (préversion en 21, finale en 25) préférable avec les threads virtuels.
- **C139 Threads virtuels (Java 21)** : légers, idéal E/S bloquantes ; éviter le *pinning*.
- **C140 Concurrence structurée (préversion)** : durée de vie des sous-tâches liée à un scope.

### 4.13 Internes de la JVM (C141–C152) — module m13
- **C141 Chargement de classes** : chargement, liaison (vérification, préparation, résolution), initialisation.
- **C142 Délégation au parent** : Bootstrap → Platform → Application.
- **C143 Tas** : jeune (Eden, Survivors) / ancien.
- **C144 Pile, registre PC, pile native** : un frame par appel ; `StackOverflowError`.
- **C145 Metaspace** : métadonnées de classes, mémoire native.
- **C146 JIT et code cache** : C1/C2, compilation par paliers.
- **C147 Bases du GC** : accessibilité depuis les racines GC.
- **C148 Serial/Parallel/G1** : débit vs latence ; G1 par défaut.
- **C149 ZGC et Shenandoah** : pauses très courtes.
- **C150 Références forte/soft/weak/phantom** : caches et nettoyage.
- **C151 Fuites mémoire et OOM** : collections statiques, listeners, `ThreadLocal`.
- **C152 Outils** : `jcmd`, `jstack`, `jmap`, Java Flight Recorder.

### 4.14 Java moderne (C153–C164) — module m14
Java 8 (lambdas, streams, `java.time`, `Optional`) · 9 (modules) · 10 (`var`) · 11 (HTTP Client) · 14 (expressions `switch`) · 15 (blocs de texte) · 16 (records) · 17 (classes scellées) · 21 (threads virtuels, motifs de record) · 25 (valeurs délimitées). Voir le tableau par version dans le README du module.

### 4.15 JDBC et SQL (C165–C176) — module m15
- **C165 `Connection`/`DataSource`** : préférer `DataSource`.
- **C166 `PreparedStatement`/`ResultSet`** : paramètres liés (anti-injection SQL).
- **C167 Pool de connexions** : réutiliser des connexions coûteuses (ex. HikariCP).
- **C168 Traitement par lots** : `addBatch`/`executeBatch`.
- **C169 Jointures et sous-requêtes** : INNER, LEFT, corrélées.
- **C170 GROUP BY et fonctions de fenêtre** : `ROW_NUMBER`, `RANK`, `SUM() OVER`.
- **C171 Normalisation et contraintes** : 1NF-3NF, PK, FK, UNIQUE, CHECK.
- **C172 Index et plans d'exécution** : `EXPLAIN`.
- **C173 ACID et transactions** : atomicité, cohérence, isolation, durabilité.
- **C174 Niveaux d'isolation** : lecture sale, non répétable, fantôme.
- **C175 Verrouillage optimiste vs pessimiste** : colonne de version vs `SELECT … FOR UPDATE`.
- **C176 Réplication et sharding** : disponibilité en lecture vs partitionnement horizontal.

### 4.16 Réseau et API (C177–C188) — module m16
- **C177 TCP/UDP/DNS** : fiable orienté connexion, datagrammes, résolution de noms.
- **C178 `Socket`/`ServerSocket`** : serveur bloquant.
- **C179 E/S bloquantes vs non bloquantes** : `Selector`.
- **C180 Méthodes et codes HTTP** : GET, POST, PUT, PATCH, DELETE ; 2xx/3xx/4xx/5xx.
- **C181 En-têtes, cookies, sessions** : état sur protocole sans état.
- **C182 HTTPS et TLS** : chiffrement, certificats.
- **C183 `HttpClient` du JDK** : synchrone/asynchrone.
- **C184 Conception d'API REST** : ressources, verbes, codes appropriés.
- **C185 Idempotence et versionnement** : `Idempotency-Key`, `/v1`.
- **C186 Pagination et limitation de débit** : `page/size`, jeton (429).
- **C187 Sérialisation JSON** : échappement, mappage objets.
- **C188 WebSocket et gRPC** : bidirectionnel temps réel ; RPC binaire HTTP/2.

### 4.17 Design patterns (C189–C200) — module m17
- **C189 SOLID** : SRP, OCP, LSP, ISP, DIP.
- **C190 DRY/KISS/YAGNI**.
- **C191 Injection de dépendances** : fournir les dépendances de l'extérieur.
- **C192 Singleton** : `enum` ou holder ; éviter l'état global.
- **C193 Factory / Abstract Factory**.
- **C194 Builder / Prototype**.
- **C195 Adapter / Facade**.
- **C196 Decorator / Proxy**.
- **C197 Strategy**.
- **C198 Observer**.
- **C199 Command / Template Method**.
- **C200 Architectures en couches et clean** : dépendances vers le domaine.

### 4.18 Sécurité et livraison (C201–C212) — module m18
- **C201 Validation d'entrées et OWASP Top 10** : liste blanche, requêtes paramétrées, échappement.
- **C202 Authentification vs autorisation** : qui es-tu ? / que peux-tu faire ?
- **C203 Hachage et chiffrement** : PBKDF2/bcrypt/Argon2 avec sel ; AES-GCM.
- **C204 Logs, métriques, traces** : observabilité, identifiant de corrélation.
- **C205 Tests unitaires et d'intégration** : pyramide de tests.
- **C206 Mocks/stubs/TDD** : rouge → vert → refactor.
- **C207 Maven ou Gradle** : cycle de vie, portées, profils.
- **C208 Git et revue de code** : branches, PR, revues.
- **C209 Ligne de commande Linux**.
- **C210 Bases de Docker** : image, conteneur, multi-stage.
- **C211 CI/CD** : build, test, déploiement automatisés.
- **C212 Cloud** : IaaS/PaaS/SaaS, 12-factor.

### 4.19 Structures de données, algorithmes et conception de systèmes (C213–C224) — module m19
- **C213 Tableaux, listes, piles, files**.
- **C214 Tables de hachage, arbres, tas**.
- **C215 Graphes et tries**.
- **C216 Tris et recherche binaire** : O(n log n), `mid = low + (high-low)/2`.
- **C217 Récursivité et backtracking**.
- **C218 BFS/DFS et programmation dynamique**.
- **C219 Notation Big-O**.
- **C220 Répartition de charge et mise à l'échelle** : round-robin, hachage cohérent.
- **C221 Stratégies de cache** : LRU, TTL, cache-aside, write-through.
- **C222 Files de messages** : découplage, au-moins-une-fois.
- **C223 Monolithe vs microservices** : compromis.
- **C224 Retries et circuit breakers** : backoff exponentiel + jitter ; états CLOSED/OPEN/HALF_OPEN.

---

## 5. Conventions du dépôt

- Un module = un thème ; paquet racine `com.roadmap.mNN`, classe de démonstration `Main`.
- Chaque démo référence son numéro de concept (`C<n>`) dans la Javadoc.
- Chaque README de module : objectifs, table concept → classe, théorie, pièges, questions d'entretien, commande d'exécution.
- Source de la feuille de route : images « Java Backend Roadmap » (@Mr.Kollapuri), dossier `screenshots/`.
