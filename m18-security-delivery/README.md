# Sécurité et livraison

**Niveau : Senior**

## Objectifs
Appliquer des contrôles de sécurité essentiels, distinguer identité et permissions, et comprendre la chaîne de livraison.

## Concepts et démonstrations

| Concept | Démo / fichier |
|---|---|
| C201 validation / OWASP | `SecurityDemos.validation()` |
| C202 authentification / autorisation | `SecurityDemos.authorization()` |
| C203 PBKDF2 / AES-GCM | `SecurityDemos.crypto()` |
| C204 logs / métriques / corrélation | `SecurityDemos.observability()` |
| C205 tests unitaires et intégration | `SecurityDemosTest` |
| C206 fake / stub / TDD | `SecurityDemos.fake()` et tests |
| C207 Maven / Gradle | cette page |
| C208 Git / revue | cette page |
| C209 Linux | cette page |
| C210 Docker | `samples/Dockerfile`, `.dockerignore` |
| C211 CI/CD | `samples/ci.yml` |
| C212 Cloud / config | `SecurityDemos.configuration()` |

## Théorie
- **C201** : valider selon une liste autorisée aux frontières, échapper selon le contexte de sortie et normaliser/contrôler les chemins. Repères OWASP Top 10 : contrôle d'accès défaillant, mauvaise configuration, composants vulnérables, injection, défauts d'authentification et journalisation insuffisante. Les requêtes SQL réelles doivent être paramétrées, pas assemblées par concaténation.
- **C202** : authentification = qui êtes-vous; autorisation = avez-vous le droit d'effectuer cette action. Refuser par défaut.
- **C203** : PBKDF2 avec sel et coût pour mots de passe, comparaison constante; AES-GCM fournit confidentialité et intégrité. Préférer un gestionnaire de secrets et les bibliothèques éprouvées, jamais inventer un algorithme.
- **C204** : logs structurés (via `DemoLog`, une configuration `java.util.logging` partagée), métriques agrégées et identifiant de corrélation rendent une requête observable sans journaliser des secrets.
- **C205–206** : tests unitaires isolés, intégration avec dépendance réelle contrôlée; stub fixe les réponses, fake implémente un comportement simple, mock vérifie une interaction.
- **C207 Maven** : `validate → compile → test → package → verify → install → deploy`; `test` scope; `dependencyManagement` centralise les versions sans ajouter les dépendances; profils activables avec `-Pprod`. Gradle équivalents : tasks, `testImplementation`, `dependency constraints`, `-P`.
- **C208 Git** : branche courte `feature/...`, commits atomiques, PR, rebase/merge selon convention. Revue : tests, sécurité, API, erreurs, observabilité, documentation.
- **C209 Linux** : `pwd`, `ls -la`, `grep -R`, `find`, `tail -f`, `ps`, `curl -i`, `chmod`, `env`; attention aux permissions et à l'expansion du shell.
- **C210 Docker** : image immuable, multi-stage, utilisateur non-root, image minimale; ne copier ni secrets ni `.git`.
- **C211** : CI valide chaque changement; CD déploie de façon reproductible avec approbation/rollback selon le risque.
- **C212** : IaaS/PaaS/SaaS répartissent la responsabilité; régions et zones améliorent résilience; principes 12-factor privilégient configuration d'environnement.

## Pièges courants
Ne pas confondre échappement HTML et validation; AES-GCM nonce unique par clé; mots de passe jamais stockés en clair; logs sans tokens/PII; Docker n'est pas une frontière de sécurité complète.

## Questions d'entretien
1. **Sel vs secret ?** Un sel aléatoire unique empêche les tables pré-calculées; il n'a pas à être secret.
2. **Pourquoi GCM ?** Chiffrement authentifié détectant la modification.
3. **AuthN vs AuthZ ?** Vérifier l'identité puis les permissions.
4. **Stub vs fake ?** Réponse prédéfinie contre implémentation simplifiée fonctionnelle.

## Exécution
`mvn -q -pl m18-security-delivery -am package` puis `java -cp m18-security-delivery\target\classes;m00-common\target\classes com.roadmap.m18.Main`