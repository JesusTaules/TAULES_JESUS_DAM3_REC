package taules.jesus.dao;

import taules.jesus.beans.Incidente;
import taules.jesus.beans.InformeIncidente;
import taules.jesus.beans.Soc;
import taules.jesus.motores.MotorSQL;

import java.sql.ResultSet;
import java.util.ArrayList;

public class IncidenteDAOImpl extends AbstractDAO<Incidente>{

    //sql
    private static final String SQL_INSERT =
            "INSERT INTO INCIDENTES " +
                    "(CODIGO_INCIDENTE, TIPO_INCIDENTE, FECHA_DETECCION, ESTADO, FK_SOC_ID, AUTOR_EXAMEN) " +
                    "VALUES (?, ?, ?, ?, ?,?)";

    private static final String SQL_UPDATE =
            "UPDATE INCIDENTES SET " +
                    "CODIGO_INCIDENTE=?, TIPO_INCIDENTE, FECHA_DETECCION=?, " +
                    "ESTADO=?, FK_SOC_ID=? " +
                    "WHERE ID=?";

    private static final String SQL_DELETE =
            "DELETE FROM INCIDENTES WHERE ID=?";

    private static final String SQL_FIND =
            "SELECT * FROM INCIDENTES WHERE ID=?";

    private static final String SQL_FIND_ALL =
            "SELECT * FROM INCIDENTES ORDER BY ID";

    private static final String SQL_FIND_BY_CENTRO =
            "SELECT * FROM INCIDENTES WHERE FK_SOC_ID=? ORDER BY CODIGO_CASO";

    // TEST 6 — INNER JOIN entre MUESTRAS e INFORMES (relación 1:1)
    private static final String SQL_FIND_WITH_INFORME =
            "SELECT " +
                    "M.ID, M.CODIGO_INCIDENTE, TIPO_INCIDENTE, M.FECHA_DETECCION, M.ESTADO, " +
                    "I.ID AS INF_ID, I.MALWARE_DETECTADO, I.NIVEL_SEVERIDAD, I.CONCLUSION " +
                    "FROM INCIDENTES M " +
                    "INNER JOIN INFORMES_INCIDENTES I ON I.FK_INCIDENTE_ID = M.ID " +
                    "WHERE M.ID=?";

    // BONUS — MUESTRAS_PELIGROSAS (doble INNER JOIN)
    private static final String SQL_MUESTRAS_PELIGROSAS =
            "SELECT " +
                    "M.ID, M.CODIGO_INCIDENTE, TIPO_INCIDENTE, M.FECHA_DETECCION, M.ESTADO, " +
                    "C.ID AS CEN_ID, C.NOMBRE AS CEN_NOMBRE, C.PAIS, C.NIVEL_SEGURIDAD, " +
                    "I.ID AS INF_ID, I.MALWARE_DETECTADO, I.NIVEL_SEVERIDAD, I.CONCLUSION " +
                    "FROM INCIDENTES M " +
                    "INNER JOIN SOCS C ON M.FK_SOC_ID = C.ID " +
                    "INNER JOIN INFORMES_INCIDENTES I ON I.FK_INCIDENTE_ID = M.ID " +
                    "WHERE I.MALWARE_DETECTADO = TRUE " +
                    "AND I.NIVEL_SEVERIDAD > 90 " +
                    "AND C.PAIS = 'ESPAÑA'";
    //acaba sql

    public IncidenteDAOImpl(MotorSQL motorSQL) {
        super(motorSQL);
    }

    @Override
    public void add(Incidente m) {
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_INSERT);
            motorSQL.getPs().setString(1, m.getCodigoIncidente());
            motorSQL.getPs().setString(2, m.getTipoIncidente());
            motorSQL.getPs().setString(3, m.getFechaDeteccion());
            motorSQL.getPs().setString(4, m.getEstado());
            motorSQL.getPs().setInt(5, m.getSoc().getId());
            motorSQL.getPs().setString(6, "TAULES_JESUS_DAM3");
            int rows = motorSQL.executeUpdate();
            System.out.println("ADD MUESTRA → filas insertadas: " + rows);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
    }

    @Override
    public void update(int id, Incidente m) {
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_UPDATE);
            motorSQL.getPs().setString(1, m.getCodigoIncidente());
            motorSQL.getPs().setString(2, m.getTipoIncidente());
            motorSQL.getPs().setString(3, m.getFechaDeteccion());
            motorSQL.getPs().setString(4, m.getEstado());
            motorSQL.getPs().setInt(5, m.getSoc().getId());
            motorSQL.getPs().setInt(6, id);
            int rows = motorSQL.executeUpdate();
            System.out.println("UPDATE MUESTRA → filas actualizadas: " + rows);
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
            System.out.println("DELETE MUESTRA → filas borradas: " + rows);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
    }

    @Override
    public Incidente find(int id) {
        Incidente m = null;
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND);
            motorSQL.getPs().setInt(1, id);
            ResultSet rs = motorSQL.executeQuery();
            if (rs.next()) m = mapMuestra(rs);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return m;
    }

    @Override
    public ArrayList<Incidente> findAll() {
        ArrayList<Incidente> lista = new ArrayList<>();
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND_ALL);
            ResultSet rs = motorSQL.executeQuery();
            while (rs.next()) lista.add(mapMuestra(rs));
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return lista;
    }

    // ═══════════════════════════════════════════
    // TEST 6 — informe con informe incidente (INNER JOIN 1:1)
    // ═══════════════════════════════════════════

    public Incidente findMuestraWithInforme(int id) {
        Incidente m = new Incidente();
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND_WITH_INFORME);
            motorSQL.getPs().setInt(1, id);
            ResultSet rs = motorSQL.executeQuery();
            if (rs.next()) {
                // datos de INCIDENTE
                m.setId(rs.getInt(1));
                m.setCodigoIncidente(rs.getString(2));
                m.setTipoIncidente(rs.getString(3));
                m.setFechaDeteccion(rs.getString(4));
                m.setEstado(rs.getString(5));
                // datos de INFORMES_INCIDENTES
                m.getInforme().setId(rs.getInt(6));
                m.getInforme().setMalwareDetectado(rs.getBoolean(7));
                m.getInforme().setNivelSeguridad(rs.getInt(8));
                m.getInforme().setConclusion(rs.getString(9));
            }
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return m;
    }

    // BONUS — INCIDENTES_PELIGROSOS

    public ArrayList<Incidente> findMuestrasPeligrosas() {
        ArrayList<Incidente> lista = new ArrayList<>();
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_MUESTRAS_PELIGROSAS);
            ResultSet rs = motorSQL.executeQuery();
            while (rs.next()) {
                Incidente m = new Incidente();
                // datos muestra
                m.setId(rs.getInt(1));
                m.setCodigoIncidente(rs.getString(2));
                m.setTipoIncidente(rs.getString(3));
                m.setFechaDeteccion(rs.getString(4));
                m.setEstado(rs.getString(5));
                // datos centro
                Soc c = new Soc();
                c.setId(rs.getInt(6));
                c.setNombre(rs.getString(7));
                c.setPais(rs.getString(8));
                c.setNivelSeguridad(rs.getString(9));
                m.setSoc(c);
                // datos informe
                InformeIncidente i = new InformeIncidente();
                i.setId(rs.getInt(10));
                i.setMalwareDetectado(rs.getBoolean(11));
                i.setNivelSeguridad(rs.getInt(12));
                i.setConclusion(rs.getString(13));
                m.setInforme(i);
                lista.add(m);
            }
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return lista;
    }

    //MAPPING:
    private Incidente mapMuestra(ResultSet rs) throws Exception {
        Incidente m = new Incidente();
        m.setId(rs.getInt("id"));
        m.setCodigoIncidente(rs.getString("codigo_incidente"));
        m.setTipoIncidente(rs.getString("tipo_incidente"));
        m.setFechaDeteccion(rs.getString("fecha_deteccion"));
        m.setEstado(rs.getString("estado"));
        return m;
    }

}
