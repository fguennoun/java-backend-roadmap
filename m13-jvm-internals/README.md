# Internals de la JVM

**Niveau :** Senior

## Objectifs
Comprendre le chargement des classes, les zones mémoire, le GC, les références et les outils de diagnostic de la JVM.

## Concepts et démos
| Concept | Classe/fichier |
|---|---|
| C141–C142 Chargement, linking et délégation parentale | `ClassLoadingDemo.java` |
| C143, C145, C147–C149 Heap, Metaspace, GC et collecteurs | `MemoryDemo.java` |
| C144 Pile, frames et débordement | `StackDemo.java` |
| C146 JIT et code cache | `JitWarmupDemo.java` |
| C150 Références | `ReferenceDemo.java` |
| C151 Fuites mémoire | `LeakDemo.java` |
| C152 Diagnostics | `ThreadDiagnosticsDemo.java` |

Le chargement comprend chargement, vérification/préparation/résolution (linking), puis initialisation. La délégation parentale évite de redéfinir les classes de la plateforme; un chargeur enfant-first est une exception encadrée. La heap est souvent présentée en jeunes/vieilles générations; les pool names et la Metaspace dépendent du collecteur/JVM. Les frames d'appel résident sur la pile du thread; le PC est propre au thread et les appels natifs utilisent une pile native. La JIT compile les chemins chauds dans le code cache. GC est opportuniste: `System.gc()` n'est qu'une suggestion.

Les références fortes gardent un objet vivant; soft references sont sensibles à la pression mémoire, weak references conviennent aux clés faibles, phantom references servent au suivi post-mortem via une `ReferenceQueue` (jamais à récupérer l'objet). Une collection statique et un listener non désabonné sont des causes typiques de fuite; la démo reste bornée et ne provoque pas d'OOME.

### Pièges courants
- Ne pas supposer que les noms des pools ni les générations sont identiques sur toutes les JVM.
- Un `OutOfMemoryError` n'est pas une stratégie de gestion mémoire; diagnostiquer les rétentions et les limites.
- Un dump de threads peut contenir des données sensibles; protéger et limiter sa diffusion.

## Questions d'entretien
1. **Quand une classe est-elle initialisée?** À son premier usage actif, après chargement et linking.
2. **Pourquoi déléguer au parent?** Pour préserver l'identité et la cohérence des classes partagées.
3. **`System.gc()` garantit-il un GC?** Non, c'est une demande que la JVM peut ignorer.
4. **Comment une `WeakHashMap` libère-t-elle une entrée?** Quand sa clé n'est plus fortement référencée.

## Exécution
```powershell
mvn -q -pl m13-jvm-internals -am package
java -cp m13-jvm-internals\target\classes;m00-common\target\classes com.roadmap.m13.Main
java -XX:+PrintCompilation -cp m13-jvm-internals\target\classes;m00-common\target\classes com.roadmap.m13.Main
```

Outils utiles: `jcmd <pid> VM.flags`, `jcmd <pid> GC.heap_info`, `jstack <pid>`, `jmap -histo <pid>`, `jcmd <pid> JFR.start name=sample duration=30s filename=sample.jfr`. Les options GC usuelles incluent `-XX:+UseSerialGC`, `-XX:+UseParallelGC`, `-XX:+UseG1GC`, `-XX:+UseZGC` et `-XX:+UseShenandoahGC` (disponibilité dépendante du build); vérifier avec `java -XX:+PrintFlagsFinal -version`. Java Flight Recorder peut être démarré par `jcmd <pid> JFR.start`.
