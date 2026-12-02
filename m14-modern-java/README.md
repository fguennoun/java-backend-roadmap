# Java moderne : de Java 8 à 25

**Niveau :** Senior

## Objectifs
Situer les évolutions du langage et de la bibliothèque, et reconnaître les fonctionnalités disponibles sur Java 21.

## Fonctionnalités par version et concepts
| Concept | Version | Classe/fichier de démo |
|---|---:|---|
| C153 Lambdas et streams | 8 | `FeaturesByVersion.Java8` |
| C154 `java.time`, `Optional` | 8 | `FeaturesByVersion.Java8` |
| C155 Modules, collections immuables, `takeWhile`, méthodes privées d'interface | 9 | `FeaturesByVersion.Java9` |
| C156 `var` local | 10 | `FeaturesByVersion.Java10` |
| C157 Client HTTP | 11 | `FeaturesByVersion.Java11` |
| C158 Expressions `switch` | 14 | `FeaturesByVersion.Java14` |
| C159 Text blocks | 15 | `FeaturesByVersion.Java15` |
| C160 Records | 16 | `FeaturesByVersion.Java16` |
| C161 Classes scellées | 17 | `FeaturesByVersion.Java17` |
| C162 Threads virtuels; C163 motifs de records et gardes | 21 | `FeaturesByVersion.Java21` |
| C164 Scoped Values | 25 | Documentation seulement (`FeaturesByVersion.Java25Note`) |

Le système de modules Java 9 déclare les dépendances et l'encapsulation dans `module-info.java`; ce projet Maven classique montre les API sans ajouter de descripteur. `var` infère un type local statique, sans rendre Java dynamiquement typé. Les records sont des transporteurs de données avec état final; les sealed classes bornent les sous-types. Les threads virtuels sont peu coûteux pour les tâches bloquantes, pas une accélération universelle du calcul CPU. Les motifs de records déconstruisent les données; une garde `when` exprime une condition supplémentaire. Scoped Values (finalisées après Java 21) offrent un contexte immuable borné à l'exécution; elles ne sont pas compilables ici.

### Pièges courants
- Une collection `List.of` est immuable et rejette les éléments `null`.
- `Optional` convient surtout aux retours, pas à tous les champs et paramètres.
- Éviter les effets de bord dans un pipeline de streams; les opérations intermédiaires sont paresseuses.
- Ne pas épingler inutilement des threads virtuels en bloquant dans des sections `synchronized` (nuance dépendante de la version JDK).

## Questions d'entretien
1. **`var` est-il dynamique?** Non, le compilateur infère un type statique à l'initialisation.
2. **Quand préférer un record?** Pour un porteur de données transparent, peu mutable et sans identité métier indépendante.
3. **Pourquoi les threads virtuels?** Pour augmenter la concurrence des tâches bloquantes avec un modèle thread-per-task.
4. **Une opération intermédiaire Stream s'exécute-t-elle immédiatement?** Non, le terminal déclenche le pipeline.

## Exécution
```powershell
mvn -q -pl m14-modern-java -am package
java -cp m14-modern-java\target\classes;m00-common\target\classes com.roadmap.m14.Main
```
