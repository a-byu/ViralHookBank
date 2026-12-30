/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author wajdie
 */
public enum StatusProduksi {
    IDE("Ide"),
    DRAFT_SCRIPT("Draft Script"),
    SYUTING("Syuting"),
    EDITING("Editing"),
    TERJADWAL("Terjadwal"),
    TAYANG("Tayang");

    private final String label;

    StatusProduksi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static StatusProduksi fromDb(String value) {
        for (StatusProduksi s : values()) {
            if (s.label.equalsIgnoreCase(value)) {
                return s;
            }
        }
        return IDE;
    }
}
