package com.footballclub.dto;

import jakarta.validation.constraints.*;

/**
 * Form/request object for creating and editing a stadium.
 */
public class StadiumForm {

    private Long id;

    @NotBlank(message = "Stadium name is required")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "City is required")
    @Size(max = 80)
    private String city;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be positive")
    @Max(value = 200000, message = "Capacity must be at most 200 000")
    private Integer capacity;

    @Min(value = 1850, message = "Opened year must be after 1850")
    @Max(value = 2100, message = "Opened year is not valid")
    private Integer openedYear;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getOpenedYear() {
        return openedYear;
    }

    public void setOpenedYear(Integer openedYear) {
        this.openedYear = openedYear;
    }
}
