package timepilot.model;

import java.io.Serializable;

public record Dependance(
        long tacheId,
        long prerequisId)
        implements Serializable {

    private static final long serialVersionUID = 1L;
}
