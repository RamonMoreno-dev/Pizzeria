package org.example.model.pedido;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.opencsv.bean.CsvBindByName;

public class Ingredientes {
        @JsonIgnore
        @CsvBindByName(column = "id", required = true)
        private int id;

        @CsvBindByName(column = "nombre", required = true)
        private String nombre;

        @CsvBindByName(column = "stock", required = true)
        private int stock;


        // Constructor vacío
        public Ingredientes() {
        }

        // Constructor con todos los atributos
        public Ingredientes(int id, String nombre, int stock) {
            this.id = id;
            this.nombre = nombre;
            this.stock = stock;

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


        @Override
        public String toString() {
            return "Ingredientes{" +
                    "id=" + id +
                    ", nombre='" + nombre + '\'' +
                    ", stock=" + stock +
                    '}';
        }
    }
