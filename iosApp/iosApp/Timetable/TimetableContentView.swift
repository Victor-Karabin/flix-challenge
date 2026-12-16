import Shared
import SwiftUI

struct TimetableContentView: View {
    let state: TimetableUiState
    let send: (TimetableIntent) -> Void
    let refresh: () async -> Void
    @State private var isPullRefreshing = false

    var body: some View {
        NavigationStack {
            content
                .safeAreaInset(edge: .top) {
                    if state.isRefreshInProgress && !isPullRefreshing {
                        ProgressView()
                            .padding()
                            .accessibilityLabel(Text("timetable_loading"))
                            .accessibilityIdentifier(TimetableIdentifier.refreshing.rawValue)
                    }
                }
                .navigationBarTitleDisplayMode(.inline)
                .toolbarBackground(Color.topBarContainer, for: .navigationBar)
                .toolbarBackground(.visible, for: .navigationBar)
                .toolbarColorScheme(.dark, for: .navigationBar)
                .safeAreaInset(edge: .bottom) {
                    if let refreshFailure = state.refreshFailure {
                        RefreshErrorBanner(
                            error: refreshFailure.error,
                            retry: { send(TimetableIntentRetry.shared) },
                            dismiss: { send(TimetableIntentDismissRefreshError.shared) }
                        )
                        .id(refreshFailure.id)
                    }
                }
        }
        .overlay(alignment: .top) {
            Color.statusBar
                .frame(height: Dimens.statusBarAnchorHeight)
                .background(Color.statusBar.ignoresSafeArea(edges: .top))
                .accessibilityHidden(true)
        }
    }

    private func pullRefresh() async {
        isPullRefreshing = true
        defer { isPullRefreshing = false }
        await refresh()
    }

    private func requestRefresh() {
        send(TimetableIntentRefresh.shared)
    }

    @ViewBuilder
    private var content: some View {
        switch onEnum(of: state) {
        case .loading:
            ProgressView()
                .accessibilityLabel(Text("timetable_loading"))
                .accessibilityIdentifier(TimetableIdentifier.loading.rawValue)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        case .departures(let departures):
            DepartureListView(items: departures.items, pullRefresh: pullRefresh, requestRefresh: requestRefresh)
        case .empty:
            ScrollView {
                ContentUnavailableView("timetable_empty_title", systemImage: "bus", description: Text("timetable_empty_message"))
                    .containerRelativeFrame(.vertical)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier(TimetableIdentifier.empty.rawValue)
                    .accessibilityAction(named: Text("action_refresh"), requestRefresh)
            }
            .refreshable { await pullRefresh() }
        case .error(let error):
            ScrollView {
                ContentUnavailableView {
                    Label(error.error.titleKey, systemImage: "exclamationmark.triangle")
                } description: {
                    Text(error.error.messageKey)
                } actions: {
                    Button("action_retry") { send(TimetableIntentRetry.shared) }
                        .buttonStyle(.borderedProminent)
                        .accessibilityIdentifier(TimetableIdentifier.retry.rawValue)
                }
                .containerRelativeFrame(.vertical)
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier(TimetableIdentifier.error.rawValue)
            }
            .refreshable { await pullRefresh() }
        }
    }
}

private struct DepartureListView: View {
    let items: [DepartureItem]
    let pullRefresh: () async -> Void
    let requestRefresh: () -> Void

    var body: some View {
        List(items, id: \.key) { item in
            DepartureRowView(item: item)
        }
        .listStyle(.plain)
        .refreshable { await pullRefresh() }
        .accessibilityIdentifier(TimetableIdentifier.list.rawValue)
        .accessibilityAction(named: Text("action_refresh"), requestRefresh)
    }
}

private struct RefreshErrorBanner: View {
    let error: TimetableError
    let retry: () -> Void
    let dismiss: () -> Void

    var body: some View {
        HStack {
            Text(LocalizedStringKey(error.refreshMessageKey))
                .font(.subheadline)
                .frame(maxWidth: .infinity, alignment: .leading)
            Button("action_retry", action: retry)
                .accessibilityIdentifier(TimetableIdentifier.refreshErrorRetry.rawValue)
            Button(action: dismiss) {
                Image(systemName: "xmark")
            }
            .accessibilityLabel(Text("refresh_error_dismiss"))
        }
        .padding()
        .background(.regularMaterial)
        .padding()
        .onAppear {
            AccessibilityNotification.Announcement(String(localized: String.LocalizationValue(error.refreshMessageKey))).post()
        }
    }
}

extension TimetableUiState {
    var isRefreshInProgress: Bool {
        switch onEnum(of: self) {
        case .loading: false
        case .departures(let departures): departures.refresh is RefreshStateRunning
        case .empty(let empty): empty.refresh is RefreshStateRunning
        case .error(let error): error.isRefreshing
        }
    }

    var refreshFailure: RefreshStateFailed? {
        switch onEnum(of: self) {
        case .departures(let departures): departures.refresh as? RefreshStateFailed
        case .empty(let empty): empty.refresh as? RefreshStateFailed
        case .loading, .error: nil
        }
    }
}

extension TimetableError {
    var titleKey: LocalizedStringKey {
        switch self {
        case .noConnection: "error_no_connection_title"
        case .server: "error_server_title"
        case .unexpectedData: "error_unexpected_data_title"
        }
    }

    var messageKey: LocalizedStringKey {
        switch self {
        case .noConnection: "error_no_connection_message"
        case .server: "error_server_message"
        case .unexpectedData: "error_unexpected_data_message"
        }
    }

    var refreshMessageKey: String {
        switch self {
        case .noConnection: "refresh_error_no_connection"
        case .server: "refresh_error_server"
        case .unexpectedData: "refresh_error_unexpected_data"
        }
    }
}
