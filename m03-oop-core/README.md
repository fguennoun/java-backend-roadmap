# M03 — Fondamentaux de la programmation objet

**Niveau : Junior**

## Objectifs
Modéliser des objets, contrôler leurs invariants et choisir entre héritage, abstraction, interfaces et composition.

## Concepts

| Concept | Classe/fichier de démo |
|---|---|
| C24 Classes/objets | `OopDemo.Animal`, `Dog` |
| C25 Constructeurs/chaînage | `OopDemo.Dog` |
| C26 `this`/`super` | `OopDemo.Dog` |
| C27 Membres/blocs statiques | `OopDemo.Counter` |
| C28 Modificateurs d'accès | `OopDemo.Animal` |
| C29 Encapsulation | `OopDemo.Animal` |
| C30 Héritage | `OopDemo.Dog`, `Cat` |
| C31 Surcharge/redéfinition | `OopDemo.Dog` |
| C32 Dispatch dynamique | `OopDemo.run` |
| C33 Classes abstraites | `OopDemo.Animal` |
| C34 Interfaces/méthodes par défaut | `OopDemo.Printable` |
| C35 Composition/héritage | `OopDemo.Car`, `Engine` |

## Théorie
Une classe définit état et comportement ; un objet est une instance. Les constructeurs valident et initialisent l'état ; `this()` enchaîne un constructeur et `super()` initialise la classe parente. Les membres statiques appartiennent à la classe. Les modificateurs d'accès définissent l'encapsulation et la frontière d'API. L'héritage spécialise un type et permet la substitution ; la surcharge est résolue à la compilation, tandis que la redéfinition est choisie dynamiquement selon l'objet réel. Une classe abstraite partage état et contrats partiels ; une interface exprime une capacité. La composition exprime souvent mieux une relation « possède-un » et facilite le remplacement des dépendances.

## Pièges courants
- Ne pas exposer les champs mutables : protéger les invariants.
- Une méthode surchargée n'est pas une méthode redéfinie ; `@Override` permet de détecter les erreurs.
- Éviter les hiérarchies profondes et utiliser composition quand il n'existe pas de vraie relation « est-un ».
- L'ordre d'initialisation statique peut surprendre ; éviter les effets de bord entre classes.

## Questions d'entretien
1. **Surcharge et redéfinition ?** Signatures différentes résolues à la compilation vs même signature dispatchée à l'exécution.
2. **Quand utiliser une classe abstraite ?** Pour partager état/comportement d'une famille étroitement liée.
3. **Peut-on instancier une interface ?** Non ; on l'implémente ou utilise une implémentation anonyme.
4. **Composition vs héritage ?** La composition délègue à des composants et couple généralement moins les types.

## Exécution
```powershell
mvn -q -pl m03-oop-core -am package
java -cp "m03-oop-core\target\classes;m00-common\target\classes" com.roadmap.m03.Main
```
Les sorties de démonstration passent par `DemoLog` et `java.util.logging`.
