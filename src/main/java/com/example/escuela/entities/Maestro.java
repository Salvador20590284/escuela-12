package com.example.escuela.entities;

import com.example.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table (name = "MAESTROS")
@NoArgsConstructor
@AllArgsConstructor
@Getter @Builder

public class Maestro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MAESTRO")
    private Long id;

    @Column(name ="NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name ="APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EMAIL", length = 100, nullable = false, unique = true)
    private String email;

    @Column(name = "TELEFONO", length = 10, nullable = false, unique = true)
    //pendiente rango de telefono
    private String telefono;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "maestro")
    @Builder.Default
    private List<Grupo> grupos = new ArrayList<>();


    public static Maestro create(String nombre,String apellidoPaterno,String apellidoMaterno,
                                 String email,String telefono ){
        validarDatos(nombre,apellidoPaterno,apellidoMaterno,email,telefono);
        return Maestro.builder()
                .nombre(nombre.trim())
                .apellidoPaterno(apellidoPaterno.trim())
                .apellidoMaterno(apellidoMaterno.trim())
                .email(email.trim().toLowerCase())
                .telefono(telefono.trim())
                .build();
    }

    public String obtenerNombreCompleto() {
        return String.join(" ",
                this.getNombre(),
                this.getApellidoPaterno(),
                this.getApellidoMaterno());
    }

    public void actualizar(String nombre, String apellidoPaterno,
                           String apellidoMaterno, String email,
                           String telefono) {

        validarDatos(nombre, apellidoPaterno, apellidoMaterno,
                email, telefono);

        this.nombre = nombre.trim();
        this.apellidoPaterno = apellidoPaterno.trim();
        this.apellidoMaterno = apellidoMaterno.trim();
        this.email = email.trim().toLowerCase();
        this.telefono = telefono.trim();
    }

    private static void validarDatos(String nombre, String apellidoPaterno,
                                     String apellidoMaterno, String email,
                                     String telefono) {

        StringCustomUtils.validarTamanio(nombre, 1, 50,
                "El nombre debe tener entre 1 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellidoPaterno, 1, 50,
                "El apellido paterno debe tener entre 1 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellidoMaterno, 1, 50,
                "El apellido materno debe tener entre 1 y 50 caracteres");

        StringCustomUtils.validarEmail(email,
                "El correo electrónico no es válido");

        StringCustomUtils.validarTelefono(telefono,
                "El teléfono debe contener exactamente 10 dígitos");
    }
}

