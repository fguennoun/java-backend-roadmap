# Collections

**Niveau :** intermédiaire (Medior), avec nuances Senior.

## Objectifs
Sélectionner une collection selon ses garanties, ses coûts et son modèle d'itération; comprendre le fonctionnement simplifié d'une table de hachage.

## Concepts et démos

| Concept | Classe/fichier de démo |
|---|---|
| C70–C73, C76–C81 | `CollectionsDemo.java` |
| C74–C75 | `SimpleHashMap.java` |

## Théorie
- **C70** `ArrayList` offre accès indexé constant amorti; `LinkedList` rend les insertions locales peu coûteuses si le nœud est déjà connu, mais l'accès par index est linéaire et son coût mémoire supérieur.
- **C71** `HashSet` privilégie l'appartenance, `LinkedHashSet` l'ordre d'insertion, `TreeSet` le tri.
- **C72** `Queue`/`Deque` modélisent files et piles; `PriorityQueue` sert la priorité minimale par défaut, pas l'ordre de parcours trié.
- **C73** `HashMap` est généraliste, `LinkedHashMap` maintient un ordre, `TreeMap` trie les clés.
- **C74–C75** Un hash dispersé choisit un seau; collisions sont gérées dans le seau. Une table redimensionne selon capacité × facteur de charge. La `HashMap` du JDK peut convertir les grands seaux en arbres sous conditions; le modèle pédagogique ci-dessous garde des listes.
- **C76** `Comparable` définit l'ordre naturel; `Comparator` permet des ordres externes/composables.
- **C77** `Iterator` parcourt; `ListIterator` ajoute parcours bidirectionnel et modifications prises en charge.
- **C78** Des itérateurs fail-fast tentent de signaler les mutations structurelles concurrentes; ce n'est pas une garantie de synchronisation. Copy-on-write parcourt un snapshot; les itérateurs de `ConcurrentHashMap` sont faiblement cohérents.
- **C79** `List.of`/`copyOf` créent des collections non modifiables; une vue `unmodifiableList` reflète les mutations de sa source.
- **C80** Java 21 introduit les interfaces séquencées et les opérations d'extrémité/inversion.
- **C81** Complexités usuelles (amorties sauf indication) :

| Structure | Accès/recherche | Ajout / retrait |
|---|---:|---:|
| `ArrayList` | index O(1), recherche O(n) | fin O(1) amorti, début O(n) |
| `LinkedList` | index O(n) | extrémité O(1), insertion locale O(1) |
| `HashSet` / `HashMap` | O(1) moyen, O(n) pire cas théorique | O(1) moyen |
| `TreeSet` / `TreeMap` | O(log n) | O(log n) |
| `PriorityQueue` | tête O(1) | insertion/retrait O(log n) |

## Pièges courants
Ne pas compter sur l'ordre de `HashMap`; une clé mutable peut devenir introuvable; `PriorityQueue` n'est pas entièrement triée; un itérateur fail-fast n'est pas un mécanisme de sécurité thread.

## Questions d'entretien
1. **Quand préférer `LinkedList` ?** Quand les opérations sur extrémités dominent; pas pour l'accès indexé.
2. **Pourquoi `equals` et `hashCode` sont-ils liés ?** Les clés égales doivent aboutir au même seau.
3. **Fail-fast signifie-t-il thread-safe ?** Non, c'est une détection best-effort des modifications structurelles.
4. **Vue non modifiable vs copie ?** La vue interdit la mutation par elle, mais reflète les changements de la source; la copie est indépendante.

## Exécution
À la racine : `mvn -q -pl m07-collections -am package` puis `java -cp m07-collections\target\classes;m00-common\target\classes com.roadmap.m07.Main`.
