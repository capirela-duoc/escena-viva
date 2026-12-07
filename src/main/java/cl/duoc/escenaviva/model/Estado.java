package cl.duoc.escenaviva.model;

public enum Estado {
    REGISTRADO("Registrado"),
    EN_PROCESO("En proceso"),
    LISTO("Listo"),
    CERRADO("Cerrado");

    private final String texto;

    Estado(String texto) {
        this.texto = texto;
    }

    public Estado siguiente() {
        return this == CERRADO ? CERRADO : values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return texto;
    }
}


