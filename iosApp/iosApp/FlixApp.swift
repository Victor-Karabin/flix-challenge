import Shared
import SwiftUI

@main
struct FlixApp: App {
    init() {
        AppGraph.shared.start()
    }

    var body: some Scene {
        WindowGroup {
            Text("app_name")
        }
    }
}
