import Shared
import SwiftUI

@MainActor
final class TimetableViewModelWrapper: ObservableObject {
    private let owner = TimetableViewModelOwner()
    @Published private(set) var state: TimetableUiState

    init() {
        state = owner.viewModel.state.value
    }

    isolated deinit {
        owner.clear()
    }

    func observe() async {
        for await newState in owner.viewModel.state {
            state = newState
        }
    }

    func send(_ intent: TimetableIntent) {
        owner.viewModel.onIntent(intent: intent)
    }

    func refresh() async {
        send(TimetableIntentRefresh.shared)
        for await newState in owner.viewModel.state where !newState.isRefreshInProgress {
            state = newState
            return
        }
    }
}
