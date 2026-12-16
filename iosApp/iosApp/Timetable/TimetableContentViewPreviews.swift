import Shared
import SwiftUI

private enum PreviewStates {
    static let departures = TimetableContentDepartures(items: [
        DepartureItem(
            key: "id:1",
            lineCode: "N160",
            direction: "Trieste (Autostazione)",
            time: DepartureTimeOnTime(time: "21:30")
        ),
        DepartureItem(
            key: "id:2",
            lineCode: "N171",
            direction: "Kraków MDA Bus Station via Wrocław Central Bus Station, Katowice Sądowa and Częstochowa",
            time: DepartureTimeLate(estimated: "23:05", scheduled: "22:40")
        ),
        DepartureItem(key: "id:3", lineCode: "060", direction: "Hamburg ZOB", time: DepartureTimeOnTime(time: "00:15")),
        DepartureItem(key: "index:3", lineCode: nil, direction: nil, time: nil)
    ])

    static func state(
        _ content: TimetableContent,
        isRefreshing: Bool = false,
        refreshError: TimetableError? = nil
    ) -> TimetableUiState {
        TimetableUiState(
            content: content,
            isRefreshing: isRefreshing,
            refreshError: refreshError.map { RefreshError(error: $0, id: 0) }
        )
    }

    static func view(_ state: TimetableUiState) -> some View {
        TimetableContentView(state: state, send: { _ in }, refresh: {})
    }
}

#Preview("Loading") {
    PreviewStates.view(PreviewStates.state(TimetableContentLoading.shared))
}

#Preview("Departures") {
    PreviewStates.view(PreviewStates.state(PreviewStates.departures))
}

#Preview("Departures, dark") {
    PreviewStates.view(PreviewStates.state(PreviewStates.departures))
        .preferredColorScheme(.dark)
}

#Preview("Empty") {
    PreviewStates.view(PreviewStates.state(TimetableContentEmpty.shared))
}

#Preview("No connection") {
    PreviewStates.view(PreviewStates.state(TimetableContentError(error: .noConnection)))
}

#Preview("Server error, dark") {
    PreviewStates.view(PreviewStates.state(TimetableContentError(error: .server)))
        .preferredColorScheme(.dark)
}

#Preview("Unexpected data") {
    PreviewStates.view(PreviewStates.state(TimetableContentError(error: .unexpectedData)))
}

#Preview("Refresh failed") {
    PreviewStates.view(PreviewStates.state(PreviewStates.departures, refreshError: .noConnection))
}

#Preview("Large text") {
    PreviewStates.view(PreviewStates.state(PreviewStates.departures))
        .dynamicTypeSize(.accessibility2)
}
