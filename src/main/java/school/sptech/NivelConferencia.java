package school.sptech;

public enum NivelConferencia {
    HIGH_MAJOR(1.25),
    MID_MAJOR(1.10),
    INTERNACIONAL(1.15);

    private final Double fatorCompetitivo;

    NivelConferencia(Double fatorCompetitivo) {
        this.fatorCompetitivo = fatorCompetitivo;
    }

    public Double getFatorCompetitivo() {
        return fatorCompetitivo;
    }
}
