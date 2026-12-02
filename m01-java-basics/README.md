# M01 — Bases de Java

**Niveau : Junior**

## Objectifs
Comprendre comment le code Java est compilé et exécuté, reconnaître les types et écrire des expressions sûres.

## Concepts

| Concept | Classe/fichier de démo |
|---|---|
| C1 JDK/JRE/JVM | `BasicsDemo.runtimeAndEntryPoint` |
| C2 Compilation/bytecode | `BasicsDemo.runtimeAndEntryPoint` |
| C3 Structure de `main` | `Main` |
| C4 Types primitifs | `BasicsDemo.primitiveAndReferenceTypes` |
| C5 Types références | `BasicsDemo.primitiveAndReferenceTypes` |
| C6 Variables, portée, `final` | `BasicsDemo.variablesAndConversions` |
| C7 Conversion et promotion | `BasicsDemo.variablesAndConversions` |
| C8 `var` | `BasicsDemo.variablesAndConversions` |
| C9 Wrappers/autoboxing | `BasicsDemo.wrappersAndOperators` |
| C10 Opérateurs/priorité | `BasicsDemo.wrappersAndOperators` |
| C11 Packages/imports | `model.Greeting`, `BasicsDemo` |

## Théorie
Le JDK fournit compilateur et outils ; le runtime Java charge le bytecode dans la JVM qui l'exécute. Les primitifs stockent directement une valeur, tandis qu'une référence désigne un objet. La portée d'une variable suit son bloc ; `final` interdit la réassignation. La conversion élargissante est généralement implicite, la réduction peut perdre de l'information et requiert souvent un cast. `var` infère le type statique d'une variable locale. Les wrappers représentent les primitifs comme objets, avec autoboxing/unboxing. Packages et imports structurent et nomment les types.

## Pièges courants
- Utiliser `==` sur des wrappers : le cache peut rendre le résultat trompeur ; comparer les valeurs avec `equals` ou déballer prudemment.
- Un cast réducteur peut tronquer ou déborder ; valider les bornes.
- `var` n'est pas du typage dynamique et ne s'emploie pas pour les champs ni les paramètres.
- La priorité des opérateurs peut rendre une expression ambiguë : ajouter des parenthèses.

## Questions d'entretien
1. **JDK vs JVM ?** Le JDK contient les outils de développement ; la JVM exécute le bytecode.
2. **Que produit `javac` ?** Des fichiers bytecode `.class`.
3. **`var` rend-il une variable dynamique ?** Non, le type est inféré à la compilation et reste fixe.
4. **Pourquoi `==` est-il risqué pour `Integer` ?** Il compare les références, et le cache masque parfois cette différence.

## Exécution
À la racine :
```powershell
mvn -q -pl m01-java-basics -am package
java -cp "m01-java-basics\target\classes;m00-common\target\classes" com.roadmap.m01.Main
```
Les sorties de démonstration passent par `DemoLog` et `java.util.logging`.
