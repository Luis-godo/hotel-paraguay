package py.hotelparaguay.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Cliente titular de las reservas del hotel.
 */
@Entity
@Table(name = "clientes")
public class Cliente implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "nombre_titular", length = 100, nullable = false)
    private String nombreTitular;

    @Column(name = "nro_documento", length = 20, nullable = false, unique = true)
    private String nroDocumento;

    @Column(name = "telefono_contacto", length = 30)
    private String telefonoContacto;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro = LocalDate.now();

    public Cliente() {}

    public Cliente(String nombreTitular, String nroDocumento, String telefonoContacto, String email) {
        this.nombreTitular = nombreTitular;
        this.nroDocumento = nroDocumento;
        this.telefonoContacto = telefonoContacto;
        this.email = email;
    }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public String getNombreTitular() { return nombreTitular; }
    public void setNombreTitular(String nombreTitular) { this.nombreTitular = nombreTitular; }

    public String getNroDocumento() { return nroDocumento; }
    public void setNroDocumento(String nroDocumento) { this.nroDocumento = nroDocumento; }

    public String getTelefonoContacto() { return telefonoContacto; }
    public void setTelefonoContacto(String telefonoContacto) { this.telefonoContacto = telefonoContacto; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente c)) return false;
        return idCliente != null && idCliente.equals(c.idCliente);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idCliente);
    }

    /** Texto usado en los combos: "Nombre — CI 1234567". */
    @Override
    public String toString() {
        return nombreTitular + "  —  Doc. " + nroDocumento;
    }
}
