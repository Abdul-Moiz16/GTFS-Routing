import fs from 'fs';
import csv from 'csv-parser';
import path from 'path';

const normalize = (s) => {
  return s ? s.trim().toLowerCase() : '';
}

const readCSV = async (fileName) => {
  return new Promise((resolve, reject) => {
    const results = [];
    fs.createReadStream(path.resolve(fileName))
      .pipe(csv())
      .on('data', (data) => results.push(data))
      .on('end', () => resolve(results))
      .on('error', reject);
  });
}

(async () => {
  try {
    console.log('Loading trips.txt...');
    const trips = await readCSV('trips.txt');
    console.log(`Total trips: ${trips.length}`);

    const tripIdsSet = new Set(trips.map(t => normalize(t.trip_id)));

    console.log('Loading stop_times.txt...');
    const stopTimes = await readCSV('stop_times.txt');
    console.log(`Total stop_times rows: ${stopTimes.length}`);

    // Filter stop_times by trips present in trips.txt
    const validStopTimes = stopTimes.filter(st => tripIdsSet.has(normalize(st.trip_id)));
    console.log(`Filtered valid stop_times rows: ${validStopTimes.length}`);

    // Count trips per stop_id (platform level)
    const stopTripCounts = {};
    for (const st of validStopTimes) {
      const stopId = normalize(st.stop_id);
      stopTripCounts[stopId] = (stopTripCounts[stopId] || 0) + 1;
    }

    console.log('Loading stops.txt...');
    const stops = await readCSV('stops.txt');
    console.log(`Total stops: ${stops.length}`);

    // Map stop_id to info, including parent_station
    const stopData = {};
    for (const stop of stops) {
      const stopId = normalize(stop.stop_id);
      stopData[stopId] = {
        stop_name: stop.stop_name.trim(),
        parent_station: normalize(stop.parent_station),
        location_type: stop.location_type,
      };
    }

    // Aggregate trip counts by parent_station if available, else by stop itself
    const aggregatedStations = {};

    // Add trip counts to parent_station or self
    for (const [stopId, count] of Object.entries(stopTripCounts)) {
      const stopInfo = stopData[stopId];
      if (!stopInfo) continue;

      const parentId = stopInfo.parent_station;
      if (parentId && stopData[parentId]) {
        aggregatedStations[parentId] = (aggregatedStations[parentId] || 0) + count;
      } else {
        aggregatedStations[stopId] = (aggregatedStations[stopId] || 0) + count;
      }
    }

    // Add zero counts for stops without trip counts and no parent_station or parent_station not found
    for (const stopId of Object.keys(stopData)) {
      if (!(stopId in aggregatedStations)) {
        const parentId = stopData[stopId].parent_station;
        if (!parentId || !stopData[parentId]) {
          aggregatedStations[stopId] = 0;
        }
      }
    }

    // Prepare array and sort by trip count ascending
    const stationsArray = Object.entries(aggregatedStations).map(([id, trips]) => ({
      stop_id: id,
      stop_name: stopData[id]?.stop_name || id,
      trip_count: trips,
    }));

    stationsArray.sort((a, b) => a.trip_count - b.trip_count);

    console.log('Top 20 least used stations (aggregated by parent_station):');
    stationsArray.slice(0, 20).forEach(({ stop_name, trip_count }, i) => {
      console.log(`${i + 1}. ${stop_name} — ${trip_count} trips`);
    });

  } catch (err) {
    console.error('Error:', err);
  }
})();
