import Shared
import SwiftUI

@main
struct FlixApp: App {
    init() {
        #if DEBUG
        AppGraph.shared.start(isDebug: true)
        #else
        AppGraph.shared.start(isDebug: false)
        #endif
    }

    var body: some Scene {
        WindowGroup {
            Text("app_name")
        }
    }
}
