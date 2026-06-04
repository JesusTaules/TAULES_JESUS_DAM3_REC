package taules.jesus.dao;
import taules.jesus.motores.MotorSQL;
import taules.jesus.beans.Soc;
import java.sql.ResultSet;
import java.util.ArrayList;

public class SocDAOImpl extends AbstractDAO<Soc>{

    private static final String SQL_INSERT =
            "INSERT INTO SOCS " +
                    "(NOMBRE, PAIS, NIVEL_SEGURIDAD, AUTOR_EXAMEN) " +
                    "VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE SOCS SET " +
                    "NOMBRE=?, PAIS=?, NIVEL_SEGURIDAD=? " +
                    "WHERE ID=?";

    private static final String SQL_DELETE =
            "DELETE FROM SOCS WHERE ID=?";

    private static final String SQL_FIND =
            "SELECT * FROM SOCS WHERE ID=?";

    private static final String SQL_FIND_ALL =
            "SELECT * FROM SOCS ORDER BY ID";

    private static final String SQL_FIND_BY_PAIS =
            "SELECT * FROM SOCS WHERE PAIS=? ORDER BY NOMBRE";

    private static final String SQL_FIND_BY_NIVEL =
            "SELECT * FROM SOCS WHERE NIVEL_SEGURIDAD=? ORDER BY NOMBRE";

    // ═══════════════════════════════════════════
    // Constructor
    // ═══════════════════════════════════════════

    public SocDAOImpl(MotorSQL motorSQL) {
        super(motorSQL);
    }


    @Override
    public void add(Soc c) {
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_INSERT);
            motorSQL.getPs().setString(1, c.getNombre());
            motorSQL.getPs().setString(2, c.getPais());
            motorSQL.getPs().setString(3, c.getNivelSeguridad());
            motorSQL.getPs().setString(4, "TAULES_JESUS_DAM3");
            int rows = motorSQL.executeUpdate();
            System.out.println("ADD CENTRO → filas insertadas: " + rows);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
    }

    @Override
    public void update(int id, Soc c) {
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_UPDATE);
            motorSQL.getPs().setString(1, c.getNombre());
            motorSQL.getPs().setString(2, c.getPais());
            motorSQL.getPs().setString(3, c.getNivelSeguridad());
            motorSQL.getPs().setInt(4, id);
            int rows = motorSQL.executeUpdate();
            System.out.println("UPDATE CENTRO → filas actualizadas: " + rows);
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
            System.out.println("DELETE CENTRO → filas borradas: " + rows);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
    }

    @Override
    public Soc find(int id) {
        Soc c = null;
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND);
            motorSQL.getPs().setInt(1, id);
            ResultSet rs = motorSQL.executeQuery();
            if (rs.next()) c = mapCentro(rs);
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return c;
    }

    @Override
    public ArrayList<Soc> findAll() {
        ArrayList<Soc> lista = new ArrayList<>();
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND_ALL);
            ResultSet rs = motorSQL.executeQuery();
            while (rs.next()) lista.add(mapCentro(rs));
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return lista;
    }

    // Buscar por país (ej: todos los de 'ESPAÑA')
    public ArrayList<Soc> findByPais(String pais) {
        ArrayList<Soc> lista = new ArrayList<>();
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND_BY_PAIS);
            motorSQL.getPs().setString(1, pais);
            ResultSet rs = motorSQL.executeQuery();
            while (rs.next()) lista.add(mapCentro(rs));
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return lista;
    }

    // Buscar por nivel de seguridad (ej: 'ALTO', 'MAXIMO')
    public ArrayList<Soc> findByNivelSeguridad(String nivel) {
        ArrayList<Soc> lista = new ArrayList<>();
        try {
            motorSQL.connect();
            motorSQL.prepare(SQL_FIND_BY_NIVEL);
            motorSQL.getPs().setString(1, nivel);
            ResultSet rs = motorSQL.executeQuery();
            while (rs.next()) lista.add(mapCentro(rs));
        } catch (Exception e) {
            printError(e);
        } finally {
            motorSQL.close();
        }
        return lista;
    }

    // MAPPING:

    private Soc mapCentro(ResultSet rs) throws Exception {
        Soc c = new Soc();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setPais(rs.getString("pais"));
        c.setNivelSeguridad(rs.getString("nivel_seguridad"));
        return c;
    }
}
