# Universal DDD Language

## Bounded Contexts

| Context | Owns | Model | Contracts |
| --- | --- | --- | --- |
| Timetable | Stations and their departures in a time window | `model.timetable` | `interactors.timetable` |

## Canonical Terms

| Term | Meaning | Avoid | Code |
| --- | --- | --- | --- |
| Station | Where buses leave from | *stop*, *terminal* | `Station`, `StationId` |
| Station config | The shown station and its default time zone, from build config | *settings* | `StationConfig` |
| Station time zone | The station's IANA zone; every time is shown in it | *local time* | `Station.timeZone` |
| Default time zone | `Europe/Berlin`, used when the response has no valid zone | — | `StationConfig.defaultTimeZone` |
| Device time zone | The phone's zone; never used for times | *local time* | — |
| Timetable | A station's departures in the window, earliest departure time first | *schedule*, *board* | `Timetable` |
| Departure | One bus leaving the station; any field may be missing | *trip*, *item* | `Departure`, `DepartureId` |
| Ride | The API's name for a departure; `data` only | — | `RideDto` |
| Line code | The line's short code, e.g. `N160` | *line number* | `LineCode` |
| Direction | Where the bus is heading | *destination* | `Direction` |
| Scheduled time | The planned departure instant, UTC | *ETA* | `Departure.scheduledAt` |
| Estimated time | The API's expected departure instant, UTC; may be missing | *delay*, *ETA* | `Departure.estimatedAt` |
| Late | Estimated time in a later minute than the scheduled time, both read in the station's zone | *delayed* | `Departure.isLateAt(zone)`, `DepartureTime.Late` |
| Departure time | The estimated time if late, else the scheduled time, in the station's zone, `HH:mm` | *local time* | `Departure.timeAt(zone)`, `DepartureItem.time` |
| Time window | Now to now plus 2 hours | *range* | `TimeWindow` |
| Timetable failure | No connection, server or unexpected data | *error code* | `TimetableFailure` |
| Refresh | Load again on pull, keeping what is shown | *reload* | `TimetableIntent.Refresh` |
| Refresh error | A failed refresh over shown content; dismissible, with Retry | — | `TimetableUiState.refreshError` |

## Entities

| Entity | Identity | Behaviour |
| --- | --- | --- |
| Station | `StationId` | `timeZone` |
| Departure | `DepartureId` | `isLateAt(zone)`, `departsAt(zone)`, `timeAt(zone)` |

## Aggregates

| Aggregate | Invariants |
| --- | --- |
| `Timetable` | One station; departures sorted by departure time; no duplicates |

## Domain Policies

| Policy | Rule | Code |
| --- | --- | --- |
| Time window | Starts now, ends 2 hours later | `TimeWindow.startingAt(now)` |
| Station time | Scheduled or estimated instant converted to the station's zone | `Departure.timeAt(zone)` |
| Late | Estimated `HH:mm` later than scheduled `HH:mm` in the station's zone; the same or an earlier minute is on time | `Departure.isLateAt(zone)` |

## Ports

| Port | Purpose | Implemented in |
| --- | --- | --- |
| `TimetableSource` | Fetches a station's timetable for a window | `data`, `testing` |
| `StationConfig` | Station and default time zone | `data` |
| `Clock` | The current instant | `shared` |

## Operations

| Operation | Meaning | Code |
| --- | --- | --- |
| Show timetable | Load departures for the window from now | `GetTimetableUseCase` |
| Retry | Load again after a failure | `TimetableIntent.Retry` |
| Refresh | Load again on pull | `TimetableIntent.Refresh` |
| Dismiss refresh error | Hide the refresh error | `TimetableIntent.DismissRefreshError` |

## States

| State | When |
| --- | --- |
| Loading | Nothing shown yet, a load is running |
| Content | At least one departure |
| Empty | No departures in the window |
| Error: no connection | Offline or host unreachable |
| Error: server | Error status or timeout |
| Error: unexpected data | Unreadable response or no rides array |
| Refreshing | Something is shown and a refresh is running |

## Edge Cases

Loading, data and time cases are covered by tests; screen cases are checked by hand.

- Loading
  - No departures in the window
  - No network, timeout, HTTP error
  - Malformed body
- Data
  - Missing or wrong-typed ride fields — shown as "—"
  - Rides without a time — last
  - Late rides scheduled before the window — shown at their estimated time, also past the window
  - Missing, wrong-typed or unparsable estimate — on time
  - Rides with nothing to show — dropped
  - Duplicate ride ids — the first is kept
  - Missing or unknown station time zone — the default zone
- Time
  - Device and station in different time zones
  - Departures after midnight
  - DST changes
  - 12-hour device setting or other locale — still 24-hour with Latin digits
  - A departure already gone — stays until the next refresh
- Screen
  - Long directions, large text
  - Dark mode, landscape
  - Background and return, process death, rotation
