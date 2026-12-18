package timepilot.model;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreneauAlternatif(LocalDate date,
	    LocalTime heureDebut,
	    int dureeMin,
	    int ecartMin,
	    boolean dansLeDelai) {}
