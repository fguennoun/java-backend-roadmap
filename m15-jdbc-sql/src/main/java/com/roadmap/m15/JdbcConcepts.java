package com.roadmap.m15;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import org.h2.jdbcx.JdbcDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.Arrays;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/** C165-C176: Compact JDBC, SQL, transaction and distribution demonstrations. */
public final class JdbcConcepts {
    private static final Logger LOG = DemoLog.get(JdbcConcepts.class);
    private static final JdbcDataSource DATA_SOURCE = dataSource();
    private JdbcConcepts() { }

    private static JdbcDataSource dataSource() {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:roadmap;DB_CLOSE_DELAY=-1");
        ds.setUser("sa");
        return ds;
    }

    public static void run() throws Exception {
        ConnectionDemo.run();
        StatementDemo.run();
        PoolDemo.run();
        BatchDemo.run();
        JoinDemo.run();
        WindowDemo.run();
        ConstraintDemo.run();
        PlanDemo.run();
        TransactionDemo.run();
        IsolationDemo.run();
        LockingDemo.run();
        ShardingDemo.run();
    }

    private static void createSchema() throws SQLException {
        try (Connection c = DATA_SOURCE.getConnection(); var s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS department(id INT PRIMARY KEY, name VARCHAR(40) UNIQUE NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS employee(id INT PRIMARY KEY, name VARCHAR(60) UNIQUE NOT NULL, " +
                    "dept_id INT NOT NULL REFERENCES department(id), salary DECIMAL(10,2) CHECK(salary > 0), version INT NOT NULL DEFAULT 0)");
            s.execute("MERGE INTO department KEY(id) VALUES(10,'Engineering'),(20,'Support')");
        }
    }

    /** C165: A DataSource creates JDBC connections and is preferable to managing DriverManager globally. */
    public static final class ConnectionDemo {
        private ConnectionDemo() { }
        public static void run() throws SQLException {
            createSchema();
            try (Connection c = DATA_SOURCE.getConnection()) {
                LOG.info("C165 connection=" + c.getMetaData().getDatabaseProductName() + ", autocommit=" + c.getAutoCommit());
            }
        }
    }

    /** C166: ResultSet reads rows; PreparedStatement binds data instead of treating it as SQL syntax. */
    public static final class StatementDemo {
        private StatementDemo() { }
        public static void run() throws SQLException {
            try (Connection c = DATA_SOURCE.getConnection(); var s = c.createStatement()) {
                s.executeUpdate("INSERT INTO employee(id,name,dept_id,salary) VALUES(1,'Ada',10,120000)");
                String attack = "' OR '1'='1";
                try (var unsafe = c.createStatement(); var rows = unsafe.executeQuery("SELECT count(*) FROM employee WHERE name='" + attack + "'")) {
                    rows.next(); LOG.info("C166 unsafe concatenation can match all rows: " + rows.getInt(1));
                }
                try (var ps = c.prepareStatement("SELECT id,name FROM employee WHERE name=?")) {
                    ps.setString(1, attack);
                    try (var rows = ps.executeQuery()) { LOG.info("C166 parameterized match: " + rows.next()); }
                }
            }
        }
    }

    /** C167: A small BlockingQueue pool illustrates reuse; production code should use a mature pool. */
    public static final class PoolDemo {
        private PoolDemo() { }
        private static final class TinyPool implements AutoCloseable {
            private final BlockingQueue<Connection> idle = new ArrayBlockingQueue<>(1);
            TinyPool() throws SQLException { idle.add(DATA_SOURCE.getConnection()); }
            Connection borrow() throws InterruptedException { return idle.take(); }
            void release(Connection connection) throws InterruptedException { idle.put(connection); }
            @Override public void close() throws SQLException { idle.forEach(connection -> { try { connection.close(); } catch (SQLException e) { throw new IllegalStateException(e); } }); }
        }
        public static void run() throws Exception {
            try (TinyPool pool = new TinyPool()) {
                Connection c = pool.borrow();
                try (var ps = c.prepareStatement("SELECT 1"); var rs = ps.executeQuery()) { rs.next(); LOG.info("C167 pooled connection returned " + rs.getInt(1)); }
                finally { pool.release(c); }
            }
        }
    }

    /** C168: Batch statements reduce round trips for groups of similar writes. */
    public static final class BatchDemo {
        private BatchDemo() { }
        public static void run() throws SQLException {
            try (Connection c = DATA_SOURCE.getConnection(); var ps = c.prepareStatement("INSERT INTO employee(id,name,dept_id,salary) VALUES(?,?,?,?)")) {
                Object[][] rows = {{2,"Grace",10,130000}, {3,"Linus",20,110000}, {4,"Margaret",10,125000}};
                for (Object[] row : rows) {
                    ps.setInt(1, (int) row[0]); ps.setString(2, (String) row[1]); ps.setInt(3, (int) row[2]);
                    ps.setInt(4, (int) row[3]); ps.addBatch();
                }
                LOG.info("C168 batch rows=" + ps.executeBatch().length);
            }
        }
    }

    /** C169: Joins combine related rows; a correlated subquery can select department-level conditions. */
    public static final class JoinDemo {
        private JoinDemo() { }
        public static void run() throws SQLException {
            try (Connection c = DATA_SOURCE.getConnection(); var s = c.createStatement();
                 var rs = s.executeQuery("SELECT d.name, COUNT(e.id) FROM department d LEFT JOIN employee e ON e.dept_id=d.id " +
                         "WHERE d.id IN (SELECT dept_id FROM employee WHERE salary > 100000) GROUP BY d.name ORDER BY d.name")) {
                while (rs.next()) LOG.info("C169 " + rs.getString(1) + " employees=" + rs.getInt(2));
            }
        }
    }

    /** C170: Window functions rank and aggregate rows without collapsing the detail rows. */
    public static final class WindowDemo {
        private WindowDemo() { }
        public static void run() throws SQLException {
            String sql = "SELECT name, ROW_NUMBER() OVER(ORDER BY salary DESC), RANK() OVER(ORDER BY salary DESC), " +
                    "SUM(salary) OVER(PARTITION BY dept_id) FROM employee ORDER BY salary DESC";
            try (Connection c = DATA_SOURCE.getConnection(); var s = c.createStatement(); var rs = s.executeQuery(sql)) {
                if (rs.next()) LOG.info("C170 top=" + rs.getString(1) + " row=" + rs.getInt(2) + " rank=" + rs.getInt(3) + " deptSum=" + rs.getBigDecimal(4));
            }
            try (Connection c = DATA_SOURCE.getConnection(); var s = c.createStatement();
                 var rs = s.executeQuery("SELECT dept_id, COUNT(*) FROM employee GROUP BY dept_id ORDER BY dept_id")) {
                while (rs.next()) LOG.info("C170 GROUP BY department=" + rs.getInt(1) + " count=" + rs.getInt(2));
            }
        }
    }

    /** C171: Primary/foreign keys and CHECK/UNIQUE constraints enforce invariants at the database boundary. */
    public static final class ConstraintDemo {
        private ConstraintDemo() { }
        public static void run() throws SQLException {
            try (Connection c = DATA_SOURCE.getConnection(); var s = c.createStatement()) {
                try { s.executeUpdate("INSERT INTO employee(id,name,dept_id,salary) VALUES(90,'Bad',999,-1)"); }
                catch (SQLException expected) { LOG.info("C171 invalid FK/CHECK rejected: SQLState=" + expected.getSQLState()); }
            }
        }
    }

    /** C172: EXPLAIN exposes a plan; indexes should be justified by workload and measurement. */
    public static final class PlanDemo {
        private PlanDemo() { }
        public static void run() throws SQLException {
            try (Connection c = DATA_SOURCE.getConnection(); var s = c.createStatement()) {
                s.execute("CREATE INDEX IF NOT EXISTS idx_employee_department ON employee(dept_id)");
                try (var rs = s.executeQuery("EXPLAIN SELECT * FROM employee WHERE dept_id=10")) {
                    rs.next(); LOG.info("C172 plan: " + rs.getString(1));
                }
            }
        }
    }

    /** C173: Commit, rollback and savepoints provide atomicity boundaries. */
    public static final class TransactionDemo {
        private TransactionDemo() { }
        public static void run() throws SQLException {
            try (Connection c = DATA_SOURCE.getConnection()) {
                c.setAutoCommit(false);
                try (var s = c.createStatement()) {
                    s.executeUpdate("INSERT INTO employee(id,name,dept_id,salary) VALUES(50,'RollbackMe',10,50000)");
                    Savepoint savepoint = c.setSavepoint();
                    s.executeUpdate("INSERT INTO employee(id,name,dept_id,salary) VALUES(51,'AlsoRollback',10,51000)");
                    c.rollback(savepoint);
                    c.commit();
                    s.executeUpdate("INSERT INTO employee(id,name,dept_id,salary) VALUES(52,'FullRollback',10,52000)");
                    c.rollback();
                    LOG.info("C173 committed pre-savepoint row, rolled back to savepoint, then rolled back a second transaction");
                } catch (SQLException e) { c.rollback(); throw e; }
            }
        }
    }

    /** C174: Reports isolation levels supported by this database; anomaly guarantees vary by engine. */
    public static final class IsolationDemo {
        private IsolationDemo() { }
        public static void run() throws SQLException {
            try (Connection c = DATA_SOURCE.getConnection()) {
                var metadata = c.getMetaData();
                int[] levels = {Connection.TRANSACTION_READ_UNCOMMITTED, Connection.TRANSACTION_READ_COMMITTED,
                        Connection.TRANSACTION_REPEATABLE_READ, Connection.TRANSACTION_SERIALIZABLE};
                String supported = Arrays.stream(levels).filter(level -> {
                    try { return metadata.supportsTransactionIsolationLevel(level); }
                    catch (SQLException e) { throw new IllegalStateException(e); }
                }).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
                LOG.info("C174 active isolation=" + c.getTransactionIsolation() + ", supported JDBC levels=" + supported);
            }
        }
    }

    /** C175: Version predicates implement optimistic locking; SELECT FOR UPDATE illustrates pessimistic locking. */
    public static final class LockingDemo {
        private LockingDemo() { }
        public static void run() throws SQLException {
            try (Connection c = DATA_SOURCE.getConnection()) {
                int updated;
                try (var ps = c.prepareStatement("UPDATE employee SET salary=salary+1, version=version+1 WHERE id=1 AND version=0")) { updated = ps.executeUpdate(); }
                try (var ps = c.prepareStatement("UPDATE employee SET salary=salary+1, version=version+1 WHERE id=1 AND version=0")) {
                    LOG.info("C175 optimistic update=" + updated + ", stale update=" + ps.executeUpdate());
                }
                c.setAutoCommit(false);
                try (var s = c.createStatement(); var rs = s.executeQuery("SELECT id FROM employee WHERE id=1 FOR UPDATE")) {
                    LOG.info("C175 pessimistic row locked=" + rs.next());
                    c.commit();
                } catch (SQLException e) { c.rollback(); throw e; }
            }
        }
    }

    /** C176: A deterministic hash router models shard placement; it is not replication or a production router. */
    public static final class ShardingDemo {
        private ShardingDemo() { }
        static int shardFor(String key, int shardCount) { return Math.floorMod(key.hashCode(), shardCount); }
        public static void run() {
            LOG.info("C176 customer-42 routes to shard " + shardFor("customer-42", 4) + "; replication copies data instead.");
        }
    }
}
