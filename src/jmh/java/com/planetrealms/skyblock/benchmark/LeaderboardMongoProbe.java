package com.planetrealms.skyblock.benchmark;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Projections;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class LeaderboardMongoProbe {
    private static final Bson PLAYER_PROJECTION = Projections.include("currencies", "totalPlayTimeMillis", "playerName");
    private static final Bson PLANET_PROJECTION = Projections.include("points", "members");

    private LeaderboardMongoProbe() {
    }

    public static void main(String[] args) {
        final String uri = requireEnvironment("PR_BENCH_MONGO_URI");
        final String database = requireEnvironment("PR_BENCH_MONGO_DATABASE");
        final int iterations = Integer.parseInt(System.getenv().getOrDefault("PR_BENCH_ITERATIONS", "5"));
        if (iterations < 1)
            throw new IllegalArgumentException("PR_BENCH_ITERATIONS must be positive");

        try (MongoClient client = MongoClients.create(uri)) {
            final var db = client.getDatabase(database);
            final MongoCollection<Document> players = db.getCollection("players");
            final MongoCollection<Document> planets = db.getCollection("planets");

            System.out.println("Read-only projection probe (raw BSON; does not include Morphia mapping or ranking construction)");
            System.out.println("Players: currencies, totalPlayTimeMillis, playerName; planets: points, members");
            System.out.println("Warmup: 1 round; measured rounds: " + iterations);

            measure("players", players, PLAYER_PROJECTION, iterations);
            measure("planets", planets, PLANET_PROJECTION, iterations);
        }
    }

    private static void measure(String name, MongoCollection<Document> collection, Bson projection, int iterations) {
        read(collection, projection); // Warm up the driver and connection.
        final List<Double> milliseconds = new ArrayList<>(iterations);
        long count = 0;
        long checksum = 0;

        for (int iteration = 0; iteration < iterations; iteration++) {
            final Sample sample = read(collection, projection);
            milliseconds.add(sample.milliseconds());
            count = sample.count();
            checksum ^= sample.checksum();
            System.out.printf(Locale.ROOT, "%s round %d: %,d documents in %.1f ms%n",
                    name, iteration + 1, sample.count(), sample.milliseconds());
        }

        milliseconds.sort(Comparator.naturalOrder());
        final double median = milliseconds.get(milliseconds.size() / 2);
        final double p95 = milliseconds.get((int) Math.ceil(milliseconds.size() * 0.95) - 1);
        System.out.printf(Locale.ROOT, "%s summary: %,d documents, median %.1f ms, p95 %.1f ms, checksum %d%n",
                name, count, median, p95, checksum);
    }

    private static Sample read(MongoCollection<Document> collection, Bson projection) {
        final long start = System.nanoTime();
        long count = 0;
        long checksum = 0;
        for (Document document : collection.find().projection(projection).batchSize(1000)) {
            count++;
            checksum += document.get("_id") == null ? 0 : document.get("_id").hashCode();
        }

        return new Sample(count, checksum, (System.nanoTime() - start) / 1_000_000.0);
    }

    private static String requireEnvironment(String name) {
        final String value = System.getenv(name);
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Missing " + name + " environment variable");
        return value;
    }

    private record Sample(long count, long checksum, double milliseconds) {
    }
}
