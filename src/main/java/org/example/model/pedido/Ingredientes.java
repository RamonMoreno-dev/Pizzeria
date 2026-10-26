package org.example.model.pedido;


import com.fasterxml.jackson.annotation.JsonIgnore;

public class Ingredientes {
        @JsonIgnore
        private int id;

        private String nombre;
        private int stock;
        private boolean esVegano;

        // Constructor vacío
        public Ingredientes() {
        }

        // Constructor con todos los atributos
        public Ingredientes(int id, String nombre, int stock, boolean esVegano) {
            this.id = id;
            this.nombre = nombre;
            this.stock = stock;
            this.esVegano = esVegano;
        }

        // Getters y Setters
        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public int getStock() {
            return stock;
        }

        public void setStock(int stock) {
            this.stock = stock;
        }

        public boolean isEsVegano() {
            return esVegano;
        }

        public void setEsVegano(boolean esVegano) {
            this.esVegano = esVegano;
        }

        @Override
        public String toString() {
            return "Ingredientes{" +
                    "id=" + id +
                    ", nombre='" + nombre + '\'' +
                    ", stock=" + stock +
                    ", esVegano=" + esVegano +
                    '}';
        }
    }

