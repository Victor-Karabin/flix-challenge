import Shared
import SwiftUI

struct TimetableView: View {
    @StateObject private var model = TimetableViewModelWrapper()

    var body: some View {
        TimetableContentView(state: model.state, send: model.send, refresh: model.refresh)
            .task {
                model.send(TimetableIntentLoad.shared)
                await model.observe()
            }
    }
}
