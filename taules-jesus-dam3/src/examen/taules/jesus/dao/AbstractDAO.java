package taules.jesus.dao;

import taules.jesus.motores.MotorSQL;

import java.util.Map;

public abstract class AbstractDAO<T> implements DAO<T> {
    protected MotorSQL motorSQL;

    public AbstractDAO(MotorSQL motorSQL) {
        this.motorSQL = motorSQL;
    }

    protected void printError(Exception e) {
        System.out.println("[ERROR] " + e.getMessage());
    }

    public void dynamicUpdate(String tabla, Map<String, Object> campos, int id) {
        if (campos == null || campos.isEmpty()) {
            System.out.println("[ERROR] No hay campos para actualizar");
            return;
        }
        // Construye dinámicamente: UPDATE tabla SET col1=?, col2=?, ... WHERE ID=?
        StringBuilder sql = new StringBuilder("UPDATE " + tabla + " SET ");
        for (String col : campos.keySet()) {
            sql.append(col).append(" = ?, ");
        }
        // Quita la última coma y espacio
        sql.setLength(sql.length() - 2);
        sql.append(" WHERE ID = ?");

        try {
            motorSQL.connect();
            motorSQL.prepare(sql.toString());
            int i = 1;
            for (Object valor : campos.values()) {
                motorSQL.getPs().setObject(i++, valor);
            }
            motorSQL.getPs().setInt(i, id);
            int rows = motorSQL.executeUpdate();
            System.out.println("DYNAMIC UPDATE — filas afectadas: " + rows);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
    }
}
