package dev.alencar.caliper.controller;

import java.util.Map;

import dev.alencar.caliper.service.BenchmarkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/benchmark")
public class CaliperController {

    private final BenchmarkService benchmarkService;

    @Autowired
    public CaliperController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @PostMapping("/run")
    public ResponseEntity<Map<String, Object>> runBenchmark(@RequestParam(defaultValue = "chatbot") String useCase) {
        return ResponseEntity.ok(benchmarkService.runBenchmark(useCase));
    }

    @GetMapping("/latest")
    public ResponseEntity<Map<String, Object>> getLatestBenchmark() {
        Map<String, Object> latestBenchmark = benchmarkService.getLatestBenchmark();
        if (latestBenchmark == null || latestBenchmark.isEmpty()) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(latestBenchmark);
        }
    }
}