# Lambdas et Streams

**Niveau :** intermédiaire (Medior), avec nuances Senior.

## Objectifs
Exprimer les transformations de données de façon déclarative, comprendre l'évaluation paresseuse et choisir correctement les opérations fonctionnelles et parallèles.

## Concepts et démos

| Concept | Classe/fichier de démo |
|---|---|
| C82–C93 | `LambdaStreamDemo.java` |

## Théorie
- **C82–C83** Une lambda implémente une interface fonctionnelle (un seul contrat abstrait). `@FunctionalInterface` en vérifie la forme à la compilation.
- **C84–C85** `Function`, `Predicate`, `Consumer`, `Supplier`, `UnaryOperator` et `BinaryOperator` représentent respectivement transformation, test, effet, production, transformation même-type et combinaison même-type. Elles se composent via `andThen`, `compose`, `and`, `or`, `negate`.
- **C86** Références de méthode : statique (`Type::static`), instance liée (`object::method`), instance non liée (`Type::instanceMethod`) et constructeur (`Type::new`).
- **C87** Une variable locale capturée doit être effectivement finale; cela ne rend pas automatiquement l'objet capturé immuable ou thread-safe.
- **C88–C90** Les opérations intermédiaires sont paresseuses; une opération terminale déclenche l'exécution. `map`, `filter`, `flatMap`, `reduce` transforment/agrègent. Les collecteurs groupent, partitionnent, joignent, comptent ou construisent des cartes.
- **C91** Les streams primitifs évitent le boxing et offrent statistiques agrégées.
- **C92** Le parallélisme n'est pas gratuit : évitez les effets partagés, mesurez avant adoption, et ne supposez pas l'ordre des effets; `forEachOrdered` est plus strict.
- **C93** `Optional` rend explicite l'absence de valeur de retour. Évitez `get()` sans vérification et n'utilisez pas `Optional` comme champ/paramètre systématique.

## Pièges courants
Les streams sont consommables une seule fois; `peek` sert au diagnostic, pas à une logique métier; les mutations externes dans un pipeline cassent la composition; `orElse` évalue son argument même si une valeur est présente (préférer `orElseGet` pour un calcul coûteux).

## Questions d'entretien
1. **Pourquoi les streams sont-ils paresseux ?** Pour composer les étapes et éviter le travail avant une opération terminale.
2. **Différence entre `map` et `flatMap` ?** `map` produit une valeur par élément; `flatMap` aplatit des résultats imbriqués.
3. **Une lambda peut-elle capturer une variable mutable ?** Pas une variable locale réassignée; un objet effectivement final peut néanmoins être mutable.
4. **Quand un stream parallèle est-il adapté ?** Travail suffisamment coûteux, indépendant et mesuré, sans contention ni exigence d'effets ordonnés.

## Exécution
À la racine : `mvn -q -pl m08-lambdas-streams -am package` puis `java -cp m08-lambdas-streams\target\classes;m00-common\target\classes com.roadmap.m08.Main`.
