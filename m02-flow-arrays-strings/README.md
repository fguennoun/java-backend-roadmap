# M02 — Contrôle de flux, tableaux et chaînes

**Niveau : Junior**

## Objectifs
Contrôler l'exécution, factoriser avec des méthodes et manipuler tableaux et texte efficacement.

## Concepts

| Concept | Classe/fichier de démo |
|---|---|
| C12 Conditions et `switch` | `FlowDemo.run` |
| C13 Boucles | `FlowDemo.run` |
| C14 `break`/`continue`/labels | `FlowDemo.labelledLoop` |
| C15 Méthodes/surcharge | `FlowDemo.describe` |
| C16 Varargs | `FlowDemo.sum` |
| C17 Passage par valeur | `FlowDemo.reassign`, `mutate` |
| C18 Tableaux 1D/2D/jagged | `ArraysStringsDemo.run` |
| C19 `Arrays` | `ArraysStringsDemo.run` |
| C20 Immutabilité/pool de String | `ArraysStringsDemo.run` |
| C21 `equals()` vs `==` | `ArraysStringsDemo.run` |
| C22 `StringBuilder`/`StringBuffer` | `ArraysStringsDemo.run` |
| C23 Text blocks/formatage | `ArraysStringsDemo.run` |

## Théorie
Les conditions et `switch` choisissent une branche ; les boucles répètent du travail selon une condition ou une collection. Une méthode nommée clarifie une responsabilité ; la surcharge différencie des signatures. Les varargs sont un tableau à l'appel. Java passe toujours les valeurs par copie : pour un objet, la copie de référence permet de muter l'objet mais pas de réassigner la variable de l'appelant. Les tableaux ont une taille fixe ; un tableau multidimensionnel est un tableau de tableaux, éventuellement irréguliers. `Arrays` fournit des utilitaires. `String` est immuable et les littéraux peuvent partager le pool. `StringBuilder` convient aux concaténations répétées ; `StringBuffer` synchronise ses opérations. Text blocks améliorent la lisibilité de chaînes multilignes.

## Pièges courants
- Éviter les labels sauf pour sortir clairement d'une boucle imbriquée.
- `Arrays.binarySearch` exige que le tableau soit trié.
- `==` compare l'identité, pas le contenu des chaînes.
- Une concaténation répétée avec `+` dans une boucle peut créer de nombreux objets.
- Les tableaux d'objets peuvent contenir `null` et les indices sont bornés.

## Questions d'entretien
1. **Java est-il pass-by-reference ?** Non, les arguments sont toujours passés par valeur.
2. **`break` contre `continue` ?** Le premier quitte la boucle, le second passe à l'itération suivante.
3. **Pourquoi `String` est immuable ?** Cela facilite partage, sécurité, cache du hash et sûreté concurrente.
4. **Quand préférer `StringBuilder` ?** Pour construire du texte par ajouts successifs dans un thread local.

## Exécution
```powershell
mvn -q -pl m02-flow-arrays-strings -am package
java -cp "m02-flow-arrays-strings\target\classes;m00-common\target\classes" com.roadmap.m02.Main
```
Les sorties de démonstration passent par `DemoLog` et `java.util.logging`.
