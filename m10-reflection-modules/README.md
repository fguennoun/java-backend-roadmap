# Réflexion et système de modules

**Niveau :** avancé

## Objectifs
Comprendre les métadonnées d’annotations, appeler des membres dynamiquement avec discernement, organiser les API avec JPMS et découvrir des services sans couplage direct.

## Concepts et démonstrations

| Concept | Classe/fichier de démonstration |
|---|---|
| C105 Annotations intégrées | `com.roadmap.m10.Main` |
| C106 Annotations personnalisées | `Main` (`@DemoTag`) |
| C107 Rétention et cible | `Main` (`@Retention`, `@Target`) |
| C108 Traitement d’annotations | `Main.demonstrateAnnotations` ; traitement à la compilation expliqué |
| C109 API Reflection | `Main.demonstrateReflectionAndHandles` |
| C110 Invocation dynamique | idem (`Method.invoke`) |
| C111 Proxies dynamiques | `Main.demonstrateProxy` |
| C112 Method handles | `Main.demonstrateReflectionAndHandles` |
| C113 Descripteur de module | `src/main/java/module-info.java` |
| C114 `requires`/`exports`/`opens` | module-info ; distinctions ci-dessous |
| C115 `ServiceLoader` | `GreetingService`, `SimpleGreetingService`, `META-INF/services/...` |
| C116 Runtimes personnalisés `jlink` | commandes ci-dessous |

## Théorie concise
- **C105-C107 :** les annotations standard documentent et vérifient des contrats (`@Override`, `@Deprecated`, `@SuppressWarnings`, `@FunctionalInterface`, `@SafeVarargs`). Pour une annotation maison, `RetentionPolicy` définit sa durée de vie (`SOURCE`, `CLASS`, `RUNTIME`) et `@Target` ses emplacements.
- **C108 :** le code démo inspecte des annotations à l’exécution. Le traitement de compilation emploie `javax.annotation.processing.Processor` et `javax.lang.model.*` pour valider ou générer du code pendant `javac`; ce n’est pas le scan Reflection du runtime.
- **C109-C112 :** Reflection décrit classes et membres et peut invoquer une méthode ; l’accès privé est limité par JPMS. `MethodHandle` offre des appels typés et optimisables. `Proxy` intercepte des appels d’interface ; c’est utile pour des adaptateurs, mais les handlers doivent gérer correctement exceptions et méthodes `Object`.
- **C113-C114 :** `module-info.java` nomme le module. `requires` exprime une dépendance, `exports` rend un package accessible au code compilant contre le module, `opens` autorise l’accès réfléchi profond (éventuellement vers un module ciblé). Ce module exporte son API et déclare le service/provider.
- **C115-C116 :** `ServiceLoader` découvre les fournisseurs via JPMS ou `META-INF/services`. `jlink` assemble un runtime modulaire réduit ; les dépendances et modules requis doivent être résolus avec `jdeps`.

Exemple de fabrication d’un runtime (depuis le module compilé/jaré et ses dépendances) :
```text
jdeps --module-path target\m10-reflection-modules-1.0.0-SNAPSHOT.jar --print-module-deps target\m10-reflection-modules-1.0.0-SNAPSHOT.jar
jlink --module-path "%JAVA_HOME%\jmods;target\m10-reflection-modules-1.0.0-SNAPSHOT.jar" --add-modules com.roadmap.reflection --output runtime-m10
```
Adaptez le module path aux dépendances réelles ; la commande de démonstration ne requiert pas `jlink`.

## Pièges courants
- Supposer qu’une annotation est visible au runtime sans `@Retention(RUNTIME)`.
- Ouvrir globalement tous les packages pour Reflection au lieu d’exposer une API minimale.
- Avaler l’exception d’invocation réfléchie : `InvocationTargetException` enveloppe l’exception métier.
- Utiliser Reflection comme substitut à une interface stable, ou oublier l’enregistrement d’un provider sur le classpath.

## Questions d’entretien
1. **`exports` ou `opens` ?** API de compilation/exécution accessible contre permission d’accès réfléchi profond.
2. **`CLASS` versus `RUNTIME` ?** L’annotation reste dans le bytecode mais n’est pas garantie visible par Reflection, contre présente à l’exécution.
3. **Quand utiliser `ServiceLoader` ?** Pour découpler un contrat d’implémentations découvrables.
4. **Pourquoi un `MethodHandle` ?** Appel dynamique typé avec sémantique et performances adaptées aux usages bas niveau.

## Exécution
```powershell
mvn -q -pl m10-reflection-modules -am package
java -cp m10-reflection-modules\target\classes;m00-common\target\classes com.roadmap.m10.Main
```
