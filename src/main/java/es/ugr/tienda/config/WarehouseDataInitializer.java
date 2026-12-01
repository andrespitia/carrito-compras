package es.ugr.tienda.config;

import es.ugr.tienda.model.Warehouse;
import es.ugr.tienda.repository.WarehouseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

//crear almacenes en granada
@Component
public class WarehouseDataInitializer implements CommandLineRunner {

    private final WarehouseRepository repository;

    public WarehouseDataInitializer(WarehouseRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                new Warehouse("Almacén Centro", "Calle Reyes Católicos 10, Granada",
                        37.1755, -3.5985, "L-S 9:00-21:00"),
                new Warehouse("Almacén Zaidín", "Avenida de Dílar 30, Granada",
                        37.1593, -3.5948, "L-V 8:00-20:00"),
                new Warehouse("Almacén Norte", "Avenida de la Constitución 40, Granada",
                        37.1854, -3.6058, "L-S 10:00-22:00")
            ));
        }
    }
}