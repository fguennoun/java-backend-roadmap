# Structures de données, algorithmes et conception système

**Niveau : Senior**

## Objectifs
Implémenter des structures classiques, analyser leur coût et relier les compromis algorithmiques à la conception de systèmes.

## Concepts et démonstrations

| Concept | Démo |
|---|---|
| C213–215 structures | `DataStructuresDemo` |
| C216 tris/recherche | `AlgorithmsDemo` et `AlgorithmsDemoTest` |
| C217 récursion/backtracking | `AlgorithmsDemo` |
| C218 BFS/DFS/DP | `AlgorithmsDemo` |
| C219 Big-O | `ComplexityDemo`, tableau ci-dessous |
| C220 équilibrage | `SystemDesignDemo.loadBalancing()` |
| C221 cache | `SystemDesignDemo.caching()` |
| C222 files | `SystemDesignDemo.messaging()` |
| C223 monolithe/microservices | cette page |
| C224 retry/circuit breaker | `SystemDesignDemo.resilience()` et tests |

## Théorie
- **C213–215** : tableaux contigus, listes chaînées, piles LIFO, files FIFO; table de hachage moyenne O(1), arbre de recherche dépend de sa hauteur, tas O(log n) pour insertion/retrait; graphe par listes d'adjacence et trie pour préfixes.
- **C216–218** : merge sort O(n log n), quicksort moyen O(n log n), recherche binaire O(log n) sur données triées. Backtracking explore puis annule un choix. BFS donne des plus courts chemins non pondérés; DP mémorise les sous-problèmes.
- **C219 complexité** :

| Coût | Exemple |
|---|---|
| O(1) | accès index tableau |
| O(log n) | recherche binaire |
| O(n) | parcours |
| O(n log n) | merge sort |
| O(n²) | double boucle |
| O(2ⁿ) | sous-ensembles |

- **C220** : round-robin répartit simplement; least-connections suit la charge; hash cohérent limite les remappages.
- **C221** : LRU évince le moins récent, TTL expire une entrée; cache-aside charge à la demande, write-through répercute chaque écriture.
- **C222** : producteur et consommateurs communiquent via broker; accusé après traitement permet au moins une livraison et donc nécessite déduplication.
- **C223 — compromis** :

| Critère | Monolithe | Microservices |
|---|---|---|
| Déploiement | Une unité, simple au départ | Services déployés séparément |
| Transactions | Locales et simples | Cohérence distribuée à concevoir |
| Mise à l'échelle | Application entière | Par service, si nécessaire |
| Coût opérationnel | Plus faible au début | Réseau, observabilité et orchestration requis |

Un monolithe modulaire peut préserver des frontières sans payer immédiatement le coût distribué.
- **C224** : retry exponentiel avec jitter réduit les vagues; circuit breaker protège une dépendance et passe CLOSED/OPEN/HALF_OPEN.

## Pièges courants
Éviter de comparer les performances par un seul chrono; préciser les hypothèses Big-O. Les retries sur une opération non idempotente peuvent dupliquer les effets. Un cache exige une stratégie d'invalidation et de cohérence.

## Questions d'entretien
1. **Pourquoi BFS ?** Plus court chemin en nombre d'arêtes pour un graphe non pondéré.
2. **Merge sort ou quicksort ?** Garantie O(n log n) stable contre rapidité pratique en place en moyenne.
3. **Pourquoi hash cohérent ?** Peu de clés migrent lors de l'ajout/retrait d'un nœud.
4. **Comment fiabiliser au moins une fois ?** Accusés explicites, idempotence et déduplication.

## Exécution
`mvn -q -pl m19-dsa-system-design -am package` puis `java -cp m19-dsa-system-design\target\classes;m00-common\target\classes com.roadmap.m19.Main`