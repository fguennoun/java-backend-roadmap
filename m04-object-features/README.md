# M04 — Fonctionnalités avancées des objets

**Niveau : Medior**

## Objectifs
Concevoir des objets à valeur cohérente, protéger la mutabilité et exprimer les domaines avec les fonctionnalités modernes de Java 21.

## Concepts

| Concept | Classe/fichier de démo |
|---|---|
| C36 Contrat `equals`/`hashCode` | `ObjectFeaturesDemo.Book` |
| C37 `toString`/`getClass` | `ObjectFeaturesDemo.Book`, `equalityAndRepresentation` |
| C38 Copie superficielle/profonde | `MutableProfile` |
| C39 Conception immuable | `ImmutableSettings` |
| C40 Classes imbriquées statique/interne | `Nested`, `Outer.Inner` |
| C41 Classes locale/anonyme | `nestedAndLocalTypes` |
| C42 Enum avec état/comportement | `Priority` |
| C43 Records | `Point` |
| C44 Types scellés | `Shape` |
| C45 Pattern matching `instanceof` | `modernTypesAndPatterns` |
| C46 Pattern matching `switch` | `area` |

## Théorie
`equals` et `hashCode` doivent respecter un contrat : des objets égaux ont le même hash. `toString` sert au diagnostic, tandis que `getClass` donne le type d'exécution exact. Une copie superficielle réutilise les références internes ; une copie profonde réplique aussi l'état mutable référencé. Une classe immuable utilise typiquement `final`, des champs privés finaux et des copies défensives. Une classe imbriquée statique n'a pas d'instance englobante ; une classe interne en capture une. Les classes locales et anonymes conviennent à des comportements locaux. Les enums peuvent porter données et méthodes. Un record synthétise l'état et les méthodes d'une valeur. Les types scellés ferment les implémentations possibles ; le pattern matching rend leur traitement plus concis. Java 21 prend en charge les switch patterns sans preview.

## Pièges courants
- Modifier un champ participant à `hashCode` après insertion dans un `HashSet`/`HashMap` rend l'objet difficile à retrouver.
- `List.copyOf` protège la structure, pas les objets mutables contenus dans la liste.
- Une classe interne non statique conserve une référence vers son objet extérieur.
- Un record ne rend pas automatiquement immuables ses composants référencés.
- Garder les branches d'un switch exhaustif synchronisées avec les types scellés.

## Questions d'entretien
1. **Quel lien entre `equals` et `hashCode` ?** `equals` vrai implique des hash codes égaux ; l'inverse n'est pas garanti.
2. **Différence entre copie superficielle et profonde ?** La copie profonde duplique également les objets mutables imbriqués.
3. **Pourquoi un type scellé ?** Pour limiter explicitement les sous-types et permettre un traitement exhaustif.
4. **Un record est-il toujours immuable ?** Ses références de composants sont finales, mais leurs objets peuvent rester mutables.

## Exécution
```powershell
mvn -q -pl m04-object-features -am package
java -cp "m04-object-features\target\classes;m00-common\target\classes" com.roadmap.m04.Main
```
Les sorties de démonstration passent par `DemoLog` et `java.util.logging`.
