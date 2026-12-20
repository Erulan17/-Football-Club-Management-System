package com.footballclub.dto;

/** A row of a ranking table (top scorers, best defenders, best performance). */
public record TopPlayer(Long id, String name, String teamName, String position, double value) {
}
