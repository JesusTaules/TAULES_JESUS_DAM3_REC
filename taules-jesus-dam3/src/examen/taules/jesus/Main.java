package taules.jesus;

import taules.jesus.beans.Incidente;
import taules.jesus.beans.InformeIncidente;
import taules.jesus.beans.Soc;
import taules.jesus.dao.IncidenteDAOImpl;
import taules.jesus.dao.InformeIncidenteDAOImpl;
import taules.jesus.dao.SocDAOImpl;
import taules.jesus.motores.MotorFactory;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        IncidenteDAOImpl dao = new IncidenteDAOImpl(
                MotorFactory.create(MotorFactory.POSTGRE));
        InformeIncidenteDAOImpl dao1 = new InformeIncidenteDAOImpl(
                MotorFactory.create((MotorFactory.POSTGRE)));
        SocDAOImpl socdao1 = new SocDAOImpl(
                MotorFactory.create(MotorFactory.POSTGRE));

        // TEST 1 ADD
        System.out.println("=== TEST 1: ADD INCIDENTE ===");
        Incidente nueva = new Incidente();
        nueva.setCodigoIncidente("CASO-2026-001");
        nueva.setTipoIncidente("ADN");
        nueva.setFechaDeteccion("2026-01-15");
        nueva.setEstado("EN_ANALISIS");
        //nueva.getSoc().setId(1);
        dao.add(nueva);

        // TEST 2 UPDATE
        System.out.println("\n=== TEST 2: UPDATE INCIDENTE ===");
        Incidente actualizada = new Incidente();
        actualizada.setCodigoIncidente("CASO-2026-001-UPDATED");
        actualizada.setTipoIncidente("ADN");
        actualizada.setFechaDeteccion("2026-01-15");
        actualizada.setEstado("ANALIZADA");
        //actualizada.getSoc().setId(1);
        dao.update(1, actualizada);

        // TEST 3 FIND
        System.out.println("\n=== TEST 3: FIND INCIDENTES ID=1 ===");
        Incidente encontrada = dao.find(1);
        System.out.println(encontrada);

        // TEST 4 FIND ALL
        System.out.println("\n=== TEST 4: FIND ALL INCIDENTES ===");
        ArrayList<Incidente> todas = dao.findAll();
        for (Incidente m : todas) System.out.println(m);

        // TEST 5 FIND BY
        System.out.println("\n=== TEST 5: FIND BY SOC ID=1 ===");
        InformeIncidente porCentro = dao1.findByIncidente(1);

        // TEST 6
        System.out.println("\n=== TEST 6: FIND INCIDENTE WITH INFORME_INCIDENTE ID=1 ===");
        Incidente conInforme = dao.findMuestraWithInforme(1);
        System.out.println(conInforme);
        System.out.println(conInforme.getInforme());

        // TEST 7
        System.out.println("\n=== BONUS: INCIDENTES_CRITICOS ===");
        ArrayList<Incidente> peligrosas = dao.findMuestrasPeligrosas();
        for (Incidente m : peligrosas) {
            System.out.println("INCIDENTE:  " + m);
            System.out.println("SOC:   " + m.getSoc());
            System.out.println("INFORME_INCIDENTE:  " + m.getInforme());
            System.out.println("---");
        }

        // TEST 8
        SocDAOImpl centroDAO = new SocDAOImpl(
                MotorFactory.create(MotorFactory.POSTGRE));

        System.out.println("\n=== FIND ALL SOCS ===");
        centroDAO.findAll().forEach(System.out::println);

        System.out.println("\n=== FIND CENTROS EN ESPAÑA ===");
        centroDAO.findByPais("ESPAÑA").forEach(System.out::println);

        // TEST 9
        InformeIncidenteDAOImpl informeDAO = new InformeIncidenteDAOImpl(
                MotorFactory.create(MotorFactory.POSTGRE));

        System.out.println("\n=== FIND ALL INFORMES ===");
        informeDAO.findAll().forEach(System.out::println);

        System.out.println("\n=== FIND INFORME DE MUESTRA ID=1 ===");
        System.out.println(informeDAO.findByIncidente(1));

        System.out.println("\n=== FIND ADN POSITIVOS ===");
        informeDAO.findMalwareDetectado().forEach(System.out::println);

        System.out.println("\n=== FIND NIVEL RIESGO > 90 ===");
        informeDAO.findByNivelRiesgoMin(90).forEach(System.out::println);

        // DYNAMIC UPDATE:
        System.out.println("===== BLOQUE 8: DYNAMIC UPDATE =====");
        Map<String, Object> campos = new LinkedHashMap<>();
        campos.put("NOMBRE", "Centro Actualizado Dinamicamente");
        campos.put("NIVEL_SEGURIDAD", "ALTO");
        centroDAO.dynamicUpdate("CENTROS_FORENSES", campos, 1);
        System.out.println(centroDAO.find(1));

    }
}