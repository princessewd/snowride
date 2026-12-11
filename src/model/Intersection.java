package model;

import java.util.ArrayList;
import java.util.List;

public class Intersection {
    private int id;
    private String nom;
    private int altitude;
    private String zone;
    private List<String> services;

    public Intersection(int id, String nom, int altitude, String zone, List<String> services) {
        this.id = id;
        this.nom = nom;
        this.altitude = altitude;
        this.zone = zone;
        this.services = (services != null) ? new ArrayList<>(services) : new ArrayList<>();
    }

    public boolean possedeService(String serviceRecherche) {
        if (serviceRecherche == null || services == null) {
            return false;
        }
        String cible = serviceRecherche.trim();
        if (cible.isEmpty()) {
            return false;
        }
        for (String s : services) {
            if (s != null && s.trim().equalsIgnoreCase(cible)) {
                return true;
            }
        }
        return false;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getAltitude() {
        return altitude;
    }

    public String getZone() {
        return zone;
    }

    public List<String> getServices() {
        return services;
    }

    public Intersection copier() {
        return new Intersection(id, nom, altitude, zone, services);
    }

    // Deux intersections sont identiques si elles ont le même identifiant (utile pour comparer
    // une intersection du domaine complet avec sa copie dans un sous-graphe).
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Intersection)) return false;
        return id == ((Intersection) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return nom;
    }
}
