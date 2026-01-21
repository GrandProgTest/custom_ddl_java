package ddlauto;

import ddlauto.EntityScanner.ColumnInfo;
import ddlauto.EntityScanner.TableInfo;

import java.sql.*;
import java.util.*;

public class AlterTables {

    private final Connection connection;
    private final String schemaName;

    public AlterTables(Connection connection, String schemaName) {
        this.connection = connection;
        this.schemaName = schemaName;
    }

    public void alterTablesForEntities(List<Class<?>> entityClasses) throws SQLException {
        for (Class<?> entityClass : entityClasses) {
            if (!EntityScanner.isEntity(entityClass)) {
                continue;
            }

            TableInfo tableInfo = EntityScanner.scanEntity(entityClass);

            if (tableExists(tableInfo.tableName)) {
                alterTable(tableInfo);
            }
        }
    }

    private boolean tableExists(String tableName) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();

        try (ResultSet rs = metaData.getTables(schemaName, null, tableName, new String[]{"TABLE"})) {
            return rs.next();
        }
    }

    private void alterTable(TableInfo tableInfo) throws SQLException {
        Map<String, ColumnMetadata> existingColumns = getExistingColumns(tableInfo.tableName);

        for (ColumnInfo column : tableInfo.columns) {
            if (!existingColumns.containsKey(column.name.toLowerCase())) {
                addColumn(tableInfo.tableName, column);
                System.out.println("Added column " + column.name + " to table " + tableInfo.tableName);
            } else {
                ColumnMetadata existingColumn = existingColumns.get(column.name.toLowerCase());
                if (needsModification(column, existingColumn)) {
                    modifyColumn(tableInfo.tableName, column);
                    System.out.println("Modified column " + column.name + " in table " + tableInfo.tableName);
                }
            }
        }
    }

    private Map<String, ColumnMetadata> getExistingColumns(String tableName) throws SQLException {
        Map<String, ColumnMetadata> columns = new HashMap<>();
        DatabaseMetaData metaData = connection.getMetaData();

        try (ResultSet rs = metaData.getColumns(schemaName, null, tableName, "%")) {
            while (rs.next()) {
                String columnName = rs.getString("COLUMN_NAME");
                String columnType = rs.getString("TYPE_NAME");
                int columnSize = rs.getInt("COLUMN_SIZE");
                boolean isNullable = rs.getString("IS_NULLABLE").equals("YES");

                columns.put(columnName.toLowerCase(), new ColumnMetadata(columnName, columnType, columnSize, isNullable));
            }
        }

        return columns;
    }

    private void addColumn(String tableName, ColumnInfo column) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(tableName);
        sql.append(" ADD COLUMN ").append(column.name).append(" ").append(column.sqlType);

        if (column.autoIncrement) {
            sql.append(" AUTO_INCREMENT");
        }

        if (!column.nullable) {
            sql.append(" NOT NULL");
        }

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql.toString());
        }
    }

    private void modifyColumn(String tableName, ColumnInfo column) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(tableName);
        sql.append(" MODIFY COLUMN ").append(column.name).append(" ").append(column.sqlType);

        if (column.autoIncrement) {
            sql.append(" AUTO_INCREMENT");
        }

        if (!column.nullable) {
            sql.append(" NOT NULL");
        }

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql.toString());
        }
    }

    private boolean needsModification(ColumnInfo newColumn, ColumnMetadata existingColumn) {
        String expectedType = normalizeType(newColumn.sqlType);
        String actualType = normalizeType(existingColumn.type);

        if (!expectedType.equals(actualType)) {
            return true;
        }

        if (newColumn.nullable != existingColumn.isNullable) {
            return true;
        }

        return false;
    }

    private String normalizeType(String type) {
        type = type.toUpperCase();
        if (type.startsWith("VARCHAR")) {
            return "VARCHAR";
        }
        if (type.startsWith("DECIMAL")) {
            return "DECIMAL";
        }
        return type;
    }

    private static class ColumnMetadata {
        String name;
        String type;
        int size;
        boolean isNullable;

        ColumnMetadata(String name, String type, int size, boolean isNullable) {
            this.name = name;
            this.type = type;
            this.size = size;
            this.isNullable = isNullable;
        }
    }
}
