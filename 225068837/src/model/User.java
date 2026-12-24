 package rw.imizi.model;

public record User(int id, String email, String name, String role, boolean approved) {
}