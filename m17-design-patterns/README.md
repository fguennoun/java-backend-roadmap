# Conception logicielle et patrons

**Niveau : Senior**

## Objectifs
Reconnaître les compromis SOLID, choisir des patrons sans sur-ingénierie et séparer les responsabilités.

## Concepts et démonstrations

| Concept | Démo |
|---|---|
| C189 SOLID | `PatternDemos.solid()` |
| C190 DRY/KISS/YAGNI | `PatternDemos.principles()` |
| C191 Injection | `PatternDemos.injection()` |
| C192 Singleton | `PatternDemos.singleton()` |
| C193 Factory / Abstract Factory | `PatternDemos.factories()` |
| C194 Builder / Prototype | `PatternDemos.creation()` |
| C195 Adapter / Facade | `PatternDemos.structural()` |
| C196 Decorator / Proxy | `PatternDemos.wrapping()` |
| C197 Strategy | `PatternDemos.strategy()` |
| C198 Observer | `PatternDemos.observer()` |
| C199 Command / Template Method | `PatternDemos.behavioral()` |
| C200 Architecture en couches / clean | `ArchitectureDemo` |

## Théorie
- **C189 SOLID** : responsabilité unique, extension sans modification, substitution de Liskov, interfaces ciblées, dépendance aux abstractions. La démo nomme un mauvais couplage puis montre des types compatibles.
- **C190** : éviter duplication, préférer la solution la plus simple et reporter les fonctions hypothétiques (YAGNI).
- **C191** : injecter les dépendances au constructeur; le point de composition assemble les objets.
- **C192** : enum et holder garantissent une initialisation sûre; l'initialisation paresseuse double-checkée est fragile sans `volatile`.
- **C193–194** : factory masque le choix du type, abstract factory crée des familles cohérentes; builder clarifie les options, prototype copie un objet.
- **C195–196** : adapter traduit une interface, facade simplifie un sous-système, decorator ajoute un comportement, proxy contrôle l'accès.
- **C197–199** : stratégie interchangeable, observer notifie les abonnés, command encapsule une action, template method fixe l'algorithme.
- **C200** : domaine indépendant, cas d'usage, adaptateur entrant et dépôt sortant isolent les détails d'infrastructure.

## Pièges courants
Singleton global complique les tests; ne confondre pas patron et objectif. Une classe enfant doit respecter le contrat parent. Ne pas créer des abstractions prématurées. Les couches ne doivent pas faire dépendre le domaine de l'infrastructure.

## Questions d'entretien
1. **Pourquoi l'injection constructeur ?** Dépendances explicites et invariants testables à la construction.
2. **Decorator ou proxy ?** Ajout transparent de comportement contre contrôle d'accès/lifecycle.
3. **Comment respecter OCP ?** Isoler les variantes derrière un contrat et étendre par implémentation.
4. **Quand éviter Singleton ?** Quand une instance globale mutable ou un test isolé devient problématique.

## Exécution
`mvn -q -pl m17-design-patterns -am package` puis `java -cp m17-design-patterns\target\classes;m00-common\target\classes com.roadmap.m17.Main`