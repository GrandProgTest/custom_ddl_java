package ddlauto;

import ddlauto.EntityScanner.ColumnInfo;
import ddlauto.EntityScanner.TableInfo;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CreateTables {

    private final Connection connection;
    private final String schemaName;

    public CreateTables(Connection connection, String schemaName) {
        this.connection = connection;
        this.schemaName = schemaName;
    }

    public void createTablesForEntities(List<Class<?>> entityClasses) throws SQLException {
        Set<String> existingTables = getExistingTables();

        for (Class<?> entityClass : entityClasses) {
            if (!EntityScanner.isEntity(entityClass)) {
                continue;
            }

            TableInfo tableInfo = EntityScanner.scanEntity(entityClass);

            if (!existingTables.contains(tableInfo.tableName.toLowerCase())) {
                createTable(tableInfo);
                System.out.println("Created table: " + tableInfo.tableName);
            } else {
                System.out.println("Table already exists: " + tableInfo.tableName);
            }
        }
    }

    private Set<String> getExistingTables() throws SQLException {
        Set<String> tables = new HashSet<>();
        DatabaseMetaData metaData = connection.getMetaData();

        try (ResultSet rs = metaData.getTables(schemaName, null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME").toLowerCase());
            }
        }

        return tables;
    }

    private void createTable(TableInfo tableInfo) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("CREATE TABLE ").append(tableInfo.tableName).append(" (");

        List<String> primaryKeys = new ArrayList<>();

        for (int i = 0; i < tableInfo.columns.size(); i++) {
            ColumnInfo column = tableInfo.columns.get(i);

            if (i > 0) {
                sql.append(", ");
            }

            sql.append(column.name).append(" ").append(column.sqlType);

            if (column.autoIncrement) {
                sql.append(" AUTO_INCREMENT");
            }

            if (!column.nullable) {
                sql.append(" NOT NULL");
            }

            if (column.isPrimaryKey) {
                primaryKeys.add(column.name);
            }
        }

        if (!primaryKeys.isEmpty()) {
            sql.append(", PRIMARY KEY (");
            for (int i = 0; i < primaryKeys.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append(primaryKeys.get(i));
            }
            sql.append(")");
        }

        sql.append(")");

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql.toString());
        }
    }
}
