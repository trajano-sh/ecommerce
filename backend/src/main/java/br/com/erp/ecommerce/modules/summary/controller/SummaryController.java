package br.com.erp.ecommerce.modules.summary.controller;

import br.com.erp.ecommerce.modules.summary.dto.SummaryResponse;
import br.com.erp.ecommerce.modules.summary.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/resumo")
public class SummaryController {

    private final SummaryService service;

    @GetMapping
    public ResponseEntity<SummaryResponse> summary(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(service.generate(inicio, fim));
    }
}
