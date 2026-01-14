package com.logistics.smart_load_optimizer.service;


import com.logistics.smart_load_optimizer.model.OptimizationRequest;
import com.logistics.smart_load_optimizer.model.OptimizationResponse;
import com.logistics.smart_load_optimizer.model.Order;
import com.logistics.smart_load_optimizer.model.Truck;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class OptimizerService {


    private final Map<Integer, OptimizationResponse> responseCache = new ConcurrentHashMap<>();

    public OptimizationResponse optimize(OptimizationRequest request) {

        int requestHash = request.hashCode();
        if (responseCache.containsKey(requestHash)) {
            return responseCache.get(requestHash);
        }

        Truck truck = request.truck();
        List<Order> validOrders = filterInvalidOrders(request.orders());

        if (validOrders.isEmpty()) {
            return OptimizationResponse.empty(truck.id());
        }


        Map<String, List<Order>> ordersByRoute = validOrders.stream()
                .collect(Collectors.groupingBy(o -> o.origin() + "::" + o.destination()));

        OptimizationResponse bestGlobalSolution = OptimizationResponse.empty(truck.id());

        for (List<Order> routeOrders : ordersByRoute.values()) {

            List<Order> hazmatOrders = routeOrders.stream().filter(Order::isHazmat).toList();
            Solution hazmatSolution = solveKnapsack(hazmatOrders, truck);


            List<Order> standardOrders = routeOrders.stream().filter(o -> !o.isHazmat()).toList();
            Solution standardSolution = solveKnapsack(standardOrders, truck);

            Solution localBest = (hazmatSolution.payout > standardSolution.payout)
                    ? hazmatSolution : standardSolution;


            if (localBest.payout > bestGlobalSolution.totalPayoutCents()) {
                bestGlobalSolution = mapToResponse(truck, localBest);
            }
        }

        responseCache.put(requestHash, bestGlobalSolution);
        return bestGlobalSolution;
    }

    private List<Order> filterInvalidOrders(List<Order> orders) {
        return orders.stream()
                .filter(o -> !o.pickupDate().isAfter(o.deliveryDate()))
                .toList();
    }

    /**
     * Internal container for the result of the recursion
     */
    record Solution(List<String> orderIds, long payout, int weight, int volume) {
    }


    private Solution solveKnapsack(List<Order> orders, Truck truck) {

        return search(orders, truck, 0, 0, 0, 0, new ArrayList<>());
    }

    private Solution search(List<Order> orders, Truck truck, int idx,
                            int currentWeight, int currentVolume, long currentPayout,
                            List<String> currentSelection) {


        if (idx == orders.size()) {
            return new Solution(new ArrayList<>(currentSelection), currentPayout, currentWeight, currentVolume);
        }

        Order order = orders.get(idx);


        Solution includeOption = null;
        if (currentWeight + order.weightLbs() <= truck.maxWeightLbs() &&
                currentVolume + order.volumeCuft() <= truck.maxVolumeCuft()) {

            currentSelection.add(order.id());
            includeOption = search(orders, truck, idx + 1,
                    currentWeight + order.weightLbs(),
                    currentVolume + order.volumeCuft(),
                    currentPayout + order.payoutCents(),
                    currentSelection);

            // Backtrack
            currentSelection.remove(currentSelection.size() - 1);
        }


        Solution excludeOption = search(orders, truck, idx + 1,
                currentWeight, currentVolume, currentPayout, currentSelection);

        // Return the better branch
        if (includeOption != null && includeOption.payout > excludeOption.payout) {
            return includeOption;
        } else {
            return excludeOption;
        }
    }

    private OptimizationResponse mapToResponse(Truck truck, Solution sol) {
        double weightUtil = (double) sol.weight / truck.maxWeightLbs() * 100.0;
        double volUtil = (double) sol.volume / truck.maxVolumeCuft() * 100.0;

        weightUtil = BigDecimal.valueOf(weightUtil).setScale(2, RoundingMode.HALF_UP).doubleValue();
        volUtil = BigDecimal.valueOf(volUtil).setScale(2, RoundingMode.HALF_UP).doubleValue();

        return new OptimizationResponse(
                truck.id(),
                sol.orderIds,
                sol.payout,
                sol.weight,
                sol.volume,
                weightUtil,
                volUtil
        );
    }
}