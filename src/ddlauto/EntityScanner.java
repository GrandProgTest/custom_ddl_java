package ddlauto;

import ddlauto.annotations.Column;
import ddlauto.annotations.Entity;
import ddlauto.annotations.Id;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class EntityScanner {

    public static class ColumnInfo {
        public String name;
        public String sqlType;
        public boolean nullable;
        public boolean isPrimaryKey;
        public boolean autoIncrement;

        public ColumnInfo(String name, String sqlType, boolean nullable, boolean isPrimaryKey, boolean autoIncrement) {
            this.name = name;
            this.sqlType = sqlType;
            this.nullable = nullable;
            this.isPrimaryKey = isPrimaryKey;
            this.autoIncrement = autoIncrement;
        }
    }

    public static class TableInfo {
        public String tableName;
        public List<ColumnInfo> columns;

        public TableInfo(String tableName) {
            this.tableName = tableName;
            this.columns = new ArrayList<>();
        }
    }

    public static boolean isEntity(Class<?> clazz) {
        return clazz.isAnnotationPresent(Entity.class);
    }

    public static TableInfo scanEntity(Class<?> clazz) {
        if (!isEntity(clazz)) {
            throw new IllegalArgumentException("Class " + clazz.getName() + " is not annotated with @Entity");
        }

        Entity entityAnnotation = clazz.getAnnotation(Entity.class);
        String tableName = entityAnnotation.tableName().isEmpty()
            ? camelCaseToSnakeCase(clazz.getSimpleName())
            : entityAnnotation.tableName();

        TableInfo tableInfo = new TableInfo(tableName);

        for (Field field : clazz.getDeclaredFields()) {
            ColumnInfo columnInfo = processField(field);
            if (columnInfo != null) {
                tableInfo.columns.add(columnInfo);
            }
        }

        return tableInfo;
    }

    private static ColumnInfo processField(Field field) {
        boolean isPrimaryKey = field.isAnnotationPresent(Id.class);
        Column columnAnnotation = field.getAnnotation(Column.class);

        String columnName;
        boolean nullable = true;
        int length = 255;

        if (columnAnnotation != null) {
            columnName = columnAnnotation.name().isEmpty()
                ? camelCaseToSnakeCase(field.getName())
                : columnAnnotation.name();
            nullable = columnAnnotation.nullable();
            length = columnAnnotation.length();
        } else {
            columnName = camelCaseToSnakeCase(field.getName());
        }

        String sqlType = TypeMapper.getSqlType(field.getType(), length);
        boolean autoIncrement = false;

        if (isPrimaryKey) {
            Id idAnnotation = field.getAnnotation(Id.class);
            autoIncrement = idAnnotation.autoIncrement();
            nullable = false;
        }

        return new ColumnInfo(columnName, sqlType, nullable, isPrimaryKey, autoIncrement);
    }

    public static String camelCaseToSnakeCase(String str) {
        return str.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
}
