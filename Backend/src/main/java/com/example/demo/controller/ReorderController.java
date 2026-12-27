
package com.example.demo.controller;

import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.ReorderRequest;
import com.example.demo.service.ReorderService;

@RestController
@RequestMapping("/api/reorder")
@CrossOrigin(origins = "http://localhost:5173")
public class ReorderController {

    private final ReorderService reorderService;

    public ReorderController(ReorderService reorderService) {
        this.reorderService = reorderService;
    }

    @PostMapping("/{productId}")
    public String calculateReorder(
            @PathVariable Long productId,
            @RequestBody ReorderRequest request) {

        int quantity = reorderService.calculateReorderQuantity(
                productId, request);

        return "Recommended reorder quantity: " + quantity;
    }
}
