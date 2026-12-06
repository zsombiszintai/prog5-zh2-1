package hu.mik.pte.prog5.jpa_demo.model;

import jakarta.persistence.*;

@Entity
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true,length = 50)
    private String name;

    protected Genre() {
    }

    public Genre(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Genre other && id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Genre.class.hashCode();
    }

    @Override
    public String toString() {
        return "Genre[id=" + id + ", name=" + name + "]";
    }
}
