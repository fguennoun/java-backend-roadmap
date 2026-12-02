# JDBC et SQL

**Niveau :** Medior

## Objectifs
Accéder à une base relationnelle avec JDBC, écrire du SQL sûr, raisonner sur transactions, contraintes et performances.

## Concepts et démos
| Concept | Classe/fichier de démo |
|---|---|
| C165 Connection et DataSource | `JdbcConcepts.ConnectionDemo` |
| C166 PreparedStatement et ResultSet | `JdbcConcepts.StatementDemo` |
| C167 Pooling | `JdbcConcepts.PoolDemo` |
| C168 Batch | `JdbcConcepts.BatchDemo` |
| C169 Jointures et sous-requêtes | `JdbcConcepts.JoinDemo` |
| C170 GROUP BY et fenêtres | `JdbcConcepts.WindowDemo` |
| C171 Normalisation et contraintes | `JdbcConcepts.ConstraintDemo` |
| C172 Index et plans | `JdbcConcepts.PlanDemo` |
| C173 ACID, transactions et savepoints | `JdbcConcepts.TransactionDemo` |
| C174 Isolation | `JdbcConcepts.IsolationDemo` |
| C175 Verrouillage optimiste/pessimiste | `JdbcConcepts.LockingDemo` |
| C176 Réplication et sharding | `JdbcConcepts.ShardingDemo` |

Le modèle sépare départements et employés, avec clés étrangères, unicité et vérification. `PreparedStatement` sépare SQL et données, empêchant l'injection. Une transaction regroupe des opérations atomiques; les niveaux d'isolation arbitrent cohérence et concurrence. Un pool réutilise des connexions coûteuses; la démo présente un pool minimal pédagogique, tandis qu'en production un pool éprouvé comme HikariCP est préférable. L'index accélère certaines lectures au prix de stockage et de coût d'écriture. Les fonctions de fenêtre calculent des agrégats tout en conservant les lignes.

H2 en mémoire sert au laboratoire; ses fonctionnalités et comportements ne remplacent pas une validation sur le SGBD cible. Les phénomènes dirty/non-repeatable/phantom reads sont des anomalies inter-transactionnelles, dont l'occurrence dépend du niveau d'isolation et du moteur. La réplication distribue les copies; le sharding distribue les données et complique jointures/transactions. Le routeur de hachage est une illustration seulement.

### Pièges courants
- Fermer chaque `ResultSet`, `Statement` et connexion avec try-with-resources.
- Toujours paramétrer les valeurs; ne jamais concaténer une entrée utilisateur dans SQL.
- Ne pas conserver une transaction ouverte inutilement; interpréter correctement l'autocommit.
- Un index n'est pas automatiquement utile: vérifier le plan et mesurer.

## Questions d'entretien
1. **Pourquoi `PreparedStatement`?** Pour paramétrer les valeurs, prévenir l'injection et permettre la réutilisation.
2. **Autocommit fait quoi?** Valide chaque instruction individuellement si activé.
3. **Verrouillage optimiste?** Mise à jour conditionnée par une version attendue, avec conflit détecté par le nombre de lignes.
4. **`SELECT FOR UPDATE`?** Verrouille les lignes ciblées jusqu'à la fin de la transaction selon le moteur.

## Exécution
```powershell
mvn -q -pl m15-jdbc-sql -am package
java -cp "m15-jdbc-sql\target\classes;m00-common\target\classes;$env:USERPROFILE\.m2\repository\com\h2database\h2\2.3.232\h2-2.3.232.jar" com.roadmap.m15.Main
mvn -q -pl m15-jdbc-sql -am test
```
