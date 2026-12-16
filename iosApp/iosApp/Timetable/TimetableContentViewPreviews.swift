import Shared
import SwiftUI

private enum PreviewStates {
    static let items = [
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
    ]

    static let departures = TimetableUiStateDepartures(items: items, refresh: RefreshStateIdle.shared)

    static func error(_ error: TimetableError) -> TimetableUiState {
        TimetableUiStateError(error: error, isRefreshing: false)
    }

    static func view(_ state: TimetableUiState) -> some View {
        TimetableContentView(state: state, send: { _ in }, refresh: {})
    }
}

#Preview("Loading") {
    PreviewStates.view(TimetableUiStateLoading.shared)
}

#Preview("Departures") {
    PreviewStates.view(PreviewStates.departures)
}

#Preview("Departures, dark") {
    PreviewStates.view(PreviewStates.departures)
        .preferredColorScheme(.dark)
}

#Preview("Empty") {
    PreviewStates.view(TimetableUiStateEmpty(refresh: RefreshStateIdle.shared))
}

#Preview("No connection") {
    PreviewStates.view(PreviewStates.error(.noConnection))
}

#Preview("Server error, dark") {
    PreviewStates.view(PreviewStates.error(.server))
        .preferredColorScheme(.dark)
}

#Preview("Unexpected data") {
    PreviewStates.view(PreviewStates.error(.unexpectedData))
}

#Preview("Refresh failed") {
    PreviewStates.view(
        TimetableUiStateDepartures(items: PreviewStates.items, refresh: RefreshStateFailed(error: .noConnection, id: 0))
    )
}

#Preview("Large text") {
    PreviewStates.view(PreviewStates.departures)
        .dynamicTypeSize(.accessibility2)
}
