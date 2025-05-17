// GraphService.java
package com.example.stockport.graph.service;

import com.example.stockport.stock.repository.StockRepository;
import com.example.stockport.stock.entity.Stock;
import com.example.stockport.graph.dto.*;
import com.example.stockport.graph.repository.JoinRow;
import com.example.stockport.graph.repository.StockHsMappingRepository;
import com.example.stockport.products.repository.HsCodeRepository;
import com.example.stockport.products.entity.HsCode;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class GraphService {

    private final StockHsMappingRepository repo;
    private final HsCodeRepository hsRepo;
    private final StockRepository stockRepo;

    private final Cache<String, List<JoinRow>> cache =
            Caffeine.newBuilder()
                    .maximumSize(1)
                    .expireAfterWrite(1, TimeUnit.DAYS)
                    .build();

    @jakarta.annotation.PostConstruct
    private void initCache() {
        cache.put("join", repo.findAllJoined());
    }

    public GraphResponse full(Integer maxDegree) {
        return build("ALL", null, 2, maxDegree);
    }

    public GraphResponse fromHs(Integer hsCodeId, int depth, int maxDegree) {
        return build("HS", hsCodeId, depth, maxDegree);
    }

    public GraphResponse fromStock(Integer stockId, int depth, int maxDegree) {
        return build("STOCK", stockId, depth, maxDegree);
    }

    private GraphResponse build(String startType, Integer centerId, int maxDepth, int maxDegree) {

        List<JoinRow> rows = cache.getIfPresent("join");
        if (rows == null) {
            rows = repo.findAllJoined();
            cache.put("join", rows);
        }

        Map<Integer, List<JoinRow>> hsMap = new HashMap<>();
        Map<Integer, List<JoinRow>> stockMap = new HashMap<>();
        for (JoinRow r : rows) {
            hsMap.computeIfAbsent(r.getHsCodeId(), k -> new ArrayList<>()).add(r);
            stockMap.computeIfAbsent(r.getStockId(), k -> new ArrayList<>()).add(r);
        }

        Map<String, GraphNode> nodes = new LinkedHashMap<>();
        Map<String, GraphEdge> edges = new LinkedHashMap<>();
        Queue<Item> q = new ArrayDeque<>();
        Set<Integer> vHs = new HashSet<>();
        Set<Integer> vStock = new HashSet<>();
        int[] nodeCnt = {1};
        int edgeCnt = 1;

        String node0 = "node0";
        switch (startType) {
            case "HS" -> {
                List<JoinRow> list = hsMap.get(centerId);
                if (list == null || list.isEmpty()) {
                    Optional<HsCode> hsOpt = hsRepo.findById(centerId);
                    String hsName = hsOpt.map(HsCode::getHsName).orElse("HS-" + centerId);
                    String hsCode = hsOpt.map(HsCode::getHsCode).orElse(String.valueOf(centerId));
                    nodes.put(node0, new GraphNode(node0, hsName, "품목", hsCode, hsOpt.get().getHsCodeId()));
                    return new GraphResponse(nodes, edges);
                }
                JoinRow s = list.get(0);
                nodes.put(node0, new GraphNode(node0, s.getHsName(), "품목", s.getHsCode(), s.getHsCodeId()));
                q.add(new Item("HS", centerId, node0, 0));
                vHs.add(centerId);
            }
            case "STOCK" -> {
                List<JoinRow> list = stockMap.get(centerId);
                if (list == null || list.isEmpty()) {
                    Optional<Stock> opt = stockRepo.findById(centerId);
                    String name = opt.map(Stock::getCompanyName).orElse("STOCK-" + centerId);
                    String ticker = opt.map(Stock::getTicker).orElse(String.valueOf(centerId));
                    String type = opt.map(s ->
                                    (s.getMarketType() != null &&
                                            (s.getMarketType().name().equalsIgnoreCase("KOSPI") ||
                                                    s.getMarketType().name().equalsIgnoreCase("KOSDAQ"))) ? "국내" : "해외")
                            .orElse("미상");
                    nodes.put(node0, new GraphNode(node0, name, type, ticker, opt.get().getStockId()));
                    return new GraphResponse(nodes, edges);
                }
                JoinRow s = list.get(0);
                String t = s.getMarketType().equalsIgnoreCase("KOSPI") || s.getMarketType().equalsIgnoreCase("KOSDAQ") ? "국내" : "해외";
                nodes.put(node0, new GraphNode(node0, s.getCompanyName(), t, s.getTicker(), s.getStockId()));
                q.add(new Item("STOCK", centerId, node0, 0));
                vStock.add(centerId);
            }
            default -> {}
        }

        while (!q.isEmpty()) {
            Item cur = q.poll();
            if (cur.depth >= maxDepth) continue;

            List<JoinRow> neighbors = cur.type.equals("HS") ? hsMap.getOrDefault(cur.id, List.of())
                    : stockMap.getOrDefault(cur.id, List.of());

            List<JoinRow> sorted = neighbors.stream()
                    .sorted(Comparator.comparing(JoinRow::getCorr, Comparator.nullsLast(Comparator.reverseOrder())))
                    .limit(maxDegree)
                    .toList();

            for (JoinRow r : sorted) {
                if (cur.type.equals("HS")) {
                    if (vStock.add(r.getStockId())) {
                        String nk = "node" + nodeCnt[0]++;
                        String t = r.getMarketType().equalsIgnoreCase("KOSPI") || r.getMarketType().equalsIgnoreCase("KOSDAQ") ? "국내" : "해외";
                        nodes.put(nk, new GraphNode(nk, r.getCompanyName(), t, r.getTicker(), r.getStockId()));
                        edges.put("edge" + edgeCnt++, new GraphEdge(cur.nodeKey, nk));
                        q.add(new Item("STOCK", r.getStockId(), nk, cur.depth + 1));
                    }
                } else {
                    if (vHs.add(r.getHsCodeId())) {
                        String nk = "node" + nodeCnt[0]++;
                        nodes.put(nk, new GraphNode(nk, r.getHsName(), "품목", r.getHsCode(), r.getHsCodeId()));
                        edges.put("edge" + edgeCnt++, new GraphEdge(cur.nodeKey, nk));
                        q.add(new Item("HS", r.getHsCodeId(), nk, cur.depth + 1));
                    }
                }
            }
        }

        if (startType.equals("ALL")) {
            Map<Integer, String> hsKeyMap = new HashMap<>();
            Map<Integer, String> stockKeyMap = new HashMap<>();
            Map<Integer, Integer> hsDegree = new HashMap<>();
            Map<Integer, Integer> stockDegree = new HashMap<>();

            for (JoinRow r : rows) {
                Integer hsId = r.getHsCodeId();
                Integer stockId = r.getStockId();

                if (hsDegree.getOrDefault(hsId, 0) >= maxDegree ||
                    stockDegree.getOrDefault(stockId, 0) >= maxDegree) {
                    continue;
                }

                String hsNodeKey = hsKeyMap.computeIfAbsent(hsId, k -> {
                    String nk = "node" + nodeCnt[0]++;
                    nodes.put(nk, new GraphNode(nk, r.getHsName(), "품목", r.getHsCode(), hsId));
                    return nk;
                });

                String stockNodeKey = stockKeyMap.computeIfAbsent(stockId, k -> {
                    String nk = "node" + nodeCnt[0]++;
                    String type = r.getMarketType().equalsIgnoreCase("KOSPI") || r.getMarketType().equalsIgnoreCase("KOSDAQ")
                            ? "국내" : "해외";
                    nodes.put(nk, new GraphNode(nk, r.getCompanyName(), type, r.getTicker(), stockId));
                    return nk;
                });

                edges.put("edge" + edgeCnt++, new GraphEdge(hsNodeKey, stockNodeKey));

                hsDegree.put(hsId, hsDegree.getOrDefault(hsId, 0) + 1);
                stockDegree.put(stockId, stockDegree.getOrDefault(stockId, 0) + 1);
            }
        }
        return new GraphResponse(nodes, edges);
    }

    private record Item(String type, Integer id, String nodeKey, int depth) {}
}