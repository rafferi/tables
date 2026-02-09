package com.example.backend.controller;

import com.example.backend.service.FormulaService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin
public class CalculateController {

    private final FormulaService formulaService;

    public CalculateController(FormulaService formulaService) {
        this.formulaService = formulaService;
    }

    @PostMapping("/calculate")
    public Map<String, String> calculate(@RequestBody Map<String, String> table) {
        Map<String, String> result = new HashMap<>();

        for (String cell : table.keySet()) {
            String value = formulaService.evaluate(cell, table);
            result.put(cell, value);
        }

        return result;
    }
}
