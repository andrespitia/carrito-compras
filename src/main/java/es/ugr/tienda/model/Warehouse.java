package es.ugr.tienda.model;

import jakarta.persistence.*;

/**almacen con sus cordenadas*/
@Entity
@Table(name = "warehouses")
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 200)
    private String address;

    //latitud
    @Column(nullable = false)
    private Double latitude;

    //longitud
    @Column(nullable = false)
    private Double longitude;

    @Column(length = 100)
    private String openingHours;

    public Warehouse() {
    }

    public Warehouse(String name, String address, Double latitude, Double longitude, String openingHours) {
        this.name = name;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.openingHours = openingHours;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getOpeningHours() { return openingHours; }
}