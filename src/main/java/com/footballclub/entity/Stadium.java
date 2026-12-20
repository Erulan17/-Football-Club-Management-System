package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.*;

/** A stadium. One team plays its home matches in it (1:1 Team - Stadium). */
@Entity
@Table(name = "stadiums")
public class Stadium {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "city", nullable = false, length = 80)
    private String city;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "opened_year")
    private Integer openedYear;

    /** Inverse side of Team.stadium (the foreign key is in the teams table). */
    @OneToOne(mappedBy = "stadium")
    private Team team;

    protected Stadium() {
    }

    public Stadium(String name, String city, int capacity, Integer openedYear) {
        update(name, city, capacity, openedYear);
    }

    /** Updates all editable fields at once, with validation. */
    public void update(String name, String city, int capacity, Integer openedYear) {
        if (name == null || name.isBlank()) {
            throw new BusinessValidationException("Stadium name cannot be empty");
        }
        if (city == null || city.isBlank()) {
            throw new BusinessValidationException("City cannot be empty");
        }
        if (capacity <= 0) {
            throw new BusinessValidationException("Capacity must be positive");
        }
        this.name = name.trim();
        this.city = city.trim();
        this.capacity = capacity;
        this.openedYear = openedYear;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public int getCapacity() {
        return capacity;
    }

    public Integer getOpenedYear() {
        return openedYear;
    }

    public Team getTeam() {
        return team;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Stadium other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Stadium.class.hashCode();
    }

    @Override
    public String toString() {
        return "Stadium{id=" + id + ", name='" + name + "', city='" + city + "', capacity=" + capacity + "}";
    }
}
