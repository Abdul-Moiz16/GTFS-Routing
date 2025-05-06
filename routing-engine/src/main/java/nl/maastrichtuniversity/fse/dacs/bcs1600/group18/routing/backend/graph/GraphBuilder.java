package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSDataStore;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.StopTime;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Transfer;

public class GraphBuilder {
    private final GTFSDataStore data;
    private final Map<String, Stop> stopMap = new HashMap<>();
    private static final double SECONDS_TO_MINUTES = 1.0 / 60.0;

    public GraphBuilder(GTFSDataStore data) {
        this.data = data;
        indexStops();
    }

    private void indexStops() {
        for (Stop stop : data.stops) {
            stopMap.put(stop.getStopId(), stop);
        }
    }

    public Graph buildGraph() {
        Graph graph = new Graph();
        addStopNodes(graph);
        buildTripEdges(graph);
        buildTransferEdges(graph);
        return graph;
    }

    private void addStopNodes(Graph graph) {
        for (Stop stop : data.stops) {
            graph.addStopNode(new StopNode(
                Integer.parseInt(stop.getStopId()),
                stop.getStopName(),
                stop.getLat(),
                stop.getLon()
            ));
        }
    }

    private void buildTripEdges(Graph graph) {
        int edgeCounter = 0;

        for (List<StopTime> stopTimes : data.stopTimesByTripId.values()) {
            stopTimes.sort(Comparator.comparingInt(StopTime::getStopSequence));

            for (int i = 0; i < stopTimes.size() - 1; i++) {
                StopTime from = stopTimes.get(i);
                StopTime to = stopTimes.get(i + 1);

                Stop fromStop = stopMap.get(from.getStopId());
                Stop toStop = stopMap.get(to.getStopId());

                if (fromStop == null || toStop == null) continue;

                LocalTime depTime = parseTime(from.getDepartureTime());
                LocalTime arrTime = parseTime(to.getArrivalTime());

                if (depTime == null || arrTime == null) continue;

                long duration = Duration.between(depTime, arrTime).toMinutes();
                if (duration < 0) continue;

                ConnectionEdge edge = new ConnectionEdge(
                    Integer.parseInt(fromStop.getStopId()),
                    Integer.parseInt(toStop.getStopId()),
                    (double) duration
                );

                graph.addEdge(edge);
                edgeCounter++;
            }
        }

        System.out.println("Trip edges added: " + edgeCounter);
    }

    private void buildTransferEdges(Graph graph) {
        int transferEdgeCount = 0;

        for (Transfer transfer : data.transfers) {
            Stop fromStop = stopMap.get(transfer.getFromStopId());
            Stop toStop = stopMap.get(transfer.getToStopId());

            if (fromStop == null || toStop == null) continue;

            int seconds = transfer.getMinTransferTime();

            double minutes = Math.ceil(seconds * SECONDS_TO_MINUTES);
            if (minutes < 0) continue;


            ConnectionEdge edge = new ConnectionEdge(
                Integer.parseInt(fromStop.getStopId()),
                Integer.parseInt(toStop.getStopId()),
                minutes
            );

            graph.addEdge(edge);
            transferEdgeCount++;
        }

        System.out.println("Transfer edges added: " + transferEdgeCount);
    }

    private LocalTime parseTime(String timeStr) {
        try {
            String[] parts = timeStr.split(":");
            int hours = Integer.parseInt(parts[0]) % 24;
            int minutes = Integer.parseInt(parts[1]);
            int seconds = Integer.parseInt(parts[2]);
            return LocalTime.of(hours, minutes, seconds);
        } catch (Exception e) {
            return null;
        }
    }
}
