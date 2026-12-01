package org.example.model.cliente;

import java.util.regex.Pattern;

public class Cliente {
    private static final Pattern PATRON_EMAIL =
            Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    private int id;
    private String nombre;

    private String dni;
    private String telefono;
    private String email;

    private String password;
    private String direccion;

    public Cliente(int id, String nombre, String dni, String telefono, String email, String direccion, String password) {
        this.id = id;
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.password = password;
    }

    public Cliente() {
    }

    public Cliente(String email, String password) {
        this.email = validarEmail(email);
        this.password = password;
    }

    public Cliente(String email, String password, int id) {
        this(email, password);
        this.id = id;
    }

    public Cliente(String email, String password, String dni, String telefono, String direccion) {
        this.email = validarEmail(email);
        this.password = password;
        this.dni = dni;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validarEmail(email);
    }

    private static String validarEmail(String email) {
        if (email == null || !PATRON_EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("Email no válido: " + email);
        }
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    @Override
    public String toString() {
        return "Cliente{id=" + id + ", dni='" + dni + "', telefono='" + telefono
                + "', email='" + email + "', direccion='" + direccion + "'}";
    }
}
