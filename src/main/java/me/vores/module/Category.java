package me.vores.module;

public enum Category {
    FAVORITE("Favoriler"), HUD("Ekran"), VISUAL("Görsel"), UTILITY("Yardımcı"), WARNING("Uyarılar"), PERFORMANCE("Performans"), CLIENT("İstemci");
    public final String title;
    Category(String title) { this.title = title; }
}
