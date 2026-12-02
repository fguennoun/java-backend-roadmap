# Génériques

**Niveau :** intermédiaire (Medior), avec nuances Senior.

## Objectifs
Écrire des abstractions typées, comprendre la variance et éviter les pièges de l'effacement des types.

## Concepts et démos

| Concept | Classe/fichier de démo |
|---|---|
| C59–C69 | `GenericDemo.java` |

## Théorie
- **C59–C61** Une classe, une méthode ou une interface générique paramètre son type à la compilation et permet la réutilisation sans perdre la vérification statique.
- **C62** Une borne (`T extends Number`) restreint les valeurs et garantit les opérations offertes par le type borné.
- **C63–C66** `?` accepte un type inconnu; `? extends T` est surtout producteur, `? super T` consommateur. PECS : *Producer Extends, Consumer Super*.
- **C67** L'effacement remplace les paramètres génériques par leurs bornes ou `Object`; les arguments de type ne créent pas des classes distinctes à l'exécution.
- **C68** Les types bruts désactivent la vérification générique et peuvent introduire une `ClassCastException` tardive.
- **C69** Les types génériques sont des types référence : pas de primitifs, de `new T()`, de champ statique de type T, ni de tableau générique direct. Utiliser les wrappers, une fabrique, une méthode générique statique et des collections.

## Pièges courants
Ne pas confondre invariance et sous-typage (`List<Integer>` n'est pas `List<Number>`); préférer les wildcards aux types bruts; ne pas supposer que le type générique est introspectable à l'exécution.

## Questions d'entretien
1. **Pourquoi `List<Integer>` n'est-elle pas un `List<Number>` ?** La mutation via `Number` pourrait y insérer un `Double`.
2. **Que signifie PECS ?** Extends pour lire/produire, super pour ajouter/consommer.
3. **Qu'est-ce que l'effacement ?** La suppression des paramètres génériques à la compilation avec adaptations nécessaires.
4. **Comment créer un T ?** Passer une fabrique ou un `Class<T>`; `new T()` n'est pas permis.

## Exécution
À la racine : `mvn -q -pl m06-generics -am package` puis `java -cp "m06-generics\target\classes;m00-common\target\classes" com.roadmap.m06.Main`. Les sorties de démonstration passent par `DemoLog` et `java.util.logging`.
