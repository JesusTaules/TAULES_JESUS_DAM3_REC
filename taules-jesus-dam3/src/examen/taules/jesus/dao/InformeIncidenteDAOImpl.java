package taules.jesus.dao;

import taules.jesus.beans.InformeIncidente;
import taules.jesus.motores.MotorSQL;

import java.sql.ResultSet;
import java.util.ArrayList;

public class InformeIncidenteDAOImpl extends AbstractDAO<InformeIncidente>{

    //sql
    private static final String SQL_INSERT =
            "INSERT INTO INFORMES_INCIDENTES " +
                    "(MALWARE_DETECTADO, NIVEL_SEVERIDAD, CONCLUSION, FK_INCIDENTE_ID, AUTOR_EXAMEN) " +
                    "VALUES (?, ?, ?, ?, ?)";
    // ↑ FK_MUESTRA_ID es el ID de la muestra a la que pertenece este informe
    //   UNIQUE = solo puede haber un informe por muestra (relación 1:1)

    private static final String SQL_UPDATE =
            "UPDATE INFORMES_INCIDENTES SET " +
                    "MALWARE_DETECTADO=?, NIVEL_SEVERIDAD=?, CONCLUSION=? " +
                    "WHERE ID=?";

    private static final String SQL_DELETE =
            "DELETE FROM INFORMES_INCIDENTES WHERE ID=?";

    private static final String SQL_FIND =
            "SELECT * FROM INFORMES_INCIDENTES WHERE ID=?";

    private static final String SQL_FIND_ALL =
            "SELECT * FROM INFORMES_INCIDENTES ORDER BY ID";

    private static final String SQL_FIND_BY_INCIDENTE =
            "SELECT * FROM INFORMES_INCIDENTES WHERE FK_INCIDENTE_ID=?";
    // ↑ dado el ID de una muestra, devuelve su informe

    private static final String SQL_FIND_MALWARE_DETECTADO =
            "SELECT * FROM INFORMES_INCIDENTES WHERE MALWARE_DETECTADO = TRUE ORDER BY NIVEL_SEVERIDAD DESC";

    private static final String SQL_FIND_BY_NIVEL_MIN =
            "SELECT * FROM INFORMES_INCIDENTES WHERE NIVEL_SEVERIDAD > ? ORDER BY NIVEL_SEVERIDAD DESC";

    //sql fin

    public InformeIncidenteDAOImpl(MotorSQL motorSQL) {
        super(motorSQL);
    }

    @Override
    public void add(InformeIncidente inf) {
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_INSERT);
            motorSQL.getPs().setBoolean(1, inf.isMalwareDetectado());
            motorSQL.getPs().setInt(2, inf.getNivelSeguridad());
            motorSQL.getPs().setString(3, inf.getConclusion());
            motorSQL.getPs().setInt(4, inf.getFkIncidenteId());
            // ↑ este es el ID de la muestra a la que pertenece
            motorSQL.getPs().setString(5, "TAULES_JESUS_DAM3");
            int rows = motorSQL.executeUpdate();
            System.out.println("ADD INFORME → filas insertadas: " + rows);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
    }

    @Override
    public void update(int id, InformeIncidente inf) {
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_UPDATE);
            motorSQL.getPs().setBoolean(1, inf.isMalwareDetectado());
            motorSQL.getPs().setInt(2, inf.getNivelSeguridad());
            motorSQL.getPs().setString(3, inf.getConclusion());
            motorSQL.getPs().setInt(4, id);
            int rows = motorSQL.executeUpdate();
            System.out.println("UPDATE INFORME → filas actualizadas: " + rows);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
    }

    @Override
    public void delete(int id) {
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_DELETE);
            motorSQL.getPs().setInt(1, id);
            int rows = motorSQL.executeUpdate();
            System.out.println("DELETE INFORME → filas borradas: " + rows);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
    }

    @Override
    public InformeIncidente find(int id) {
        InformeIncidente inf = null;
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND);
            motorSQL.getPs().setInt(1, id);
            ResultSet rs = motorSQL.executeQuery();
            if (rs.next()) inf = mapInforme(rs);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return inf;
    }

    @Override
    public ArrayList<InformeIncidente> findAll() {
        ArrayList<InformeIncidente> lista = new ArrayList<>();
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND_ALL);
            ResultSet rs = motorSQL.executeQuery();
            while (rs.next()) lista.add(mapInforme(rs));
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return lista;
    }

    //OTRAS CONSULTAS:
    public InformeIncidente findByIncidente(int incidenteId) {
        InformeIncidente inf = null;
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND_BY_INCIDENTE);
            motorSQL.getPs().setInt(1, incidenteId);
            ResultSet rs = motorSQL.executeQuery();
            if (rs.next()) inf = mapInforme(rs);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return inf;
    }

    // Devuelve todos los informes con MALWARE detectado, ordenados por riesgo
    public ArrayList<InformeIncidente> findMalwareDetectado() {
        ArrayList<InformeIncidente> lista = new ArrayList<>();
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND_MALWARE_DETECTADO);
            ResultSet rs = motorSQL.executeQuery();
            while (rs.next()) lista.add(mapInforme(rs));
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return lista;
    }

    // Devuelve informes con nivel de riesgo por encima de un mínimo
    public ArrayList<InformeIncidente> findByNivelRiesgoMin(int nivelMin) {
        ArrayList<InformeIncidente> lista = new ArrayList<>();
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND_BY_NIVEL_MIN);
            motorSQL.getPs().setInt(1, nivelMin);
            ResultSet rs = motorSQL.executeQuery();
            while (rs.next()) lista.add(mapInforme(rs));
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return lista;
    }

        // MAPPING

    private InformeIncidente mapInforme(ResultSet rs) throws Exception {
        InformeIncidente inf = new InformeIncidente();
        inf.setId(rs.getInt("id"));
        inf.setMalwareDetectado(rs.getBoolean("malware_detectado"));
        inf.setNivelSeguridad(rs.getInt("nivel_seguridad"));
        inf.setConclusion(rs.getString("conclusion"));
        inf.setFkIncidenteId(rs.getInt("fk_incidente_id"));
        return inf;
    }
}
