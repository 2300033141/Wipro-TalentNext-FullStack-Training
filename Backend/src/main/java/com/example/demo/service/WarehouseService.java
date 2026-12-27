
package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.entity.Warehouse;
import com.example.demo.repository.WarehouseRepository;

@Service
public class WarehouseService {

    private final WarehouseRepository repository;

    public WarehouseService(WarehouseRepository repository) {
        this.repository = repository;
    }

    public Warehouse addWarehouse(Warehouse warehouse) {
        return repository.save(warehouse);
    }

    public List<Warehouse> getAllWarehouses() {
        return repository.findAll();
    }

    public Warehouse getWarehouseById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Warehouse not found"));
    }

    public Warehouse updateWarehouse(Long id, Warehouse updated) {
        Warehouse warehouse = getWarehouseById(id);

        warehouse.setWarehouseName(updated.getWarehouseName());
        warehouse.setLocation(updated.getLocation());
        warehouse.setManagerName(updated.getManagerName());
        warehouse.setContactNumber(updated.getContactNumber());

        return repository.save(warehouse);
    }

    public void deleteWarehouse(Long id) {
        repository.delete(getWarehouseById(id));
    }
}
