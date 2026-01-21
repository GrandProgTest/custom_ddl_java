package ddlauto;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class TypeMapper {
    private static final Map<Class<?>, String> TYPE_MAP = new HashMap<>();

    static {
        TYPE_MAP.put(int.class, "INT");
        TYPE_MAP.put(Integer.class, "INT");
        TYPE_MAP.put(long.class, "BIGINT");
        TYPE_MAP.put(Long.class, "BIGINT");
        TYPE_MAP.put(short.class, "SMALLINT");
        TYPE_MAP.put(Short.class, "SMALLINT");
        TYPE_MAP.put(byte.class, "TINYINT");
        TYPE_MAP.put(Byte.class, "TINYINT");
        TYPE_MAP.put(BigInteger.class, "BIGINT");
        TYPE_MAP.put(BigDecimal.class, "DECIMAL(19,2)");
        TYPE_MAP.put(double.class, "DOUBLE");
        TYPE_MAP.put(Double.class, "DOUBLE");
        TYPE_MAP.put(float.class, "FLOAT");
        TYPE_MAP.put(Float.class, "FLOAT");
        TYPE_MAP.put(String.class, "VARCHAR");
        TYPE_MAP.put(boolean.class, "BOOLEAN");
        TYPE_MAP.put(Boolean.class, "BOOLEAN");
        TYPE_MAP.put(LocalDate.class, "DATE");
        TYPE_MAP.put(LocalDateTime.class, "DATETIME");
        TYPE_MAP.put(java.sql.Date.class, "DATE");
        TYPE_MAP.put(java.sql.Timestamp.class, "TIMESTAMP");
    }

    public static String getSqlType(Class<?> javaType, int length) {
        String sqlType = TYPE_MAP.getOrDefault(javaType, "TEXT");

        if (sqlType.equals("VARCHAR") && length > 0) {
            return sqlType + "(" + length + ")";
        }

        return sqlType;
    }

    public static String getSqlType(Class<?> javaType) {
        return getSqlType(javaType, 255);
    }
}
