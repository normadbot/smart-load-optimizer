package com.logistics.smart_load_optimizer;

import com.logistics.smart_load_optimizer.model.OptimizationRequest;
import com.logistics.smart_load_optimizer.model.OptimizationResponse;
import com.logistics.smart_load_optimizer.model.Order;
import com.logistics.smart_load_optimizer.model.Truck;
import com.logistics.smart_load_optimizer.service.OptimizerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OptimizerServiceTest {
    private OptimizerService service;
    private Truck defaultTruck;

    @BeforeEach
    void setUp() {
        service = new OptimizerService();
        defaultTruck = new Truck("T1", 40000, 2000);
    }

    @Test
    void shouldOptimizeBasicKnapsack() {

        Order o1 = createOrder("O1", 100, 30000, 1000, false);

        Order o2 = createOrder("O2", 500, 10000, 500, false);

        Order o3 = createOrder("O3", 600, 10000, 500, false);

        OptimizationRequest request = new OptimizationRequest(defaultTruck, List.of(o1, o2, o3));
        OptimizationResponse response = service.optimize(request);
        assertEquals(1100, response.totalPayoutCents());
        assertEquals(2, response.selectedOrderIds().size());
        assertTrue(response.selectedOrderIds().containsAll(List.of("O2", "O3")));
    }

    @Test
    void shouldIsolateHazmat() {
        Order h1 = createOrder("H1", 1000, 5000, 100, true);
        Order h2 = createOrder("H2", 1000, 5000, 100, true);

        Order s1 = createOrder("S1", 1500, 5000, 100, false);

        OptimizationRequest request = new OptimizationRequest(defaultTruck, List.of(h1, h2, s1));
        OptimizationResponse response = service.optimize(request);

        assertEquals(2000, response.totalPayoutCents());
        assertTrue(response.selectedOrderIds().contains("H1"));
        assertTrue(response.selectedOrderIds().contains("H2"));
        assertFalse(response.selectedOrderIds().contains("S1"));
    }

    @Test
    void shouldSelectBestRoute() {
        Order r1 = new Order("R1", 500, 1000, 100, "NY", "LA", LocalDate.now(), LocalDate.now().plusDays(1), false);

        Order r2 = new Order("R2", 800, 1000, 100, "SF", "TX", LocalDate.now(), LocalDate.now().plusDays(1), false);

        OptimizationRequest request = new OptimizationRequest(defaultTruck, List.of(r1, r2));
        OptimizationResponse response = service.optimize(request);

        assertEquals(800, response.totalPayoutCents());
        assertEquals(List.of("R2"), response.selectedOrderIds());
    }

    @Test
    void shouldFilterInvalidDates() {
        Order valid = createOrder("OK", 100, 100, 100, false);
        Order invalid = new Order("BAD", 10000, 100, 100, "A", "B",
                LocalDate.of(2025, 12, 10),
                LocalDate.of(2025, 12, 1),
                false);

        OptimizationRequest request = new OptimizationRequest(defaultTruck, List.of(valid, invalid));
        OptimizationResponse response = service.optimize(request);

        assertEquals(1, response.selectedOrderIds().size());
        assertEquals("OK", response.selectedOrderIds().get(0));
    }

    @Test
    void shouldSolveLargeDatasetQuickly() {
        List<Order> orders = new ArrayList<>();
        for (int i = 0; i < 22; i++) {
            orders.add(createOrder("L" + i, 100 + i, 2000, 100, false));
        }

        Truck hugeTruck = new Truck("Huge", 40000, 40000); // Constraint is purely combinatorial choice
        OptimizationRequest request = new OptimizationRequest(hugeTruck, orders);

        long start = System.currentTimeMillis();
        OptimizationResponse response = service.optimize(request);
        long duration = System.currentTimeMillis() - start;

        System.out.println("Optimization for N=22 took: " + duration + "ms");
        assertTrue(duration < 800, "Performance test failed! Took " + duration + "ms");
        assertTrue(response.totalPayoutCents() > 0);
    }

    private Order createOrder(String id, long payout, int weight, int vol, boolean hazmat) {
        return new Order(id, payout, weight, vol, "A", "B", LocalDate.now(), LocalDate.now().plusDays(1), hazmat);
    }
}
