package ec.epn.edu.appweb.inventario.modelo;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "proveedores")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String contacto;

    // Relación Many-to-Many con TipoPrenda usando ORM
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "proveedor_tipo_prenda",
        joinColumns = @JoinColumn(name = "proveedor_id"),
        inverseJoinColumns = @JoinColumn(name = "tipo_prenda_id")
    )
    private Set<TipoPrenda> tiposPrenda = new HashSet<>();

    // Constructor vacío
    public Proveedor() {
    }

    // Constructor con parámetros
    public Proveedor(String nombre, String contacto) {
        this.nombre = nombre;
        this.contacto = contacto;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public Set<TipoPrenda> getTiposPrenda() {
        return tiposPrenda;
    }

    public void setTiposPrenda(Set<TipoPrenda> tiposPrenda) {
        this.tiposPrenda = tiposPrenda;
    }

    // Método helper para agregar un tipo de prenda
    public void addTipoPrenda(TipoPrenda tipoPrenda) {
        this.tiposPrenda.add(tipoPrenda);
    }

    // Método helper para remover un tipo de prenda
    public void removeTipoPrenda(TipoPrenda tipoPrenda) {
        this.tiposPrenda.remove(tipoPrenda);
    }

    // Método helper para obtener los tipos como String (para mostrar en vistas)
    public String getTiposPrendaAsString() {
        if (tiposPrenda == null || tiposPrenda.isEmpty()) {
            return "";
        }
        return tiposPrenda.stream()
                .map(TipoPrenda::getDescripcion)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }
}
