# Gestion des exceptions

**Niveau :** intermédiaire (Medior), avec nuances Senior.

## Objectifs
Comprendre la hiérarchie des erreurs, choisir les exceptions adaptées, préserver les causes et gérer les ressources de façon fiable.

## Concepts et démos

| Concept | Classe/fichier de démo |
|---|---|
| C47–C51, C53–C54, C57–C58 | `ExceptionHandlingDemo.java` |
| C52, C55 | `ResourceDemo.java` |
| C56 | `OverrideDemo.java` |

## Théorie
- **C47** `Throwable` a deux branches principales : `Error` (défaillances généralement non récupérables) et `Exception`. `RuntimeException` est une sous-classe d'`Exception`.
- **C48** Les exceptions vérifiées doivent être déclarées ou interceptées; les exceptions non vérifiées (`RuntimeException`) n'ont pas cette obligation.
- **C49–C51** `try/catch/finally` traite les erreurs; un multi-catch accepte plusieurs types non liés. `finally` sert au nettoyage historique, mais peut masquer une exception si son propre code échoue.
- **C50, C53–C54** `throw` déclenche une exception, `throws` expose un contrat. Une exception personnalisée précise le contexte; passez l'exception d'origine comme cause pour conserver le diagnostic.
- **C52, C55** try-with-resources ferme automatiquement les ressources et conserve les erreurs de fermeture comme exceptions supprimées.
- **C56–C57** Une méthode redéfinie ne peut pas ajouter d'exception vérifiée plus large. Une stack trace décrit la pile d'appels au moment de la création.
- **C58** Interceptez au bon niveau, préférez des types spécifiques, ne taisez pas une erreur et n'utilisez pas les exceptions comme contrôle de flux normal.

## Pièges courants
Un `catch (Exception)` trop large cache les erreurs; `finally` peut écraser l'exception initiale; ignorer `getSuppressed()` perd des indices; relancer sans cause détruit le contexte.

## Questions d'entretien
1. **`throw` vs `throws` ?** `throw` déclenche une instance; `throws` déclare les exceptions possibles.
2. **Pourquoi les checked exceptions ?** Elles imposent un contrat de récupération ou de propagation à la compilation.
3. **Que fait try-with-resources ?** Ferme les ressources, dans l'ordre inverse d'ouverture, même après une erreur.
4. **Quand utiliser une exception personnalisée ?** Quand elle exprime un cas métier/actionnable plus précis que les types génériques.

## Exécution
À la racine : `mvn -q -pl m05-exception-handling -am package` puis `java -cp "m05-exception-handling\target\classes;m00-common\target\classes" com.roadmap.m05.Main`. Les sorties de démonstration passent par `DemoLog` et `java.util.logging`.
