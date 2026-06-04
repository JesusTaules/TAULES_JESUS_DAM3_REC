package taules.jesus.beans;

public class InformeIncidente {
    private int id;
    private boolean malwareDetectado;
    private int nivelSeguridad;

    public int getFkIncidenteId() {
        return fkIncidenteId;
    }

    public void setFkIncidenteId(int fkIncidenteId) {
        this.fkIncidenteId = fkIncidenteId;
    }

    private int fkIncidenteId;

    public String getConclusion() {
        return conclusion;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    private String conclusion;

    public InformeIncidente() {
    }

    @Override
    public String toString() {
        return "InformeIncidente{" +
                "id=" + id +
                ", malwareDetectado=" + malwareDetectado +
                ", nivelSeguridad=" + nivelSeguridad +
                ", conclusion='" + conclusion + '\'' +
                '}';
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isMalwareDetectado() {
        return malwareDetectado;
    }

    public void setMalwareDetectado(boolean malwareDetectado) {
        this.malwareDetectado = malwareDetectado;
    }

    public int getNivelSeguridad() {
        return nivelSeguridad;
    }

    public void setNivelSeguridad(int nivelSeguridad) {
        this.nivelSeguridad = nivelSeguridad;
    }
}
