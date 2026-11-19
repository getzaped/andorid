package com.orblabs.zaped.feature.calendar.layout

import com.orblabs.zaped.feature.calendar.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.model.PositionedCalendarEvent
import java.time.Duration

/**
 * Utility layout calculator that processes a list of calendar events for a specific day,
 * detects time-range overlaps (intersections), and calculates column positioning
 * parameters ([PositionedCalendarEvent.columnIndex] and [PositionedCalendarEvent.totalColumns])
 * for side-by-side event stacking without visual clipping.
 */
object EventLayoutCalculator {

    /**
     * Calculates layout positioning for the provided [events].
     *
     * @param events List of calendar events (can be unordered).
     * @return List of [PositionedCalendarEvent] with assigned [PositionedCalendarEvent.columnIndex]
     *         and [PositionedCalendarEvent.totalColumns].
     */
    fun calculateLayout(events: List<CalendarEvent>): List<PositionedCalendarEvent> {
        if (events.isEmpty()) return emptyList()

        // Filter out invalid time ranges and sort events:
        // Primary: startTime ascending
        // Secondary: duration descending (longer events placed first)
        // Tertiary: id ascending (deterministic ordering)
        val validEvents = events
            .filter { it.endTime.isAfter(it.startTime) }
            .sortedWith(
                compareBy<CalendarEvent> { it.startTime }
                    .thenByDescending { Duration.between(it.startTime, it.endTime).toMillis() }
                    .thenBy { it.id },
            )

        if (validEvents.isEmpty()) return emptyList()

        // Partition events into connected clusters of overlapping time intervals.
        val clusters = mutableListOf<MutableList<CalendarEvent>>()
        var currentCluster = mutableListOf<CalendarEvent>()
        var clusterMaxEndTime: java.time.LocalDateTime? = null

        for (event in validEvents) {
            if (currentCluster.isEmpty()) {
                currentCluster.add(event)
                clusterMaxEndTime = event.endTime
            } else {
                // If event starts before the current cluster's max end time, it overlaps with the cluster.
                if (event.startTime.isBefore(clusterMaxEndTime!!)) {
                    currentCluster.add(event)
                    if (event.endTime.isAfter(clusterMaxEndTime)) {
                        clusterMaxEndTime = event.endTime
                    }
                } else {
                    clusters.add(currentCluster)
                    currentCluster = mutableListOf(event)
                    clusterMaxEndTime = event.endTime
                }
            }
        }
        if (currentCluster.isNotEmpty()) {
            clusters.add(currentCluster)
        }

        val result = mutableListOf<PositionedCalendarEvent>()

        // Process each cluster independently to assign column index and calculate total columns.
        for (cluster in clusters) {
            val columnsLastEndTime = mutableListOf<java.time.LocalDateTime>()
            val assignments = mutableListOf<Pair<CalendarEvent, Int>>()

            for (event in cluster) {
                var placedColumn = -1
                for (col in columnsLastEndTime.indices) {
                    if (!columnsLastEndTime[col].isAfter(event.startTime)) {
                        placedColumn = col
                        columnsLastEndTime[col] = event.endTime
                        break
                    }
                }
                if (placedColumn == -1) {
                    placedColumn = columnsLastEndTime.size
                    columnsLastEndTime.add(event.endTime)
                }
                assignments.add(event to placedColumn)
            }

            val totalColumnsInCluster = columnsLastEndTime.size

            for ((event, colIndex) in assignments) {
                result.add(
                    PositionedCalendarEvent(
                        event = event,
                        columnIndex = colIndex,
                        totalColumns = totalColumnsInCluster,
                    )
                )
            }
        }

        return result
    }
}
